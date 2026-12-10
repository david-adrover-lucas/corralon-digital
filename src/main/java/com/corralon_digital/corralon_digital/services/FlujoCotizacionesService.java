package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.flujo.*;
import com.corralon_digital.corralon_digital.models.*;
import com.corralon_digital.corralon_digital.repository.*;

@Service
public class FlujoCotizacionesService {
    private final UsuarioRepository usuarios;
    private final EmpresaRepository empresas;
    private final ProductoRepository productos;
    private final UnidadMedidaRepository unidades;
    private final ListaMaterialesRepository listas;
    private final ItemListaRepository itemsLista;
    private final SolicitudCotizacionRepository solicitudes;
    private final CotizacionProveedorRepository cotizaciones;
    private final ItemCotizacionRepository itemsCotizacion;
    private final PedidoRepository pedidos;
    private final OrdenProveedorRepository ordenes;
    private final ItemOrdenRepository itemsOrden;
    private final HistorialEstadoOrdenRepository historialOrdenes;

    public FlujoCotizacionesService(UsuarioRepository usuarios, EmpresaRepository empresas, ProductoRepository productos,
            UnidadMedidaRepository unidades,
            ListaMaterialesRepository listas, ItemListaRepository itemsLista, SolicitudCotizacionRepository solicitudes,
            CotizacionProveedorRepository cotizaciones, ItemCotizacionRepository itemsCotizacion,
            PedidoRepository pedidos, OrdenProveedorRepository ordenes, ItemOrdenRepository itemsOrden,
            HistorialEstadoOrdenRepository historialOrdenes) {
        this.usuarios = usuarios;
        this.empresas = empresas;
        this.productos = productos;
        this.unidades = unidades;
        this.listas = listas;
        this.itemsLista = itemsLista;
        this.solicitudes = solicitudes;
        this.cotizaciones = cotizaciones;
        this.itemsCotizacion = itemsCotizacion;
        this.pedidos = pedidos;
        this.ordenes = ordenes;
        this.itemsOrden = itemsOrden;
        this.historialOrdenes = historialOrdenes;
    }

    @Transactional(readOnly = true)
    public List<ListaMaterialResponse> misListas(String email) {
        Usuario comprador = comprador(email);
        return listas.findAllByUsuarioCompradorIdUsuarioOrderByFechaCreacionDesc(comprador.getIdUsuario())
                .stream().filter(lista -> solicitudes.findFirstByListaIdListaOrderByFechaSolicitudDesc(lista.getIdLista())
                        .map(solicitud -> List.of("PUBLICADA", "PENDIENTE_PROVEEDOR")
                                .contains(solicitud.getEstado().toUpperCase())
                                && !cotizaciones.existsBySolicitudIdSolicitudAndEstado(
                                        solicitud.getIdSolicitud(), "ACEPTADA")).orElse(true))
                .map(this::respuestaLista).toList();
    }

    @Transactional
    public ListaMaterialResponse crearLista(String email, ListaMaterialRequest request) {
        Usuario comprador = comprador(email);
        if (request == null || request.nombre() == null || request.nombre().isBlank())
            throw error(HttpStatus.BAD_REQUEST, "Ingresá el nombre de la lista.");
        if (request.nombre().strip().length() > 150)
            throw error(HttpStatus.BAD_REQUEST, "El nombre admite hasta 150 caracteres.");
        String origen = request.origen() == null ? "MANUAL" : request.origen().strip().toUpperCase();
        if (!List.of("MANUAL", "PLANO").contains(origen))
            throw error(HttpStatus.BAD_REQUEST, "El origen debe ser MANUAL o PLANO.");
        ListaMateriales lista = listas.save(new ListaMateriales(comprador, request.nombre().strip(), origen, LocalDateTime.now()));
        return respuestaLista(lista);
    }

