package com.corralon_digital.corralon_digital.services;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.auth.EmpresaRegistroRequest;
import com.corralon_digital.corralon_digital.dto.auth.RegistroRequest;
import com.corralon_digital.corralon_digital.dto.auth.RegistroResponse;
import com.corralon_digital.corralon_digital.models.CondicionIVA;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.Rol;
import com.corralon_digital.corralon_digital.models.TipoEmpresa;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;
import com.corralon_digital.corralon_digital.repository.RolRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class RegistroService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern DNI_PATTERN = Pattern.compile("^[0-9]{7,8}$");
    private static final Pattern CUIT_PATTERN = Pattern.compile("^[0-9]{11}$");

    private final UsuarioRepository usuarioRepository;
    private final EmpresaRepository empresaRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistroService(
            UsuarioRepository usuarioRepository,
            EmpresaRepository empresaRepository,
            RolRepository rolRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.empresaRepository = empresaRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public RegistroResponse registrar(RegistroRequest request) {
        if (request == null) {
            throw badRequest("Faltan los datos de registro.");
        }

        String perfil = required(request.perfil(), "Elegí si querés registrarte como comprador o proveedor.")
                .toUpperCase(Locale.ROOT);
        TipoEmpresa tipoEmpresa = switch (perfil) {
            case "COMPRADOR" -> TipoEmpresa.COMPRADOR;
            case "PROVEEDOR" -> TipoEmpresa.PROVEEDOR;
            default -> throw badRequest("El perfil debe ser COMPRADOR o PROVEEDOR.");
        };

        String nombre = requiredMax(request.nombreCompleto(), "Ingresá tu nombre completo.", 150,
                "El nombre completo no puede superar los 150 caracteres.");
        String email = requiredMax(request.email(), "Ingresá tu correo electrónico.", 150,
                "El correo no puede superar los 150 caracteres.").toLowerCase(Locale.ROOT);
        if (!EMAIL_PATTERN.matcher(email).matches()) {
            throw badRequest("El correo electrónico no tiene un formato válido.");
        }

        String dni = required(request.dni(), "Ingresá tu DNI.").replace(".", "").replace(" ", "");
        if (!DNI_PATTERN.matcher(dni).matches()) {
            throw badRequest("El DNI debe tener 7 u 8 números.");
        }

        String contrasena = required(request.contrasena(), "Ingresá una contraseña.");
        int passwordBytes = contrasena.getBytes(StandardCharsets.UTF_8).length;
        if (contrasena.length() < 8 || passwordBytes > 72) {
            throw badRequest("La contraseña debe tener al menos 8 caracteres y no superar 72 bytes.");
        }

        if (usuarioRepository.existsByEmailIgnoreCase(email)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo.");
        }
        if (usuarioRepository.existsByDni(dni)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una cuenta con ese DNI.");
        }

        boolean proveedor = tipoEmpresa == TipoEmpresa.PROVEEDOR;
        Empresa empresa = null;
        if (proveedor && request.empresa() == null) {
            throw badRequest("Para registrarte como proveedor tenés que completar los datos de la empresa.");
        }
        if (request.empresa() != null) {
            empresa = crearEmpresa(request.empresa(), tipoEmpresa, proveedor);
        }

        String nombreRol = tipoEmpresa.name();
        Rol rol = rolRepository.findFirstByNombreIgnoreCase(nombreRol)
                .orElseGet(() -> rolRepository.save(new Rol(nombreRol)));
        String estadoUsuario = proveedor ? "PENDIENTE_APROBACION" : "ACTIVO";

        Usuario usuario = new Usuario(
                nombre,
                email,
                passwordEncoder.encode(contrasena),
                dni,
                requiredMax(request.direccion(), "Ingresá tu domicilio.", 200,
                        "El domicilio no puede superar los 200 caracteres."),
                requiredMax(request.telefono(), "Ingresá tu teléfono.", 30,
                        "El teléfono no puede superar los 30 caracteres."),
                rol,
                estadoUsuario,
                LocalDateTime.now());
        usuario = usuarioRepository.save(usuario);

        String estadoEmpresa = null;
        if (empresa != null) {
            empresa.setUsuario(usuario);
            empresa.setEstadoAprobacion(proveedor ? EstadoAprobacion.PENDIENTE : EstadoAprobacion.APROBADA);
            empresaRepository.save(empresa);
            estadoEmpresa = empresa.getEstadoAprobacion().name();
        }

        return new RegistroResponse(usuario.getIdUsuario(), email, tipoEmpresa.name(), estadoUsuario, estadoEmpresa);
    }

    private Empresa crearEmpresa(EmpresaRegistroRequest request, TipoEmpresa tipoEmpresa, boolean proveedor) {
        String razonSocial = requiredMax(request.razonSocial(), "Ingresá la razón social de la empresa.", 200,
                "La razón social no puede superar los 200 caracteres.");
        String cuitDigitos = required(request.cuit(), "Ingresá el CUIT de la empresa.")
                .replace("-", "")
                .replace(" ", "");
        if (!CUIT_PATTERN.matcher(cuitDigitos).matches()) {
            throw badRequest("El CUIT debe tener 11 números.");
        }
        String cuit = cuitDigitos.substring(0, 2) + "-"
                + cuitDigitos.substring(2, 10) + "-"
                + cuitDigitos.substring(10);
        if (empresaRepository.existsByCuit(cuit)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Ya existe una empresa con ese CUIT.");
        }

        CondicionIVA condicionIva;
        try {
            condicionIva = CondicionIVA.valueOf(required(request.condicionIva(), "Seleccioná la condición frente al IVA."));
        } catch (IllegalArgumentException exception) {
            throw badRequest("La condición frente al IVA no es válida.");
        }

        return new Empresa(
                null,
                razonSocial,
                cuit,
                condicionIva,
                requiredMax(request.direccionFiscal(), "Ingresá el domicilio fiscal.", 200,
                        "El domicilio fiscal no puede superar los 200 caracteres."),
                requiredMax(request.direccionComercial(), "Ingresá el domicilio comercial.", 200,
                        "El domicilio comercial no puede superar los 200 caracteres."),
                requiredMax(request.representanteLegal(), "Ingresá el representante legal.", 150,
                        "El representante legal no puede superar los 150 caracteres."),
                tipoEmpresa,
                proveedor ? EstadoAprobacion.PENDIENTE : EstadoAprobacion.APROBADA,
                null);
    }

    private String required(String value, String message) {
        if (value == null || value.isBlank()) {
            throw badRequest(message);
        }
        return value.strip();
    }

    private String requiredMax(String value, String requiredMessage, int maxLength, String lengthMessage) {
        String normalized = required(value, requiredMessage);
        if (normalized.length() > maxLength) {
            throw badRequest(lengthMessage);
        }
        return normalized;
    }

    private ResponseStatusException badRequest(String message) {
        return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
    }
}
