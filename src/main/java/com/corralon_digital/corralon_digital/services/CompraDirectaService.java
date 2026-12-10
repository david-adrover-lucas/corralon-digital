package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.flujo.CompraDirectaRequest;
import com.corralon_digital.corralon_digital.dto.flujo.PedidoDirectoResponse;
import com.corralon_digital.corralon_digital.models.*;
import com.corralon_digital.corralon_digital.repository.*;

@Service
public class CompraDirectaService {
    private final UsuarioRepository usuarios;
    private final EmpresaRepository empresas;
    private final OfertaProveedorRepository ofertas;
    private final PedidoRepository pedidos;
    private final OrdenProveedorRepository ordenes;
    private final ItemOrdenRepository items;
    private final EnvioRepository envios;
    private final HistorialEstadoOrdenRepository historial;
    private final ItemCotizacionRepository itemsCotizacion;
    private final SolicitudCotizacionRepository solicitudes;
    private final CotizacionProveedorRepository cotizaciones;
    private final PromocionOfertaRepository promociones;
    private final TramoPromocionOfertaRepository tramosPromocion;

    public CompraDirectaService(UsuarioRepository usuarios, EmpresaRepository empresas, OfertaProveedorRepository ofertas,
            PedidoRepository pedidos, OrdenProveedorRepository ordenes, ItemOrdenRepository items,
            EnvioRepository envios, HistorialEstadoOrdenRepository historial, ItemCotizacionRepository itemsCotizacion,
            SolicitudCotizacionRepository solicitudes, CotizacionProveedorRepository cotizaciones,
            PromocionOfertaRepository promociones, TramoPromocionOfertaRepository tramosPromocion) {
        this.usuarios = usuarios;
        this.empresas = empresas;
        this.ofertas = ofertas;
        this.pedidos = pedidos;
        this.ordenes = ordenes;
        this.items = items;
        this.envios = envios;
        this.historial = historial;
        this.itemsCotizacion = itemsCotizacion;
        this.solicitudes = solicitudes;
        this.cotizaciones = cotizaciones;
        this.promociones = promociones;
        this.tramosPromocion = tramosPromocion;
    }

