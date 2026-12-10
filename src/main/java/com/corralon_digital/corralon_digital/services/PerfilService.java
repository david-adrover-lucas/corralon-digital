package com.corralon_digital.corralon_digital.services;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.ImageInputStream;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.perfil.CambioEmpresaResponse;
import com.corralon_digital.corralon_digital.dto.perfil.PerfilEmpresaRequest;
import com.corralon_digital.corralon_digital.dto.perfil.PerfilEmpresaResponse;
import com.corralon_digital.corralon_digital.dto.perfil.PerfilPersonalRequest;
import com.corralon_digital.corralon_digital.dto.perfil.PerfilPersonalResponse;
import com.corralon_digital.corralon_digital.models.CondicionIVA;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.SolicitudCambioEmpresa;
import com.corralon_digital.corralon_digital.models.TipoEmpresa;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;
import com.corralon_digital.corralon_digital.repository.SolicitudCambioEmpresaRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class PerfilService {
    private static final long MAX_FOTO_BYTES = 3 * 1024 * 1024;
    private static final long MAX_PIXELS = 16_000_000;
    private static final String FOTO_URL = "/auth/perfil/foto";

    private final UsuarioRepository usuarios;
    private final EmpresaRepository empresas;
    private final SolicitudCambioEmpresaRepository solicitudes;
    private final Path directorioFotos;

    public PerfilService(UsuarioRepository usuarios, EmpresaRepository empresas,
            SolicitudCambioEmpresaRepository solicitudes,
            @Value("${app.storage.profile-directory:uploads/perfiles}") String directorioFotos) {
        this.usuarios = usuarios;
        this.empresas = empresas;
        this.solicitudes = solicitudes;
        this.directorioFotos = Path.of(directorioFotos).toAbsolutePath().normalize();
    }

    @Transactional(readOnly = true)
    public PerfilPersonalResponse obtenerPerfilPersonal(String email) {
        return respuestaPersonal(usuarioActual(email));
    }

    @Transactional
    public PerfilPersonalResponse actualizarPerfilPersonal(String emailActual, PerfilPersonalRequest request) {
        Usuario usuario = usuarioActual(emailActual);
        String nombre = requerido(request.nombreCompleto(), "Nombre completo", 150);
        String email = requerido(request.email(), "Correo", 150).toLowerCase(Locale.ROOT);
        String telefono = requerido(request.telefono(), "Teléfono", 30);
        String dni = requerido(request.dni(), "DNI", 15);
        String direccion = opcional(request.direccion(), 200, "Dirección");
        if (!email.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw error(HttpStatus.BAD_REQUEST, "Ingresá un correo electrónico válido.");
        }
        if (usuarios.existsByEmailIgnoreCaseAndIdUsuarioNot(email, usuario.getIdUsuario())) {
            throw error(HttpStatus.CONFLICT, "Ese correo ya está registrado.");
        }
        if (usuarios.existsByDniAndIdUsuarioNot(dni, usuario.getIdUsuario())) {
            throw error(HttpStatus.CONFLICT, "Ese DNI ya está registrado.");
        }
        usuario.setNombreCompleto(nombre);
        usuario.setEmail(email);
        usuario.setTelefono(telefono);
        usuario.setDni(dni);
        usuario.setDireccion(direccion);
        return respuestaPersonal(usuarios.save(usuario));
    }

    @Transactional
    public PerfilPersonalResponse guardarFoto(String email, MultipartFile archivo) {
        Usuario usuario = usuarioActual(email);
        if (archivo == null || archivo.isEmpty()) {
            throw error(HttpStatus.BAD_REQUEST, "Seleccioná una foto para subir.");
        }
        if (archivo.getSize() > MAX_FOTO_BYTES) {
            throw error(HttpStatus.PAYLOAD_TOO_LARGE, "La foto debe pesar 3 MB o menos.");
        }
        String extension = validarImagen(archivo);
        String nombreArchivo = UUID.randomUUID() + extension;
        try {
            Files.createDirectories(directorioFotos);
            Path destino = directorioFotos.resolve(nombreArchivo).normalize();
            if (!destino.startsWith(directorioFotos)) {
                throw error(HttpStatus.BAD_REQUEST, "El archivo no es válido.");
            }
            Path temporal = Files.createTempFile(directorioFotos, "foto-", ".tmp");
            try (InputStream input = archivo.getInputStream()) {
                Files.copy(input, temporal, StandardCopyOption.REPLACE_EXISTING);
            }
            try {
                Files.move(temporal, destino, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException noAtomico) {
                Files.move(temporal, destino, StandardCopyOption.REPLACE_EXISTING);
            }
            String fotoAnterior = usuario.getFotoPerfil();
            usuario.setFotoPerfil(nombreArchivo);
            usuarios.save(usuario);
            if (fotoAnterior != null && !fotoAnterior.equals(nombreArchivo)) {
                Files.deleteIfExists(directorioFotos.resolve(fotoAnterior).normalize());
            }
            return respuestaPersonal(usuario);
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "No se pudo guardar la foto.", exception);
        }
    }

    @Transactional(readOnly = true)
    public Path obtenerArchivoFoto(String email) {
        Usuario usuario = usuarioActual(email);
        if (usuario.getFotoPerfil() == null || usuario.getFotoPerfil().isBlank()) {
            throw error(HttpStatus.NOT_FOUND, "Todavía no cargaste una foto de perfil.");
        }
        Path archivo = directorioFotos.resolve(usuario.getFotoPerfil()).normalize();
        if (!archivo.startsWith(directorioFotos) || !Files.isRegularFile(archivo)) {
            throw error(HttpStatus.NOT_FOUND, "No se encontró la foto de perfil.");
        }
        return archivo;
    }

    @Transactional(readOnly = true)
    public PerfilEmpresaResponse obtenerPerfilEmpresa(String email) {
        Usuario usuario = usuarioActual(email);
        Empresa empresa = empresaDelUsuario(usuario);
        SolicitudCambioEmpresa ultima = solicitudes.findFirstByEmpresaIdEmpresaOrderByFechaSolicitudDesc(empresa.getIdEmpresa())
                .orElse(null);
        return respuestaEmpresa(empresa, ultima);
    }

    @Transactional
    public PerfilEmpresaResponse asociarEmpresaComprador(String email, PerfilEmpresaRequest request) {
        Usuario usuario = usuarioActual(email);
        String rol = usuario.getRol() == null ? "" : usuario.getRol().getNombre();
        if (!rol.equals("COMPRADOR")) {
            throw error(HttpStatus.FORBIDDEN, "Solo un comprador puede asociar una empresa desde su perfil.");
        }
        if (empresas.findByUsuarioId(usuario.getIdUsuario()).isPresent()) {
            throw error(HttpStatus.CONFLICT, "Tu cuenta ya tiene una empresa asociada.");
        }
        PerfilEmpresaRequest limpia = validarDatosEmpresa(request, null);
        Empresa empresa = new Empresa(usuario, limpia.razonSocial(), limpia.cuit(), limpia.condicionIva(),
                limpia.direccionFiscal(), limpia.direccionComercial(), limpia.representanteLegal(),
                TipoEmpresa.COMPRADOR, EstadoAprobacion.APROBADA, null);
        empresa.setEmailComercial(limpia.emailComercial());
        empresa.setTelefonoComercial(limpia.telefonoComercial());
        empresa = empresas.save(empresa);
        return respuestaEmpresa(empresa, null);
    }

    @Transactional
    public PerfilEmpresaResponse solicitarCambioEmpresa(String email, PerfilEmpresaRequest request) {
        Usuario usuario = usuarioActual(email);
        Empresa empresa = empresaDelUsuario(usuario);
        if (empresa.getEstadoAprobacion() != EstadoAprobacion.APROBADA) {
            throw error(HttpStatus.CONFLICT, "La empresa debe estar aprobada antes de solicitar cambios.");
        }
        if (solicitudes.existsByEmpresaIdEmpresaAndEstado(empresa.getIdEmpresa(), EstadoAprobacion.PENDIENTE)) {
            throw error(HttpStatus.CONFLICT, "Ya hay una solicitud de cambio pendiente para esta empresa.");
        }
        PerfilEmpresaRequest limpia = validarDatosEmpresa(request, empresa.getIdEmpresa());
        if (Objects.equals(limpia.razonSocial(), empresa.getRazonSocial())
                && Objects.equals(limpia.cuit(), empresa.getCuit())
                && limpia.condicionIva() == empresa.getCondicionIva()
                && Objects.equals(limpia.emailComercial(), empresa.getEmailComercial())
                && Objects.equals(limpia.telefonoComercial(), empresa.getTelefonoComercial())
                && Objects.equals(limpia.direccionFiscal(), empresa.getDireccionFiscal())
                && Objects.equals(limpia.direccionComercial(), empresa.getDireccionComercial())
                && Objects.equals(limpia.representanteLegal(), empresa.getRepresentanteLegal())) {
            throw error(HttpStatus.BAD_REQUEST, "No detectamos cambios en los datos de la empresa.");
        }
        solicitudes.save(new SolicitudCambioEmpresa(empresa, usuario, limpia.razonSocial(), limpia.cuit(),
                limpia.condicionIva(), limpia.emailComercial(), limpia.telefonoComercial(), limpia.direccionFiscal(),
                limpia.direccionComercial(), limpia.representanteLegal()));
        return obtenerPerfilEmpresa(email);
    }

    @Transactional(readOnly = true)
    public java.util.List<CambioEmpresaResponse> listarSolicitudesPendientes() {
        return solicitudes.findAllByEstadoOrderByFechaSolicitudAsc(EstadoAprobacion.PENDIENTE).stream()
                .map(this::respuestaCambio)
                .toList();
    }

    @Transactional
    public void resolverCambioEmpresa(Long idSolicitud, String emailAdmin, String decision, String motivo) {
        SolicitudCambioEmpresa solicitud = solicitudes.findByIdForUpdate(idSolicitud)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró la solicitud."));
        if (solicitud.getEstado() != EstadoAprobacion.PENDIENTE) {
            throw error(HttpStatus.CONFLICT, "Esta solicitud ya fue resuelta.");
        }
        Usuario admin = usuarioActual(emailAdmin);
        String motivoLimpio = opcional(motivo, 255, "Motivo");
        if ("APROBAR".equalsIgnoreCase(decision)) {
            Empresa empresa = solicitud.getEmpresa();
            empresa.setRazonSocial(solicitud.getRazonSocial());
            empresa.setCuit(solicitud.getCuit());
            empresa.setCondicionIva(solicitud.getCondicionIva());
            empresa.setEmailComercial(solicitud.getEmailComercial());
            empresa.setTelefonoComercial(solicitud.getTelefonoComercial());
            empresa.setDireccionFiscal(solicitud.getDireccionFiscal());
            empresa.setDireccionComercial(solicitud.getDireccionComercial());
            empresa.setRepresentanteLegal(solicitud.getRepresentanteLegal());
            empresas.save(empresa);
            solicitud.resolver(EstadoAprobacion.APROBADA, admin, motivoLimpio);
        } else if ("RECHAZAR".equalsIgnoreCase(decision)) {
            if (motivoLimpio == null) {
                throw error(HttpStatus.BAD_REQUEST, "Indicá el motivo del rechazo.");
            }
            solicitud.resolver(EstadoAprobacion.RECHAZADA, admin, motivoLimpio);
        } else {
            throw error(HttpStatus.BAD_REQUEST, "La decisión debe ser APROBAR o RECHAZAR.");
        }
        solicitudes.save(solicitud);
    }

    private Usuario usuarioActual(String email) {
        return usuarios.findFirstByEmailIgnoreCase(email)
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "No se encontró la cuenta de la sesión."));
    }

    private Empresa empresaDelUsuario(Usuario usuario) {
        String rol = usuario.getRol() == null ? "" : usuario.getRol().getNombre();
        if (!rol.equals("COMPRADOR") && !rol.equals("PROVEEDOR")) {
            throw error(HttpStatus.FORBIDDEN, "Solo compradores y proveedores tienen un perfil comercial.");
        }
        return empresas.findByUsuarioId(usuario.getIdUsuario())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Tu cuenta no tiene una empresa asociada."));
    }

    private PerfilPersonalResponse respuestaPersonal(Usuario usuario) {
        String rol = usuario.getRol() == null ? "" : usuario.getRol().getNombre();
        String fotoUrl = usuario.getFotoPerfil() == null || usuario.getFotoPerfil().isBlank() ? null : FOTO_URL;
        return new PerfilPersonalResponse(usuario.getIdUsuario(), usuario.getNombreCompleto(), usuario.getEmail(),
                usuario.getTelefono(), usuario.getDni(), usuario.getDireccion(), fotoUrl, rol);
    }

    private PerfilEmpresaResponse respuestaEmpresa(Empresa empresa, SolicitudCambioEmpresa ultima) {
        return new PerfilEmpresaResponse(empresa.getIdEmpresa(), empresa.getRazonSocial(), empresa.getCuit(),
                empresa.getCondicionIva(), empresa.getEmailComercial(), empresa.getTelefonoComercial(),
                empresa.getDireccionFiscal(), empresa.getDireccionComercial(), empresa.getRepresentanteLegal(),
                empresa.getTipoEmpresa(), empresa.getEstadoAprobacion(), ultima == null ? null : ultima.getEstado(),
                ultima == null ? null : ultima.getMotivoResolucion());
    }

    private CambioEmpresaResponse respuestaCambio(SolicitudCambioEmpresa solicitud) {
        Empresa empresa = solicitud.getEmpresa();
        return new CambioEmpresaResponse(solicitud.getId(), solicitud.getEmpresa().getIdEmpresa(),
                solicitud.getSolicitante().getNombreCompleto(), solicitud.getSolicitante().getEmail(),
                solicitud.getRazonSocial(), solicitud.getCuit(), solicitud.getCondicionIva(),
                solicitud.getEmailComercial(), solicitud.getTelefonoComercial(), solicitud.getDireccionFiscal(),
                solicitud.getDireccionComercial(), solicitud.getRepresentanteLegal(), solicitud.getFechaSolicitud(),
                empresa.getRazonSocial(), empresa.getCuit(), empresa.getCondicionIva(), empresa.getEmailComercial(),
                empresa.getTelefonoComercial(), empresa.getDireccionFiscal(), empresa.getDireccionComercial(),
                empresa.getRepresentanteLegal());
    }

    private PerfilEmpresaRequest validarDatosEmpresa(PerfilEmpresaRequest request, Long idEmpresa) {
        if (request == null || request.condicionIva() == null) {
            throw error(HttpStatus.BAD_REQUEST, "Elegí una condición frente al IVA.");
        }
        String razonSocial = requerido(request.razonSocial(), "Razón social", 200);
        String cuit = validarCuit(request.cuit());
        boolean cuitEnUso = idEmpresa == null
                ? empresas.existsByCuit(cuit)
                : empresas.existsByCuitAndIdEmpresaNot(cuit, idEmpresa);
        if (cuitEnUso) {
            throw error(HttpStatus.CONFLICT, "Ese CUIT ya está asociado a otra empresa.");
        }
        String emailComercial = opcional(request.emailComercial(), 150, "Correo comercial");
        if (emailComercial != null && !emailComercial.matches("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$")) {
            throw error(HttpStatus.BAD_REQUEST, "Ingresá un correo comercial válido.");
        }
        return new PerfilEmpresaRequest(razonSocial, cuit, request.condicionIva(), emailComercial,
                opcional(request.telefonoComercial(), 30, "Teléfono comercial"),
                requerido(request.direccionFiscal(), "Dirección fiscal", 200),
                opcional(request.direccionComercial(), 200, "Dirección comercial"),
                requerido(request.representanteLegal(), "Representante legal", 150));
    }

    private String validarCuit(String valor) {
        String digitos = valor == null ? "" : valor.replaceAll("[^0-9]", "");
        if (!digitos.matches("^[0-9]{11}$")) {
            throw error(HttpStatus.BAD_REQUEST, "El CUIT debe contener 11 números.");
        }
        return digitos.substring(0, 2) + "-" + digitos.substring(2, 10) + "-" + digitos.substring(10);
    }

    private String requerido(String valor, String campo, int maximo) {
        String limpio = valor == null ? "" : valor.strip();
        if (limpio.isEmpty()) throw error(HttpStatus.BAD_REQUEST, "Completá el campo " + campo + ".");
        if (limpio.length() > maximo) throw error(HttpStatus.BAD_REQUEST, campo + " admite hasta " + maximo + " caracteres.");
        return limpio;
    }

    private String opcional(String valor, int maximo, String campo) {
        String limpio = valor == null ? "" : valor.strip();
        if (limpio.isEmpty()) return null;
        if (limpio.length() > maximo) throw error(HttpStatus.BAD_REQUEST, campo + " admite hasta " + maximo + " caracteres.");
        return limpio;
    }

    private String validarImagen(MultipartFile archivo) {
        try (ImageInputStream imagen = ImageIO.createImageInputStream(archivo.getInputStream())) {
            if (imagen == null) throw error(HttpStatus.BAD_REQUEST, "El archivo no es una imagen válida.");
            Iterator<ImageReader> lectores = ImageIO.getImageReaders(imagen);
            if (!lectores.hasNext()) throw error(HttpStatus.BAD_REQUEST, "Usá una imagen JPG o PNG.");
            ImageReader lector = lectores.next();
            try {
                lector.setInput(imagen, true, true);
                String formato = lector.getFormatName().toLowerCase(Locale.ROOT);
                if (!formato.equals("jpeg") && !formato.equals("jpg") && !formato.equals("png")) {
                    throw error(HttpStatus.BAD_REQUEST, "Usá una imagen JPG o PNG.");
                }
                int ancho = lector.getWidth(0);
                int alto = lector.getHeight(0);
                if ((long) ancho * alto > MAX_PIXELS) {
                    throw error(HttpStatus.BAD_REQUEST, "La imagen supera el tamaño máximo permitido.");
                }
                lector.read(0);
                return formato.equals("png") ? ".png" : ".jpg";
            } finally {
                lector.dispose();
            }
        } catch (IOException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "No se pudo leer la imagen.", exception);
        }
    }

    private ResponseStatusException error(HttpStatus status, String mensaje) {
        return new ResponseStatusException(status, mensaje);
    }
}