    @Transactional
    public ItemListaResponse agregarItem(String email, Long idLista, ItemListaRequest request) {
        Usuario comprador = comprador(email);
        ListaMateriales lista = listaPropia(idLista, comprador.getIdUsuario());
        asegurarEditable(lista);
        if (request == null || (request.idProducto() == null && (request.nombreProducto() == null || request.nombreProducto().isBlank())))
            throw error(HttpStatus.BAD_REQUEST, "Seleccioná un producto.");
        if (request.cantidad() == null || request.cantidad().compareTo(BigDecimal.ZERO) <= 0)
            throw error(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor que cero.");
        if (request.cantidad().stripTrailingZeros().scale() > 2)
            throw error(HttpStatus.BAD_REQUEST, "La cantidad admite hasta dos decimales.");
        Producto producto = request.idProducto() == null ? null : productos.findById(request.idProducto())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró el producto."));
        String nombreProducto = producto == null ? requerido(request.nombreProducto(), "Producto", 200) : producto.getNombre();
        UnidadMedida unidad = request.idUnidad() == null
                ? (producto == null ? null : producto.getUnidad())
                : unidades.findById(request.idUnidad()).orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "No se encontró la unidad de medida."));
        if (unidad == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Elegí una unidad de medida.");
        validarCantidad(unidad, request.cantidad());
        String observaciones = request.observaciones() == null ? null : request.observaciones().strip();
        if (observaciones != null && observaciones.length() > 255)
            throw error(HttpStatus.BAD_REQUEST, "Las observaciones admiten hasta 255 caracteres.");
        ItemLista item = new ItemLista(lista, producto, request.cantidad(), observaciones);
        item.setNombreProducto(nombreProducto);
        item.setUnidad(unidad);
        item = itemsLista.save(item);
        return respuestaItem(item);
    }

    @Transactional
    public void eliminarItem(String email, Long idLista, Long idItem) {
        Usuario comprador = comprador(email);
        ListaMateriales lista = listaPropia(idLista, comprador.getIdUsuario());
        asegurarEditable(lista);
        ItemLista item = itemsLista.findByIdItemListaAndListaIdLista(idItem, idLista)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró ese producto en tu lista."));
        itemsLista.delete(item);
    }

    @Transactional
    public void eliminarPublicacion(String email, Long idLista) {
        Usuario comprador = comprador(email);
        listaPropia(idLista, comprador.getIdUsuario());
        SolicitudCotizacion solicitud = solicitudes.findFirstByListaIdListaOrderByFechaSolicitudDesc(idLista)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No hay una publicacion activa para esta lista."));
        solicitud = solicitudes.findByIdForUpdate(solicitud.getIdSolicitud())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontro la publicacion."));
        if (!"PUBLICADA".equalsIgnoreCase(solicitud.getEstado()))
            throw error(HttpStatus.CONFLICT, "La publicacion ya fue retirada o cerrada por una compra.");
        solicitud.setEstado("CANCELADA");
        solicitudes.save(solicitud);
    }

    @Transactional
    public SolicitudProveedorResponse solicitarCotizaciones(String email, Long idLista) {
        Usuario comprador = comprador(email);
        ListaMateriales lista = listaPropia(idLista, comprador.getIdUsuario());
        asegurarEditable(lista);
        if (itemsLista.findAllByListaIdListaOrderByIdItemLista(idLista).isEmpty())
            throw error(HttpStatus.BAD_REQUEST, "Agregá al menos un producto antes de solicitar cotizaciones.");
        SolicitudCotizacion solicitud = solicitudes.save(new SolicitudCotizacion(lista, comprador, LocalDateTime.now()));
        return respuestaSolicitud(solicitud);
    }

    @Transactional(readOnly = true)
    public List<SolicitudProveedorResponse> solicitudesDisponibles(String email) {
        Empresa empresa = empresaProveedor(email);
        return solicitudes.findAllByOrderByFechaSolicitudDesc().stream()
                .filter(s -> "PUBLICADA".equalsIgnoreCase(s.getEstado()))
                .filter(s -> !cotizaciones.existsBySolicitudIdSolicitudAndEstado(s.getIdSolicitud(), "ACEPTADA"))
                .filter(s -> !cotizaciones.existsBySolicitudIdSolicitudAndEmpresaProveedorIdEmpresa(
                        s.getIdSolicitud(), empresa.getIdEmpresa()))
                .map(this::respuestaSolicitud).toList();
    }