    @Transactional
    public PedidoDirectoResponse comprar(String email, CompraDirectaRequest request) {
        Usuario comprador = usuarioConRol(email, "COMPRADOR");
        if (request == null || request.items() == null || request.items().isEmpty())
            throw error(HttpStatus.BAD_REQUEST, "Agregá al menos un producto a la compra.");
        HashSet<Long> ids = new HashSet<>();
        for (var linea : request.items()) {
            if (linea == null || linea.idOferta() == null || !ids.add(linea.idOferta()))
                throw error(HttpStatus.BAD_REQUEST, "La compra contiene una publicación inválida o repetida.");
            validarCantidad(linea.cantidad());
        }

        Map<Long, List<LineaConfirmada>> porProveedor = new TreeMap<>();
        for (var linea : request.items().stream().sorted(Comparator.comparing(CompraDirectaRequest.ItemCompra::idOferta)).toList()) {
            OfertaProveedor oferta = ofertas.findByIdForUpdate(linea.idOferta())
                    .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "Una de las publicaciones ya no existe."));
            if (!Boolean.TRUE.equals(oferta.getActivo())
                    || oferta.getEmpresaProveedor().getEstadoAprobacion() != EstadoAprobacion.APROBADA
                    || !"ACTIVO".equalsIgnoreCase(oferta.getEmpresaProveedor().getUsuario().getEstado()))
                throw error(HttpStatus.CONFLICT, "Una publicación dejó de estar disponible. Actualizá el catálogo.");
            validarCantidadProducto(oferta.getProducto(), linea.cantidad());
            if (oferta.getStock().compareTo(linea.cantidad()) < 0)
                throw error(HttpStatus.CONFLICT, "Stock insuficiente para " + oferta.getProducto().getNombre()
                        + ". Disponible: " + oferta.getStock() + " " + oferta.getProducto().getUnidad().getAbreviatura() + ".");
            PrecioConfirmado precio = calcularPrecioConfirmado(oferta, linea.cantidad());
            oferta.setStock(oferta.getStock().subtract(linea.cantidad()));
            oferta.setStockActualizadoEn(LocalDateTime.now());
            ofertas.save(oferta);
            porProveedor.computeIfAbsent(oferta.getEmpresaProveedor().getIdEmpresa(), ignored -> new ArrayList<>())
                    .add(new LineaConfirmada(oferta, linea.cantidad(), precio.precioBaseUnitario(),
                            precio.precioUnitarioFinal(), precio.subtotal(), precio.descuentoTotal(),
                            precio.promocion(), precio.descripcionPromocion()));
        }

        BigDecimal totalPedido = porProveedor.values().stream().flatMap(List::stream)
                .map(LineaConfirmada::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        Pedido pedido = pedidos.save(new Pedido(comprador, "PENDIENTE", totalPedido));
        for (List<LineaConfirmada> lineas : porProveedor.values()) {
            Empresa proveedor = lineas.get(0).oferta().getEmpresaProveedor();
            BigDecimal totalOrden = lineas.stream().map(LineaConfirmada::subtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
            OrdenProveedor orden = ordenes.save(new OrdenProveedor(pedido, proveedor, null, "PENDIENTE", totalOrden));
            for (LineaConfirmada linea : lineas) {
                ItemOrden item = new ItemOrden(orden, linea.oferta().getProducto(), linea.cantidad(),
                        linea.precioUnitarioFinal(), linea.subtotal());
                item.setOferta(linea.oferta());
                item.setPrecioBaseUnitario(linea.precioBaseUnitario());
                item.setDescuentoTotal(linea.descuentoTotal());
                item.setPromocionAplicada(linea.promocion());
                item.setDescripcionPromocionAplicada(linea.descripcionPromocion());
                items.save(item);
            }
            historial.save(new HistorialEstadoOrden(orden, "PENDIENTE", LocalDateTime.now(), "Compra directa: stock reservado."));
        }
        return respuesta(pedido, ordenes.findAllByPedidoUsuarioCompradorIdUsuarioOrderByIdOrdenDesc(comprador.getIdUsuario())
                .stream().filter(o -> o.getPedido().getIdPedido().equals(pedido.getIdPedido())).toList());
    }

    @Transactional(readOnly = true)
    public List<PedidoDirectoResponse> misPedidos(String email) {
        Usuario comprador = usuarioConRol(email, "COMPRADOR");
        Map<Long, List<OrdenProveedor>> porPedido = ordenes
                .findAllByPedidoUsuarioCompradorIdUsuarioOrderByIdOrdenDesc(comprador.getIdUsuario()).stream()
                .collect(java.util.stream.Collectors.groupingBy(o -> o.getPedido().getIdPedido(), TreeMap::new,
                        java.util.stream.Collectors.toList()));
        return porPedido.values().stream().map(grupo -> respuesta(grupo.get(0).getPedido(), grupo)).toList();
    }

    @Transactional(readOnly = true)
    public List<PedidoDirectoResponse.OrdenDirecta> pedidosProveedor(String email) {
        Empresa proveedor = empresaProveedor(email);
        return ordenes.findAllByEmpresaProveedorIdEmpresaOrderByIdOrdenDesc(proveedor.getIdEmpresa()).stream()
                .map(this::respuestaOrden).toList();
    }

    @Transactional
    public PedidoDirectoResponse.OrdenDirecta decidirProveedor(String email, Long idOrden, String decision) {
        Empresa proveedor = empresaProveedor(email);
        OrdenProveedor orden = ordenes.findByIdForUpdate(idOrden)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró el pedido."));
        if (!orden.getEmpresaProveedor().getIdEmpresa().equals(proveedor.getIdEmpresa()))
            throw error(HttpStatus.NOT_FOUND, "No se encontró ese pedido en tu cuenta.");
        if (orden.getCotizacion() != null && "PENDIENTE".equalsIgnoreCase(orden.getEstado())
                && ("EN_CAMINO".equalsIgnoreCase(decision) || "RETIRADO".equalsIgnoreCase(decision))) {
            SolicitudCotizacion solicitud = solicitudes.findByIdForUpdate(orden.getCotizacion().getSolicitud().getIdSolicitud())
                    .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontro la solicitud de cotizacion."));
            if ("PENDIENTE_PROVEEDOR".equalsIgnoreCase(solicitud.getEstado())) cerrarSolicitudAceptadaPorAmbos(orden);
            orden.setEstado("CONFIRMADO");
            historial.save(new HistorialEstadoOrden(orden, "CONFIRMADO", LocalDateTime.now(),
                    "Orden confirmada automaticamente por la seleccion del comprador."));
        }
        if ("CONFIRMAR".equalsIgnoreCase(decision) && "PENDIENTE".equalsIgnoreCase(orden.getEstado())) {
            if (orden.getCotizacion() != null) cerrarSolicitudAceptadaPorAmbos(orden);
            orden.setEstado("CONFIRMADO");
            historial.save(new HistorialEstadoOrden(orden, "CONFIRMADO", LocalDateTime.now(), "Pedido confirmado por el proveedor."));
        } else if ("RECHAZAR".equalsIgnoreCase(decision) && "PENDIENTE".equalsIgnoreCase(orden.getEstado())) {
            devolverStock(orden);
            if (orden.getCotizacion() != null) reabrirSolicitudRechazada(orden);
            orden.setEstado("RECHAZADO");
            historial.save(new HistorialEstadoOrden(orden, "RECHAZADO", LocalDateTime.now(), "Pedido rechazado; stock devuelto."));
        } else if ("EN_CAMINO".equalsIgnoreCase(decision) && "CONFIRMADO".equalsIgnoreCase(orden.getEstado())) {
            if (envios.existsByOrdenIdOrden(orden.getIdOrden()))
                throw error(HttpStatus.CONFLICT, "El envío de este pedido ya fue registrado.");
            envios.save(new Envio(orden, null, LocalDateTime.now(), null, null));
            orden.setEstado("EN_CAMINO");
            historial.save(new HistorialEstadoOrden(orden, "EN_CAMINO", LocalDateTime.now(), "El pedido fue despachado por el proveedor."));
        } else if ("RETIRADO".equalsIgnoreCase(decision) && "CONFIRMADO".equalsIgnoreCase(orden.getEstado())) {
            orden.setEstado("RETIRADO");
            historial.save(new HistorialEstadoOrden(orden, "RETIRADO", LocalDateTime.now(), "El comprador retiró el pedido en el proveedor."));
        } else if ("ENTREGADO".equalsIgnoreCase(decision) && "EN_CAMINO".equalsIgnoreCase(orden.getEstado())) {
            Envio envio = envios.findByOrdenIdOrden(orden.getIdOrden())
                    .orElseThrow(() -> error(HttpStatus.CONFLICT, "No se encontró el envío de este pedido."));
            envio.setFechaEntregaReal(LocalDateTime.now());
            envios.save(envio);
            orden.setEstado("ENTREGADO");
            historial.save(new HistorialEstadoOrden(orden, "ENTREGADO", LocalDateTime.now(), "El pedido fue entregado al comprador."));
        } else {
            throw error(HttpStatus.CONFLICT, "La acción no corresponde al estado actual del pedido.");
        }
        ordenes.save(orden);
        actualizarEstadoPedido(orden.getPedido());
        return respuestaOrden(orden);
    }

    private void cerrarSolicitudAceptadaPorAmbos(OrdenProveedor orden) {
        SolicitudCotizacion solicitud = solicitudes.findByIdForUpdate(orden.getCotizacion().getSolicitud().getIdSolicitud())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontro la solicitud de cotizacion."));
        if (!"PENDIENTE_PROVEEDOR".equalsIgnoreCase(solicitud.getEstado()))
            throw error(HttpStatus.CONFLICT, "La solicitud ya no esta pendiente de confirmacion del proveedor.");
        solicitud.setEstado("CERRADA");
        solicitudes.save(solicitud);
        for (CotizacionProveedor propuesta : cotizaciones.findAllBySolicitudIdSolicitudIn(
                List.of(solicitud.getIdSolicitud()))) {
            if (!propuesta.getIdCotizacion().equals(orden.getCotizacion().getIdCotizacion())
                    && "RESPONDIDA".equalsIgnoreCase(propuesta.getEstado())) {
                propuesta.setEstado("RECHAZADA");
                cotizaciones.save(propuesta);
            }
        }
    }

    private void reabrirSolicitudRechazada(OrdenProveedor orden) {
        SolicitudCotizacion solicitud = solicitudes.findByIdForUpdate(orden.getCotizacion().getSolicitud().getIdSolicitud())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontro la solicitud de cotizacion."));
        if (!"PENDIENTE_PROVEEDOR".equalsIgnoreCase(solicitud.getEstado()))
            throw error(HttpStatus.CONFLICT, "La solicitud ya no puede reabrirse para cotizar.");
        solicitud.setEstado("PUBLICADA");
        solicitudes.save(solicitud);
        CotizacionProveedor propuesta = orden.getCotizacion();
        propuesta.setEstado("RECHAZADA");
        cotizaciones.save(propuesta);
    }

    @Transactional
    public PedidoDirectoResponse.OrdenDirecta cancelarComprador(String email, Long idOrden) {
        Usuario comprador = usuarioConRol(email, "COMPRADOR");
        OrdenProveedor orden = ordenes.findByIdForUpdate(idOrden)
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró el pedido."));
        if (!orden.getPedido().getUsuarioComprador().getIdUsuario().equals(comprador.getIdUsuario()))
            throw error(HttpStatus.NOT_FOUND, "No se encontró ese pedido en tu cuenta.");
        if (!"PENDIENTE".equalsIgnoreCase(orden.getEstado()))
            throw error(HttpStatus.CONFLICT, "Solo podés cancelar pedidos que el proveedor todavía no confirmó.");
        List<ItemOrden> lineas = items.findAllByOrdenIdOrden(orden.getIdOrden());
        if (lineas.isEmpty() || lineas.stream().anyMatch(item -> item.getOferta() == null))
            throw error(HttpStatus.CONFLICT, "La cancelación automática de stock solo está disponible para compras directas del catálogo.");
        devolverStock(orden);
        orden.setEstado("CANCELADO");
        ordenes.save(orden);
        historial.save(new HistorialEstadoOrden(orden, "CANCELADO", LocalDateTime.now(), "Pedido cancelado por el comprador; stock devuelto."));
        actualizarEstadoPedido(orden.getPedido());
        return respuestaOrden(orden);
    }

    private void devolverStock(OrdenProveedor orden) {
        List<ItemOrden> lineas = items.findAllByOrdenIdOrden(orden.getIdOrden());
        for (ItemOrden item : lineas.stream().filter(i -> i.getOferta() != null)
                .sorted(Comparator.comparing(i -> i.getOferta().getIdOferta())).toList()) {
            OfertaProveedor oferta = ofertas.findByIdForUpdate(item.getOferta().getIdOferta())
                    .orElseThrow(() -> error(HttpStatus.CONFLICT, "No se pudo devolver el stock de una publicación."));
            oferta.setStock(oferta.getStock().add(item.getCantidad()));
            oferta.setStockActualizadoEn(LocalDateTime.now());
            ofertas.save(oferta);
        }
    }

    private void actualizarEstadoPedido(Pedido pedido) {
        List<OrdenProveedor> delPedido = ordenes.findAllByPedidoUsuarioCompradorIdUsuarioOrderByIdOrdenDesc(
                pedido.getUsuarioComprador().getIdUsuario()).stream()
                .filter(o -> o.getPedido().getIdPedido().equals(pedido.getIdPedido())).toList();
        if (delPedido.stream().allMatch(o -> List.of("CANCELADO", "RECHAZADO").contains(o.getEstado().toUpperCase())))
            pedido.setEstadoGeneral("CANCELADO");
        else if (delPedido.stream().allMatch(o -> List.of("RETIRADO", "ENTREGADO", "CANCELADO", "RECHAZADO")
                .contains(o.getEstado().toUpperCase())))
            pedido.setEstadoGeneral("FINALIZADO");
        else if (delPedido.stream().allMatch(o -> !"PENDIENTE".equalsIgnoreCase(o.getEstado())))
            pedido.setEstadoGeneral("EN_CURSO");
        pedidos.save(pedido);
    }

    private PedidoDirectoResponse respuesta(Pedido pedido, List<OrdenProveedor> listaOrdenes) {
        return new PedidoDirectoResponse(pedido.getIdPedido(), pedido.getEstadoGeneral(), pedido.getTotalGeneral(),
                listaOrdenes.stream().map(this::respuestaOrden).toList());
    }

    private PedidoDirectoResponse.OrdenDirecta respuestaOrden(OrdenProveedor orden) {
        List<PedidoDirectoResponse.LineaPedido> lineas;
        if (orden.getCotizacion() != null) {
            lineas = itemsCotizacion.findAllByCotizacionIdCotizacion(orden.getCotizacion().getIdCotizacion()).stream()
                    .map(linea -> {
                        ItemLista solicitado = linea.getItemLista();
                        Producto producto = solicitado.getProducto();
                        UnidadMedida unidad = solicitado.getUnidad() != null ? solicitado.getUnidad()
                                : producto == null ? null : producto.getUnidad();
                        String nombre = solicitado.getNombreProducto() != null ? solicitado.getNombreProducto()
                                : producto == null ? "Producto cotizado" : producto.getNombre();
                        return new PedidoDirectoResponse.LineaPedido(null,
                                producto == null ? null : producto.getIdProducto(), nombre,
                                unidad == null ? "" : unidad.getAbreviatura(), linea.getCantidadCotizada(),
                                linea.getPrecioUnitario(), linea.getSubtotalItem(), linea.getPrecioUnitario(),
                                BigDecimal.ZERO, null);
                    }).toList();
        } else {
            lineas = items.findAllByOrdenIdOrden(orden.getIdOrden()).stream()
                    .map(item -> new PedidoDirectoResponse.LineaPedido(
                            item.getOferta() == null ? null : item.getOferta().getIdOferta(),
                            item.getProducto().getIdProducto(), item.getProducto().getNombre(),
                            item.getProducto().getUnidad().getAbreviatura(), item.getCantidad(),
                            item.getPrecioUnitario(), item.getSubtotal(),
                            item.getPrecioBaseUnitario() == null ? item.getPrecioUnitario() : item.getPrecioBaseUnitario(),
                            item.getDescuentoTotal() == null ? BigDecimal.ZERO : item.getDescuentoTotal(),
                            item.getDescripcionPromocionAplicada())).toList();
        }
        return new PedidoDirectoResponse.OrdenDirecta(orden.getIdOrden(), orden.getEmpresaProveedor().getRazonSocial(),
                orden.getEstado(), orden.getCotizacion() != null, orden.getTotal(), lineas);
    }

    private Usuario usuarioConRol(String email, String rol) {
        Usuario usuario = usuarios.findFirstByEmailIgnoreCase(email)
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "No se encontró la sesión."));
        if (usuario.getRol() == null || !rol.equals(usuario.getRol().getNombre()))
            throw error(HttpStatus.FORBIDDEN, "Esta acción es solo para " + rol.toLowerCase() + ".");
        return usuario;
    }

    private Empresa empresaProveedor(String email) {
        Usuario usuario = usuarioConRol(email, "PROVEEDOR");
        Empresa empresa = empresas.findByUsuarioId(usuario.getIdUsuario())
                .orElseThrow(() -> error(HttpStatus.CONFLICT, "Tu cuenta no tiene una empresa asociada."));
        if (empresa.getEstadoAprobacion() != EstadoAprobacion.APROBADA)
            throw error(HttpStatus.FORBIDDEN, "Tu empresa debe estar aprobada para gestionar pedidos.");
        return empresa;
    }

    private void validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.compareTo(BigDecimal.ZERO) <= 0)
            throw error(HttpStatus.BAD_REQUEST, "La cantidad debe ser mayor que cero.");
        if (cantidad.stripTrailingZeros().scale() > 2)
            throw error(HttpStatus.BAD_REQUEST, "La cantidad admite hasta dos decimales.");
    }

    private void validarCantidadProducto(Producto producto, BigDecimal cantidad) {
        String unidad = producto.getUnidad().getAbreviatura().toLowerCase();
        boolean fraccionable = List.of("kg", "l", "m2", "m3", "ml", "tn").contains(unidad);
        if (!fraccionable && cantidad.stripTrailingZeros().scale() > 0)
            throw error(HttpStatus.BAD_REQUEST, "La unidad " + producto.getUnidad().getNombre() + " requiere cantidad entera.");
    }

    private PrecioConfirmado calcularPrecioConfirmado(OfertaProveedor oferta, BigDecimal cantidad) {
        BigDecimal precioBase = oferta.getPrecio();
        BigDecimal subtotalBase = precioBase.multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
        LocalDateTime ahora = LocalDateTime.now();
        List<PromocionOferta> vigentes = promociones.findVigentesParaCompraForUpdate(oferta.getIdOferta(), ahora);
        if (vigentes.size() > 1)
            throw error(HttpStatus.CONFLICT, "Hay promociones superpuestas para este producto. El proveedor debe corregirlas antes de confirmar la compra.");
        if (vigentes.isEmpty()) return precioBase(precioBase, subtotalBase);

        PromocionOferta promocion = vigentes.get(0);
        List<TramoPromocionOferta> tramos = tramosPromocion
                .findAllByPromocionIdForUpdate(promocion.getIdPromocion());
        if (tramos.isEmpty())
            throw error(HttpStatus.CONFLICT, "La promoción de este producto no tiene tramos de precio configurados.");

        BigDecimal condicionCompra = promocion.getTipoCondicion() == TipoCondicionPromocion.CANTIDAD
                ? cantidad : subtotalBase;
        TramoPromocionOferta tramo = tramos.stream()
                .filter(t -> minimoDelTramo(promocion, t).compareTo(condicionCompra) <= 0)
                .max(Comparator.comparing(t -> minimoDelTramo(promocion, t)))
                .orElse(null);
        if (tramo == null) return precioBase(precioBase, subtotalBase);

        BigDecimal precioFinal = tramo.getTipoBeneficio() == TipoBeneficioPromocion.PRECIO_UNITARIO
                ? tramo.getValor()
                : precioBase.multiply(new BigDecimal("100").subtract(tramo.getValor()))
                        .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
        if (precioFinal.compareTo(precioBase) > 0)
            throw error(HttpStatus.CONFLICT, "El precio promocional supera el precio base actual. El proveedor debe actualizar la promoción.");
        BigDecimal subtotalFinal = precioFinal.multiply(cantidad).setScale(2, RoundingMode.HALF_UP);
        BigDecimal descuento = subtotalBase.subtract(subtotalFinal).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);
        return new PrecioConfirmado(precioBase, precioFinal, subtotalFinal, descuento, promocion,
                descripcionRegla(promocion, tramo, oferta.getProducto().getUnidad()));
    }

    private PrecioConfirmado precioBase(BigDecimal precio, BigDecimal subtotal) {
        return new PrecioConfirmado(precio, precio, subtotal, BigDecimal.ZERO, null, null);
    }

    private BigDecimal minimoDelTramo(PromocionOferta promocion, TramoPromocionOferta tramo) {
        BigDecimal minimo = promocion.getTipoCondicion() == TipoCondicionPromocion.CANTIDAD
                ? tramo.getMinimoCantidad() : tramo.getMinimoImporte();
        if (minimo == null)
            throw error(HttpStatus.CONFLICT, "La promoción tiene un tramo incompatible con su condición de precio.");
        return minimo;
    }

    private String descripcionRegla(PromocionOferta promocion, TramoPromocionOferta tramo, UnidadMedida unidad) {
        String minimo = promocion.getTipoCondicion() == TipoCondicionPromocion.CANTIDAD
                ? (tramo.getMinimoCantidad().compareTo(BigDecimal.ZERO) == 0 ? "sin mínimo"
                        : "desde " + tramo.getMinimoCantidad().stripTrailingZeros().toPlainString() + " " + unidad.getAbreviatura())
                : (tramo.getMinimoImporte().compareTo(BigDecimal.ZERO) == 0 ? "sin mínimo"
                        : "desde $" + tramo.getMinimoImporte().setScale(2, RoundingMode.HALF_UP).toPlainString() + " en esta línea");
        String beneficio = tramo.getTipoBeneficio() == TipoBeneficioPromocion.PORCENTAJE
                ? tramo.getValor().stripTrailingZeros().toPlainString() + "% de descuento"
                : "precio unitario promocional $" + tramo.getValor().setScale(2, RoundingMode.HALF_UP).toPlainString();
        String detalle = beneficio + " " + minimo;
        return promocion.getDescripcion() == null || promocion.getDescripcion().isBlank()
                ? detalle : promocion.getDescripcion().strip() + " · " + detalle;
    }

    private ResponseStatusException error(HttpStatus status, String message) {
        return new ResponseStatusException(status, message);
    }

    private record PrecioConfirmado(BigDecimal precioBaseUnitario, BigDecimal precioUnitarioFinal,
            BigDecimal subtotal, BigDecimal descuentoTotal, PromocionOferta promocion, String descripcionPromocion) { }

    private record LineaConfirmada(OfertaProveedor oferta, BigDecimal cantidad, BigDecimal precioBaseUnitario,
            BigDecimal precioUnitarioFinal, BigDecimal subtotal, BigDecimal descuentoTotal,
            PromocionOferta promocion, String descripcionPromocion) { }
}
