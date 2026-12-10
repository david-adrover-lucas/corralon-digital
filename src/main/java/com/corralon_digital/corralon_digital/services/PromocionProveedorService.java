package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.panel.NuevaPromocionRequest;
import com.corralon_digital.corralon_digital.dto.panel.NuevaPromocionRequest.TramoRequest;
import com.corralon_digital.corralon_digital.dto.panel.PromocionProveedorResponse;
import com.corralon_digital.corralon_digital.dto.panel.PromocionProveedorResponse.TramoResponse;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.OfertaProveedor;
import com.corralon_digital.corralon_digital.models.PromocionOferta;
import com.corralon_digital.corralon_digital.models.TipoBeneficioPromocion;
import com.corralon_digital.corralon_digital.models.TipoCondicionPromocion;
import com.corralon_digital.corralon_digital.models.TramoPromocionOferta;
import com.corralon_digital.corralon_digital.models.UnidadMedida;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;
import com.corralon_digital.corralon_digital.repository.OfertaProveedorRepository;
import com.corralon_digital.corralon_digital.repository.PromocionOfertaRepository;
import com.corralon_digital.corralon_digital.repository.TramoPromocionOfertaRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class PromocionProveedorService {
    private static final Set<String> UNIDADES_FRACCIONABLES = Set.of("kg", "l", "m2", "m3", "ml", "tn");
    private final UsuarioRepository usuarios;
    private final EmpresaRepository empresas;
    private final OfertaProveedorRepository ofertas;
    private final PromocionOfertaRepository promociones;
    private final TramoPromocionOfertaRepository tramos;

    public PromocionProveedorService(UsuarioRepository usuarios, EmpresaRepository empresas,
            OfertaProveedorRepository ofertas, PromocionOfertaRepository promociones,
            TramoPromocionOfertaRepository tramos) {
        this.usuarios = usuarios;
        this.empresas = empresas;
        this.ofertas = ofertas;
        this.promociones = promociones;
        this.tramos = tramos;
    }

    @Transactional(readOnly = true)
    public List<PromocionProveedorResponse> listar(String email) {
        Empresa empresa = empresaProveedor(email);
        List<PromocionOferta> lista = promociones
                .findAllByOfertaEmpresaProveedorIdEmpresaOrderByFechaCreacionDesc(empresa.getIdEmpresa());
        if (lista.isEmpty()) return List.of();
        Map<Long, List<TramoPromocionOferta>> tramosPorPromocion = tramos
                .findAllByPromocionIdPromocionInOrderByIdTramo(
                        lista.stream().map(PromocionOferta::getIdPromocion).toList())
                .stream().collect(Collectors.groupingBy(t -> t.getPromocion().getIdPromocion()));
        LocalDateTime ahora = LocalDateTime.now();
        return lista.stream().map(p -> respuesta(p,
                tramosPorPromocion.getOrDefault(p.getIdPromocion(), List.of()), ahora)).toList();
    }

    @Transactional
    public PromocionProveedorResponse crear(String email, NuevaPromocionRequest request) {
        Empresa empresa = empresaProveedor(email);
        if (request == null || request.idOferta() == null)
            throw error(HttpStatus.BAD_REQUEST, "Seleccioná una publicación de producto.");
        OfertaProveedor oferta = ofertas.findByIdForUpdate(request.idOferta())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró la publicación seleccionada."));
        if (!oferta.getEmpresaProveedor().getIdEmpresa().equals(empresa.getIdEmpresa()))
            throw error(HttpStatus.NOT_FOUND, "No se encontró la publicación seleccionada en tu cuenta.");
        if (!Boolean.TRUE.equals(oferta.getActivo()))
            throw error(HttpStatus.CONFLICT, "Activá la publicación antes de crear una promoción.");

        TipoCondicionPromocion condicion = parsearCondicion(request.tipoCondicion());
        if (request.fechaInicio() == null)
            throw error(HttpStatus.BAD_REQUEST, "Indicá cuándo comienza la promoción.");
        if (request.fechaFin() != null && !request.fechaFin().isAfter(request.fechaInicio()))
            throw error(HttpStatus.BAD_REQUEST, "La fecha de finalización debe ser posterior al inicio.");
        if (request.fechaFin() != null && !request.fechaFin().isAfter(LocalDateTime.now()))
            throw error(HttpStatus.BAD_REQUEST, "La promoción debe finalizar en una fecha futura.");
        String descripcion = request.descripcion() == null || request.descripcion().isBlank()
                ? null : request.descripcion().strip();
        if (descripcion != null && descripcion.length() > 255)
            throw error(HttpStatus.BAD_REQUEST, "La descripción admite hasta 255 caracteres.");
        validarTramos(request.tramos(), condicion, oferta);
        validarSinSuperposicion(oferta.getIdOferta(), null, request.fechaInicio(), request.fechaFin());

        PromocionOferta promocion = new PromocionOferta();
        promocion.setOferta(oferta);
        promocion.setTipoCondicion(condicion);
        promocion.setDescripcion(descripcion);
        promocion.setFechaInicio(request.fechaInicio());
        promocion.setFechaFin(request.fechaFin());
        promocion.setActiva(true);
        promocion = promociones.save(promocion);

        for (TramoRequest requestTramo : request.tramos()) {
            TramoPromocionOferta tramo = new TramoPromocionOferta();
            tramo.setPromocion(promocion);
            tramo.setMinimoCantidad(requestTramo.minimoCantidad());
            tramo.setMinimoImporte(requestTramo.minimoImporte());
            tramo.setTipoBeneficio(parsearBeneficio(requestTramo.tipoBeneficio()));
            tramo.setValor(requestTramo.valor());
            tramos.save(tramo);
        }
        return respuesta(promocion, tramos.findAllByPromocionIdPromocionOrderByIdTramo(promocion.getIdPromocion()),
                LocalDateTime.now());
    }

    @Transactional
    public PromocionProveedorResponse cambiarEstado(String email, Long idPromocion, Boolean activa) {
        if (activa == null) throw error(HttpStatus.BAD_REQUEST, "Indicá si la promoción debe estar activa.");
        Empresa empresa = empresaProveedor(email);
        PromocionOferta promocion = promociones
                .findByIdPromocionAndOfertaEmpresaProveedorIdEmpresa(idPromocion, empresa.getIdEmpresa())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró esa promoción en tu cuenta."));
        OfertaProveedor oferta = ofertas.findByIdForUpdate(promocion.getOferta().getIdOferta())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró la publicación asociada."));
        if (activa && !Boolean.TRUE.equals(oferta.getActivo()))
            throw error(HttpStatus.CONFLICT, "Activá la publicación antes de reactivar su promoción.");
        if (activa && promocion.getFechaFin() != null && !promocion.getFechaFin().isAfter(LocalDateTime.now()))
            throw error(HttpStatus.CONFLICT, "La promoción venció. Creá una nueva con otras fechas.");
        if (activa) {
            validarSinSuperposicion(promocion.getOferta().getIdOferta(), idPromocion,
                    promocion.getFechaInicio(), promocion.getFechaFin());
        }
        promocion.setActiva(activa);
        promocion = promociones.save(promocion);
        return respuesta(promocion, tramos.findAllByPromocionIdPromocionOrderByIdTramo(idPromocion),
                LocalDateTime.now());
    }

    private void validarTramos(List<TramoRequest> lista, TipoCondicionPromocion condicion, OfertaProveedor oferta) {
        if (lista == null || lista.isEmpty())
            throw error(HttpStatus.BAD_REQUEST, "Agregá al menos un tramo de precio.");
        if (lista.size() > 20)
            throw error(HttpStatus.BAD_REQUEST, "Una promoción admite hasta 20 tramos.");
        BigDecimal minimoAnterior = null;
        for (TramoRequest tramo : lista) {
            if (tramo == null || tramo.valor() == null)
                throw error(HttpStatus.BAD_REQUEST, "Completá todos los datos de cada tramo.");
            BigDecimal minimo = validarMinimo(tramo, condicion, oferta.getProducto().getUnidad());
            if (minimoAnterior != null && minimo.compareTo(minimoAnterior) <= 0)
                throw error(HttpStatus.BAD_REQUEST, "Ordená los tramos por mínimo creciente, sin repetir mínimos.");
            minimoAnterior = minimo;

            TipoBeneficioPromocion beneficio = parsearBeneficio(tramo.tipoBeneficio());
            BigDecimal valor = tramo.valor();
            if (valor.scale() > 2)
                throw error(HttpStatus.BAD_REQUEST, "El porcentaje o precio admite hasta dos decimales.");
            if (beneficio == TipoBeneficioPromocion.PORCENTAJE) {
                if (valor.compareTo(BigDecimal.ZERO) <= 0 || valor.compareTo(new BigDecimal("100")) > 0)
                    throw error(HttpStatus.BAD_REQUEST, "El descuento debe ser mayor que 0 y como máximo 100 %.");
            } else if (valor.compareTo(BigDecimal.ZERO) <= 0 || valor.compareTo(oferta.getPrecio()) >= 0) {
                throw error(HttpStatus.BAD_REQUEST, "El precio promocional debe ser mayor que cero y menor que el precio base.");
            }
        }
    }

    private BigDecimal validarMinimo(TramoRequest tramo, TipoCondicionPromocion condicion, UnidadMedida unidad) {
        BigDecimal minimo;
        if (condicion == TipoCondicionPromocion.CANTIDAD) {
            minimo = tramo.minimoCantidad();
            if (minimo == null || tramo.minimoImporte() != null || minimo.compareTo(BigDecimal.ZERO) < 0)
                throw error(HttpStatus.BAD_REQUEST, "Cada tramo debe tener un mínimo de cantidad y la unidad del producto.");
            if (minimo.scale() > 4)
                throw error(HttpStatus.BAD_REQUEST, "El mínimo de cantidad admite hasta cuatro decimales.");
            String abreviatura = unidad.getAbreviatura().toLowerCase(Locale.ROOT);
            if (!UNIDADES_FRACCIONABLES.contains(abreviatura) && minimo.stripTrailingZeros().scale() > 0)
                throw error(HttpStatus.BAD_REQUEST, "El mínimo debe ser entero para la unidad " + unidad.getNombre() + ".");
        } else {
            minimo = tramo.minimoImporte();
            if (minimo == null || tramo.minimoCantidad() != null || minimo.compareTo(BigDecimal.ZERO) < 0)
                throw error(HttpStatus.BAD_REQUEST, "Cada tramo debe tener un mínimo de importe de línea.");
            if (minimo.scale() > 2)
                throw error(HttpStatus.BAD_REQUEST, "El mínimo de importe admite hasta dos decimales.");
        }
        return minimo;
    }

    private void validarSinSuperposicion(Long idOferta, Long idIgnorado, LocalDateTime inicio, LocalDateTime fin) {
        boolean superpuesta = promociones.findAllByOfertaIdOferta(idOferta).stream()
                .filter(p -> Boolean.TRUE.equals(p.getActiva()))
                .filter(p -> idIgnorado == null || !p.getIdPromocion().equals(idIgnorado))
                .anyMatch(p -> seSuperponen(inicio, fin, p.getFechaInicio(), p.getFechaFin()));
        if (superpuesta)
            throw error(HttpStatus.CONFLICT, "Ya hay otra promoción activa con fechas superpuestas para este producto.");
    }

    private boolean seSuperponen(LocalDateTime inicioA, LocalDateTime finA,
            LocalDateTime inicioB, LocalDateTime finB) {
        return (finA == null || inicioB.isBefore(finA)) && (finB == null || inicioA.isBefore(finB));
    }

    private PromocionProveedorResponse respuesta(PromocionOferta promocion,
            List<TramoPromocionOferta> listaTramos, LocalDateTime ahora) {
        OfertaProveedor oferta = promocion.getOferta();
        List<TramoResponse> tramosResponse = listaTramos.stream()
                .sorted(Comparator.comparing(t -> promocion.getTipoCondicion() == TipoCondicionPromocion.CANTIDAD
                        ? t.getMinimoCantidad() : t.getMinimoImporte()))
                .map(t -> new TramoResponse(t.getMinimoCantidad(), t.getMinimoImporte(),
                        t.getTipoBeneficio().name(), t.getValor()))
                .toList();
        return new PromocionProveedorResponse(promocion.getIdPromocion(), oferta.getIdOferta(),
                oferta.getProducto().getNombre(), oferta.getProducto().getMarca(),
                oferta.getProducto().getUnidad().getAbreviatura(), oferta.getPrecio(), oferta.getStock(),
                Boolean.TRUE.equals(oferta.getActivo()), promocion.getTipoCondicion().name(), promocion.getDescripcion(),
                promocion.getFechaInicio(), promocion.getFechaFin(), Boolean.TRUE.equals(promocion.getActiva()),
                estado(promocion, ahora), tramosResponse);
    }

    private String estado(PromocionOferta promocion, LocalDateTime ahora) {
        if (promocion.getFechaFin() != null && !ahora.isBefore(promocion.getFechaFin())) return "VENCIDA";
        if (!Boolean.TRUE.equals(promocion.getOferta().getActivo())) return "PRODUCTO_NO_DISPONIBLE";
        if (!Boolean.TRUE.equals(promocion.getActiva())) return "PAUSADA";
        if (ahora.isBefore(promocion.getFechaInicio())) return "PROGRAMADA";
        return "VIGENTE";
    }

    private TipoCondicionPromocion parsearCondicion(String valor) {
        try { return TipoCondicionPromocion.valueOf(valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw error(HttpStatus.BAD_REQUEST, "Seleccioná una condición de precio válida."); }
    }

    private TipoBeneficioPromocion parsearBeneficio(String valor) {
        try { return TipoBeneficioPromocion.valueOf(valor == null ? "" : valor.trim().toUpperCase(Locale.ROOT)); }
        catch (IllegalArgumentException e) { throw error(HttpStatus.BAD_REQUEST, "Seleccioná un beneficio válido para cada tramo."); }
    }

    private Empresa empresaProveedor(String email) {
        Usuario usuario = usuarios.findFirstByEmailIgnoreCase(email)
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "No se encontró tu cuenta."));
        if (usuario.getRol() == null || !"PROVEEDOR".equalsIgnoreCase(usuario.getRol().getNombre()))
            throw error(HttpStatus.FORBIDDEN, "Solo proveedores pueden administrar promociones.");
        Empresa empresa = empresas.findByUsuarioId(usuario.getIdUsuario())
                .orElseThrow(() -> error(HttpStatus.CONFLICT, "Tu cuenta no tiene una empresa asociada."));
        if (empresa.getEstadoAprobacion() != EstadoAprobacion.APROBADA)
            throw error(HttpStatus.FORBIDDEN, "La empresa debe estar aprobada para administrar promociones.");
        return empresa;
    }

    private ResponseStatusException error(HttpStatus status, String mensaje) {
        return new ResponseStatusException(status, mensaje);
    }
}