    @Transactional
    public CotizacionFlujoResponse responderCotizacion(String email, Long idSolicitud, CotizarSolicitudRequest request) {
        Empresa empresa = empresaProveedor(email);
        SolicitudCotizacion solicitud = solicitudes.findByIdForUpdate(idSolicitud)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró la solicitud."));
        if (!"PUBLICADA".equalsIgnoreCase(solicitud.getEstado()))
            throw error(HttpStatus.CONFLICT, "Esta solicitud ya no esta disponible para cotizar.");
        if (cotizaciones.existsBySolicitudIdSolicitudAndEmpresaProveedorIdEmpresa(idSolicitud, empresa.getIdEmpresa()))
            throw error(HttpStatus.CONFLICT, "Ya respondiste esta solicitud.");
        if (request == null || request.items() == null || request.items().isEmpty())
            throw error(HttpStatus.BAD_REQUEST, "Cotizá al menos un producto solicitado.");
        int horas = request.horasValidez() == null ? 48 : request.horasValidez();
        if (horas < 1 || horas > 720) throw error(HttpStatus.BAD_REQUEST, "La validez debe estar entre 1 y 720 horas.");

        List<ItemLista> solicitados = itemsLista.findAllByListaIdListaOrderByIdItemLista(solicitud.getLista().getIdLista());
        CotizacionProveedor cotizacion = new CotizacionProveedor(solicitud, empresa, null, horas,
                LocalDateTime.now().plusHours(horas), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, "RESPONDIDA");
        cotizacion.setFechaRespuesta(LocalDateTime.now());
        cotizacion = cotizaciones.save(cotizacion);
        BigDecimal subtotal = BigDecimal.ZERO;
        List<Long> itemsCotizados = new ArrayList<>();
        for (CotizarSolicitudRequest.ItemCotizadoRequest linea : request.items()) {
            if (linea == null || linea.idItemLista() == null || itemsCotizados.contains(linea.idItemLista()))
                throw error(HttpStatus.BAD_REQUEST, "La cotización contiene un producto inválido o repetido.");
            ItemLista solicitado = solicitados.stream().filter(i -> i.getIdItemLista().equals(linea.idItemLista()))
                    .findFirst().orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "Solo podés cotizar productos de esta solicitud."));
            if (linea.cantidadCotizada() == null || linea.cantidadCotizada().compareTo(BigDecimal.ZERO) <= 0
                    || linea.cantidadCotizada().compareTo(solicitado.getCantidad()) != 0)
                throw error(HttpStatus.BAD_REQUEST, "La cantidad cotizada debe coincidir con la cantidad solicitada por el comprador.");
            if (linea.cantidadCotizada().stripTrailingZeros().scale() > 2)
                throw error(HttpStatus.BAD_REQUEST, "La cantidad cotizada admite hasta dos decimales.");
            validarCantidad(unidadDe(solicitado), linea.cantidadCotizada());
            if (linea.precioUnitario() == null || linea.precioUnitario().compareTo(BigDecimal.ZERO) < 0)
                throw error(HttpStatus.BAD_REQUEST, "El precio unitario no puede ser negativo.");
            if (linea.precioUnitario().stripTrailingZeros().scale() > 2)
                throw error(HttpStatus.BAD_REQUEST, "El precio unitario admite hasta dos decimales.");
            BigDecimal importe = linea.precioUnitario().multiply(linea.cantidadCotizada());
            itemsCotizacion.save(new ItemCotizacion(cotizacion, solicitado, linea.cantidadCotizada(), linea.precioUnitario(), importe));
            subtotal = subtotal.add(importe);
            itemsCotizados.add(linea.idItemLista());
        }
        cotizacion.setSubtotal(subtotal);
        cotizacion.setTotal(subtotal);
        cotizacion = cotizaciones.save(cotizacion);
        return respuestaCotizacion(cotizacion);
    }

    @Transactional(readOnly = true)
    public List<CotizacionFlujoResponse> misCotizaciones(String email) {
        Usuario comprador = comprador(email);
        List<Long> ids = solicitudes.findAllByUsuarioCompradorIdUsuarioOrderByFechaSolicitudDesc(comprador.getIdUsuario())
                .stream().filter(s -> "PUBLICADA".equalsIgnoreCase(s.getEstado()))
                .filter(s -> !cotizaciones.existsBySolicitudIdSolicitudAndEstado(s.getIdSolicitud(), "ACEPTADA"))
                .map(SolicitudCotizacion::getIdSolicitud).toList();
        if (ids.isEmpty()) return List.of();
        return cotizaciones.findAllBySolicitudIdSolicitudIn(ids).stream().map(this::respuestaCotizacion).toList();
    }

    @Transactional
    public CotizacionFlujoResponse decidirCotizacion(String email, Long idCotizacion, String decision) {
        Usuario comprador = comprador(email);
        CotizacionProveedor elegida = cotizaciones.findByIdForUpdate(idCotizacion)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró esa cotización en tu cuenta."));
        if (!"RESPONDIDA".equalsIgnoreCase(elegida.getEstado()))
            throw error(HttpStatus.CONFLICT, "Esta cotización ya fue resuelta o venció.");
        if (!elegida.getSolicitud().getUsuarioComprador().getIdUsuario().equals(comprador.getIdUsuario()))
            throw error(HttpStatus.NOT_FOUND, "Cotizacion no encontrada.");
        SolicitudCotizacion solicitud = solicitudes.findByIdForUpdate(elegida.getSolicitud().getIdSolicitud())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Solicitud no encontrada."));
        if (!"PUBLICADA".equalsIgnoreCase(solicitud.getEstado()))
            throw error(HttpStatus.CONFLICT, "La publicacion ya no esta disponible para decidir.");
        if (elegida.getFechaExpiracion() != null && elegida.getFechaExpiracion().isBefore(LocalDateTime.now()))
            throw error(HttpStatus.CONFLICT, "La cotizacion vencio. Actualiza la lista para ver otras propuestas.");
        if ("ACEPTAR".equalsIgnoreCase(decision)) {
            if (cotizaciones.existsBySolicitudIdSolicitudAndEstado(elegida.getSolicitud().getIdSolicitud(), "ACEPTADA"))
                throw error(HttpStatus.CONFLICT, "Ya se acepto otra cotizacion para esta solicitud.");
            if (ordenes.existsByCotizacionIdCotizacion(idCotizacion))
                throw error(HttpStatus.CONFLICT, "Esta cotizacion ya genero una orden.");
            elegida.setEstado("ACEPTADA");
            solicitud.setEstado("CERRADA");
            for (CotizacionProveedor otra : cotizaciones.findAllBySolicitudIdSolicitudIn(
                    List.of(elegida.getSolicitud().getIdSolicitud()))) {
                if (!otra.getIdCotizacion().equals(idCotizacion) && "RESPONDIDA".equalsIgnoreCase(otra.getEstado()))
                    otra.setEstado("RECHAZADA");
            }
            crearOrdenDesdeCotizacion(comprador, elegida);
            solicitudes.save(solicitud);
        } else if ("RECHAZAR".equalsIgnoreCase(decision)) {
            elegida.setEstado("RECHAZADA");
        } else {
            throw error(HttpStatus.BAD_REQUEST, "La decisión debe ser ACEPTAR o RECHAZAR.");
        }
        cotizaciones.save(elegida);
        return respuestaCotizacion(elegida);
    }

    private void crearOrdenDesdeCotizacion(Usuario comprador, CotizacionProveedor cotizacion) {
        List<ItemCotizacion> lineas = itemsCotizacion.findAllByCotizacionIdCotizacion(cotizacion.getIdCotizacion());
        if (lineas.isEmpty()) throw error(HttpStatus.CONFLICT, "La cotizacion no tiene productos para generar una orden.");
        Pedido pedido = pedidos.save(new Pedido(comprador, "EN_CURSO", cotizacion.getTotal()));
        OrdenProveedor orden = ordenes.save(new OrdenProveedor(pedido, cotizacion.getEmpresaProveedor(), cotizacion,
                "CONFIRMADO", cotizacion.getTotal()));
        for (ItemCotizacion linea : lineas) {
            ItemLista itemLista = linea.getItemLista();
            ItemOrden itemOrden = new ItemOrden(orden, itemLista.getProducto(), linea.getCantidadCotizada(),
                    linea.getPrecioUnitario(), linea.getSubtotalItem());
            itemOrden.setPrecioBaseUnitario(linea.getPrecioUnitario());
            itemsOrden.save(itemOrden);
        }
        historialOrdenes.save(new HistorialEstadoOrden(orden, "CONFIRMADO", LocalDateTime.now(),
                "Orden confirmada al aceptar el comprador la cotizacion #" + cotizacion.getIdCotizacion() + "."));
    }

    private ListaMaterialResponse respuestaLista(ListaMateriales lista) {
        SolicitudCotizacion solicitud = solicitudes.findFirstByListaIdListaOrderByFechaSolicitudDesc(lista.getIdLista()).orElse(null);
        return new ListaMaterialResponse(lista.getIdLista(), lista.getNombre(), lista.getOrigen(), lista.getFechaCreacion(),
                solicitud == null ? null : solicitud.getIdSolicitud(),
                solicitud == null ? null : solicitud.getEstado(),
                solicitud == null ? null : solicitud.getFechaSolicitud(),
                itemsLista.findAllByListaIdListaOrderByIdItemLista(lista.getIdLista()).stream().map(this::respuestaItem).toList());
    }

    private ItemListaResponse respuestaItem(ItemLista item) {
        Producto p = item.getProducto();
        String nombre = item.getNombreProducto() != null ? item.getNombreProducto() : p.getNombre();
        return new ItemListaResponse(item.getIdItemLista(), p == null ? null : p.getIdProducto(), nombre,
                p == null ? null : p.getMarca(), p == null ? "Personalizado" : p.getCategoria().getNombre(),
                unidadDe(item).getAbreviatura(), item.getCantidad(), item.getObservaciones());
    }

    private SolicitudProveedorResponse respuestaSolicitud(SolicitudCotizacion solicitud) {
        return new SolicitudProveedorResponse(solicitud.getIdSolicitud(), solicitud.getLista().getNombre(),
                solicitud.getUsuarioComprador().getNombreCompleto(), solicitud.getFechaSolicitud(),
                itemsLista.findAllByListaIdListaOrderByIdItemLista(solicitud.getLista().getIdLista())
                        .stream().map(this::respuestaItem).toList());
    }

    private CotizacionFlujoResponse respuestaCotizacion(CotizacionProveedor cotizacion) {
        List<CotizacionFlujoResponse.ItemCotizadoResponse> items = itemsCotizacion
                .findAllByCotizacionIdCotizacion(cotizacion.getIdCotizacion()).stream().map(item -> {
                    ItemLista itemLista = item.getItemLista();
                    Producto p = itemLista.getProducto();
                    return new CotizacionFlujoResponse.ItemCotizadoResponse(item.getItemLista().getIdItemLista(),
                            itemLista.getNombreProducto() != null ? itemLista.getNombreProducto() : p.getNombre(),
                            unidadDe(itemLista).getAbreviatura(), itemLista.getCantidad(),
                            item.getCantidadCotizada(), item.getPrecioUnitario(), item.getSubtotalItem());
                }).toList();
        return new CotizacionFlujoResponse(cotizacion.getIdCotizacion(), cotizacion.getSolicitud().getIdSolicitud(),
                cotizacion.getSolicitud().getLista().getNombre(), cotizacion.getEmpresaProveedor().getRazonSocial(), cotizacion.getFechaRespuesta(),
                cotizacion.getFechaExpiracion(), cotizacion.getEstado(), cotizacion.getSubtotal(),
                cotizacion.getMontoDescuento(), cotizacion.getTotal(), items);
    }

    private void asegurarEditable(ListaMateriales lista) {
        if (solicitudes.existsByListaIdLista(lista.getIdLista()))
            throw error(HttpStatus.CONFLICT, "La lista ya fue enviada a cotizar y no se puede modificar.");
    }

    private ListaMateriales listaPropia(Long idLista, Long idUsuario) {
        return listas.findByIdListaAndUsuarioCompradorIdUsuario(idLista, idUsuario)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró esa lista en tu cuenta."));
    }

    private Usuario comprador(String email) {
        Usuario usuario = usuarios.findFirstByEmailIgnoreCase(email)
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "No se encontró la sesión."));
        if (usuario.getRol() == null || !"COMPRADOR".equals(usuario.getRol().getNombre()))
            throw error(HttpStatus.FORBIDDEN, "Esta acción es solo para compradores.");
        return usuario;
    }

    private Empresa empresaProveedor(String email) {
        Usuario usuario = usuarios.findFirstByEmailIgnoreCase(email)
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "No se encontró la sesión."));
        if (usuario.getRol() == null || !"PROVEEDOR".equals(usuario.getRol().getNombre()))
            throw error(HttpStatus.FORBIDDEN, "Esta acción es solo para proveedores.");
        Empresa empresa = empresas.findByUsuarioId(usuario.getIdUsuario())
                .orElseThrow(() -> error(HttpStatus.CONFLICT, "Tu cuenta no tiene una empresa asociada."));
        if (empresa.getEstadoAprobacion() != EstadoAprobacion.APROBADA)
            throw error(HttpStatus.FORBIDDEN, "Tu empresa debe estar aprobada para cotizar.");
        return empresa;
    }

    private UnidadMedida unidadDe(ItemLista item) {
        return item.getUnidad() != null ? item.getUnidad() : item.getProducto().getUnidad();
    }

    private void validarCantidad(UnidadMedida unidadProducto, BigDecimal cantidad) {
        String unidad = unidadProducto.getAbreviatura().toLowerCase();
        boolean fraccionable = List.of("kg", "l", "m2", "m3", "ml", "tn").contains(unidad);
        if (!fraccionable && cantidad.stripTrailingZeros().scale() > 0)
            throw error(HttpStatus.BAD_REQUEST, "La unidad " + unidadProducto.getNombre() + " requiere una cantidad entera.");
    }

    private String requerido(String valor, String campo, int maximo) {
        String limpio = valor == null ? "" : valor.strip();
        if (limpio.isEmpty()) throw error(HttpStatus.BAD_REQUEST, "Completá el campo " + campo + ".");
        if (limpio.length() > maximo)
            throw error(HttpStatus.BAD_REQUEST, campo + " admite hasta " + maximo + " caracteres.");
        return limpio;
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }
}
