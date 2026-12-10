package com.corralon_digital.corralon_digital.services;

import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.regex.Pattern;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.auth.AdminInicialRequest;
import com.corralon_digital.corralon_digital.dto.auth.RegistroResponse;
import com.corralon_digital.corralon_digital.models.Rol;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.RolRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class AdminBootstrapService {
    private static final Pattern EMAIL = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern DNI = Pattern.compile("^[0-9]{7,8}$");

    private final UsuarioRepository usuarios;
    private final RolRepository roles;
    private final PasswordEncoder passwordEncoder;
    private final String tokenConfigurado;

    public AdminBootstrapService(UsuarioRepository usuarios, RolRepository roles,
            PasswordEncoder passwordEncoder, @Value("${app.admin-bootstrap-token:}") String tokenConfigurado) {
        this.usuarios = usuarios;
        this.roles = roles;
        this.passwordEncoder = passwordEncoder;
        this.tokenConfigurado = tokenConfigurado;
    }

    @Transactional
    public synchronized RegistroResponse crearAdministradorInicial(AdminInicialRequest request, String tokenRecibido) {
        if (tokenConfigurado.isBlank()) {
            throw error(HttpStatus.SERVICE_UNAVAILABLE, "El alta inicial está deshabilitada: falta configurar ADMIN_BOOTSTRAP_TOKEN.");
        }
        if (tokenRecibido == null || !java.security.MessageDigest.isEqual(
                tokenConfigurado.getBytes(StandardCharsets.UTF_8), tokenRecibido.getBytes(StandardCharsets.UTF_8))) {
            throw error(HttpStatus.UNAUTHORIZED, "Token de configuración inicial inválido.");
        }
        if (usuarios.contarAdministradores() > 0) {
            throw error(HttpStatus.CONFLICT, "El administrador inicial ya fue creado. Esta operación solo se permite una vez.");
        }
        if (request == null) throw error(HttpStatus.BAD_REQUEST, "Completá los datos del administrador.");

        String nombre = requerido(request.nombreCompleto(), "Ingresá el nombre completo.", 150);
        String email = requerido(request.email(), "Ingresá el correo electrónico.", 150).toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(email).matches()) throw error(HttpStatus.BAD_REQUEST, "El correo no tiene un formato válido.");
        String dni = requerido(request.dni(), "Ingresá el DNI.", 10).replace(".", "").replace(" ", "");
        if (!DNI.matcher(dni).matches()) throw error(HttpStatus.BAD_REQUEST, "El DNI debe tener 7 u 8 números.");
        String contrasena = requerido(request.contrasena(), "Ingresá una contraseña.", 72);
        int bytesContrasena = contrasena.getBytes(StandardCharsets.UTF_8).length;
        if (contrasena.length() < 8 || bytesContrasena > 72) {
            throw error(HttpStatus.BAD_REQUEST, "La contraseña debe tener al menos 8 caracteres y no superar 72 bytes.");
        }
        if (usuarios.existsByEmailIgnoreCase(email)) throw error(HttpStatus.CONFLICT, "Ya existe una cuenta con ese correo.");
        if (usuarios.existsByDni(dni)) throw error(HttpStatus.CONFLICT, "Ya existe una cuenta con ese DNI.");

        Rol rolAdmin = roles.findFirstByNombreIgnoreCase("ADMIN")
                .orElseGet(() -> roles.save(new Rol("ADMIN")));
        Usuario admin = usuarios.save(new Usuario(nombre, email, passwordEncoder.encode(contrasena), dni,
                requerido(request.direccion(), "Ingresá el domicilio.", 200),
                requerido(request.telefono(), "Ingresá el teléfono.", 30), rolAdmin, "ACTIVO", LocalDateTime.now()));
        return new RegistroResponse(admin.getIdUsuario(), admin.getEmail(), "ADMIN", admin.getEstado(), null);
    }

    private String requerido(String valor, String mensaje, int maximo) {
        if (valor == null || valor.isBlank()) throw error(HttpStatus.BAD_REQUEST, mensaje);
        String limpio = valor.strip();
        if (limpio.length() > maximo) throw error(HttpStatus.BAD_REQUEST, "El campo admite hasta " + maximo + " caracteres.");
        return limpio;
    }

    private ResponseStatusException error(HttpStatus estado, String mensaje) {
        return new ResponseStatusException(estado, mensaje);
    }
}
