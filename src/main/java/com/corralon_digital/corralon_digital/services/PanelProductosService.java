package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.panel.ProductoProveedorRequest;
import com.corralon_digital.corralon_digital.dto.panel.ActualizarInventarioOfertaRequest;
import com.corralon_digital.corralon_digital.dto.panel.ProductoPublicadoResponse;
import com.corralon_digital.corralon_digital.dto.panel.ProductoCatalogoResponse;
import com.corralon_digital.corralon_digital.models.CategoriaMaterial;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.EstadoAprobacion;
import com.corralon_digital.corralon_digital.models.OfertaProveedor;
import com.corralon_digital.corralon_digital.models.Producto;
import com.corralon_digital.corralon_digital.models.PromocionOferta;
import com.corralon_digital.corralon_digital.models.TramoPromocionOferta;
import com.corralon_digital.corralon_digital.models.UnidadMedida;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.CategoriaMaterialRepository;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;
import com.corralon_digital.corralon_digital.repository.OfertaProveedorRepository;
import com.corralon_digital.corralon_digital.repository.ProductoRepository;
import com.corralon_digital.corralon_digital.repository.PromocionOfertaRepository;
import com.corralon_digital.corralon_digital.repository.TramoPromocionOfertaRepository;
import com.corralon_digital.corralon_digital.repository.UnidadMedidaRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class PanelProductosService {
    private final OfertaProveedorRepository ofertas;
    private final ProductoRepository productos;
    private final CategoriaMaterialRepository categorias;
    private final UnidadMedidaRepository unidades;
    private final EmpresaRepository empresas;
    private final UsuarioRepository usuarios;
    private final PromocionOfertaRepository promociones;
    private final TramoPromocionOfertaRepository tramosPromocion;

    public PanelProductosService(OfertaProveedorRepository ofertas, ProductoRepository productos,
            CategoriaMaterialRepository categorias, UnidadMedidaRepository unidades,
            EmpresaRepository empresas, UsuarioRepository usuarios, PromocionOfertaRepository promociones,
            TramoPromocionOfertaRepository tramosPromocion) {
        this.ofertas = ofertas;
        this.productos = productos;
        this.categorias = categorias;
        this.unidades = unidades;
        this.empresas = empresas;
        this.usuarios = usuarios;
        this.promociones = promociones;
        this.tramosPromocion = tramosPromocion;
    }

    @Transactional(readOnly = true)
    public List<ProductoCatalogoResponse> listarCatalogoComprador() {
        List<ProductoPublicadoResponse> productosCatalogo = ofertas.listarCatalogoActivo(EstadoAprobacion.APROBADA);
        if (productosCatalogo.isEmpty()) return List.of();
        LocalDateTime ahora = LocalDateTime.now();
        List<PromocionOferta> promocionesVigentes = promociones.findVigentesParaCatalogo(
                productosCatalogo.stream().map(ProductoPublicadoResponse::idOferta).toList(), ahora);
        if (promocionesVigentes.isEmpty()) return productosCatalogo.stream().map(p -> convertir(p, null)).toList();

        List<Long> idsPromocion = promocionesVigentes.stream().map(PromocionOferta::getIdPromocion).toList();
        var precioPorOferta = productosCatalogo.stream().collect(java.util.stream.Collectors.toMap(
                ProductoPublicadoResponse::idOferta, ProductoPublicadoResponse::precio));
        var tramosPorPromocion = tramosPromocion.findAllByPromocionIdPromocionIn(idsPromocion).stream()
                .collect(java.util.stream.Collectors.groupingBy(t -> t.getPromocion().getIdPromocion()));
        var promocionPorOferta = new java.util.HashMap<Long, ProductoCatalogoResponse.Promocion>();
        for (PromocionOferta promo : promocionesVigentes) {
            Long idOferta = promo.getOferta().getIdOferta();
            if (promocionPorOferta.containsKey(idOferta)) continue;
            List<ProductoCatalogoResponse.Tramo> tramos = tramosPorPromocion
                    .getOrDefault(promo.getIdPromocion(), List.of()).stream()
                    .sorted(java.util.Comparator.comparing(t -> promo.getTipoCondicion().name().equals("CANTIDAD")
                            ? t.getMinimoCantidad() : t.getMinimoImporte()))
                    .map(t -> new ProductoCatalogoResponse.Tramo(t.getMinimoCantidad(), t.getMinimoImporte(),
                            t.getTipoBeneficio().name(), t.getValor(), precioPromocional(precioPorOferta.get(idOferta), t)))
                    .toList();
            promocionPorOferta.put(idOferta, new ProductoCatalogoResponse.Promocion(
                    promo.getDescripcion(), promo.getTipoCondicion().name(), promo.getFechaFin(), tramos));
        }
        return productosCatalogo.stream().map(p -> convertir(p, promocionPorOferta.get(p.idOferta()))).toList();
    }

    private ProductoCatalogoResponse convertir(ProductoPublicadoResponse p, ProductoCatalogoResponse.Promocion promocion) {
        return new ProductoCatalogoResponse(p.idOferta(), p.nombre(), p.descripcion(), p.marca(), p.categoria(),
                p.unidad(), p.precio(), p.stock(), p.proveedor(), p.razonSocial(), p.stockActualizadoEn(), p.activo(), promocion);
    }

    private BigDecimal precioPromocional(BigDecimal precioBase, TramoPromocionOferta tramo) {
        if (tramo.getTipoBeneficio().name().equals("PRECIO_UNITARIO")) return tramo.getValor();
        return precioBase.multiply(new BigDecimal("100").subtract(tramo.getValor()))
                .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public List<ProductoPublicadoResponse> listarPublicacionesProveedor(String email) {
        Empresa empresa = empresaProveedor(email);
        return ofertas.listarPorEmpresa(empresa.getIdEmpresa());
    }

    @Transactional
    public ProductoPublicadoResponse publicarProducto(String email, ProductoProveedorRequest request) {
        Empresa empresa = empresaProveedor(email);
        if (request == null) throw error(HttpStatus.BAD_REQUEST, "Completá los datos del producto.");
        String nombre = requerido(request.nombre(), "Nombre", 200);
        String descripcion = opcional(request.descripcion(), 500, "Descripción");
        String marca = opcional(request.marca(), 100, "Marca");
        if (request.idCategoria() == null || request.idUnidad() == null) {
            throw error(HttpStatus.BAD_REQUEST, "Seleccioná una categoría y una unidad de medida.");
        }
        if (request.precio() == null || request.precio().compareTo(BigDecimal.ZERO) <= 0) {
            throw error(HttpStatus.BAD_REQUEST, "El precio debe ser mayor a cero.");
        }
        if (request.stock() == null || request.stock().compareTo(BigDecimal.ZERO) < 0) {
            throw error(HttpStatus.BAD_REQUEST, "El stock no puede ser negativo.");
        }

        CategoriaMaterial categoria = categorias.findById(request.idCategoria())
                .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "La categoría seleccionada no existe."));
        UnidadMedida unidad = unidades.findById(request.idUnidad())
                .orElseThrow(() -> error(HttpStatus.BAD_REQUEST, "La unidad seleccionada no existe."));
        Producto producto = buscarProductoExistente(nombre, marca, categoria, unidad)
                .orElseGet(() -> productos.save(new Producto(nombre, descripcion, marca, categoria, unidad)));
        if (ofertas.existsByEmpresaProveedorIdEmpresaAndProductoIdProducto(empresa.getIdEmpresa(), producto.getIdProducto())) {
            throw error(HttpStatus.CONFLICT, "Ya publicaste este producto. Lo encontrás en tu lista de publicaciones.");
        }

        OfertaProveedor oferta = ofertas.save(new OfertaProveedor(empresa, producto, request.precio(), request.stock(),
                LocalDateTime.now(), true));
        return respuesta(oferta, producto, categoria, unidad, empresa);
    }

    @Transactional
    public ProductoPublicadoResponse cambiarEstadoPublicacion(String email, Long idOferta, Boolean activo) {
        if (activo == null) throw error(HttpStatus.BAD_REQUEST, "Indicá si la publicación debe estar activa.");
        Empresa empresa = empresaProveedor(email);
        OfertaProveedor oferta = ofertas.findByIdAndEmpresa(idOferta, empresa.getIdEmpresa())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró esa publicación en tu cuenta."));
        oferta.setActivo(activo);
        oferta.setStockActualizadoEn(LocalDateTime.now());
        oferta = ofertas.save(oferta);
        return respuesta(oferta, oferta.getProducto(), oferta.getProducto().getCategoria(),
                oferta.getProducto().getUnidad(), empresa);
    }

    @Transactional
    public ProductoPublicadoResponse actualizarInventario(String email, Long idOferta,
            ActualizarInventarioOfertaRequest request) {
        if (request == null) throw error(HttpStatus.BAD_REQUEST, "Completá el precio y el stock.");
        if (request.precio() == null || request.precio().compareTo(BigDecimal.ZERO) <= 0) {
            throw error(HttpStatus.BAD_REQUEST, "El precio debe ser mayor a cero.");
        }
        if (request.stock() == null || request.stock().compareTo(BigDecimal.ZERO) < 0) {
            throw error(HttpStatus.BAD_REQUEST, "El stock no puede ser negativo.");
        }
        Empresa empresa = empresaProveedor(email);
        OfertaProveedor oferta = ofertas.findByIdAndEmpresa(idOferta, empresa.getIdEmpresa())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró esa publicación en tu cuenta."));
        oferta.setPrecio(request.precio().setScale(2, RoundingMode.HALF_UP));
        oferta.setStock(request.stock().setScale(4, RoundingMode.HALF_UP));
        oferta.setStockActualizadoEn(LocalDateTime.now());
        oferta = ofertas.save(oferta);
        Producto producto = oferta.getProducto();
        return respuesta(oferta, producto, producto.getCategoria(), producto.getUnidad(), empresa);
    }

    @Transactional
    public void eliminarPublicacion(String email, Long idOferta) {
        Empresa empresa = empresaProveedor(email);
        OfertaProveedor oferta = ofertas.findByIdAndEmpresa(idOferta, empresa.getIdEmpresa())
                .orElseThrow(() -> error(HttpStatus.NOT_FOUND, "No se encontró esa publicación en tu cuenta."));
        ofertas.delete(oferta);
    }

    private java.util.Optional<Producto> buscarProductoExistente(String nombre, String marca,
            CategoriaMaterial categoria, UnidadMedida unidad) {
        if (marca == null) {
            return productos.findFirstByNombreIgnoreCaseAndMarcaIsNullAndCategoria_IdCategoriaAndUnidad_IdUnidad(
                    nombre, categoria.getIdCategoria(), unidad.getIdUnidad());
        }
        return productos.findFirstByNombreIgnoreCaseAndMarcaIgnoreCaseAndCategoria_IdCategoriaAndUnidad_IdUnidad(
                nombre, marca, categoria.getIdCategoria(), unidad.getIdUnidad());
    }

    private Empresa empresaProveedor(String email) {
        Usuario usuario = usuarios.findFirstByEmailIgnoreCase(email)
                .orElseThrow(() -> error(HttpStatus.UNAUTHORIZED, "No se encontró tu cuenta."));
        if (usuario.getRol() == null || !"PROVEEDOR".equals(usuario.getRol().getNombre())) {
            throw error(HttpStatus.FORBIDDEN, "Solo los proveedores pueden administrar publicaciones de productos.");
        }
        Empresa empresa = empresas.findByUsuarioId(usuario.getIdUsuario())
                .orElseThrow(() -> error(HttpStatus.CONFLICT, "Asociá una empresa antes de publicar productos."));
        if (empresa.getEstadoAprobacion() != EstadoAprobacion.APROBADA) {
            throw error(HttpStatus.FORBIDDEN, "La empresa debe estar aprobada para publicar productos.");
        }
        return empresa;
    }

    private ProductoPublicadoResponse respuesta(OfertaProveedor oferta, Producto producto,
            CategoriaMaterial categoria, UnidadMedida unidad, Empresa empresa) {
        return new ProductoPublicadoResponse(oferta.getIdOferta(), producto.getNombre(), producto.getDescripcion(),
                producto.getMarca(), categoria.getNombre(), unidad.getAbreviatura(), oferta.getPrecio(), oferta.getStock(),
                empresa.getUsuario().getNombreCompleto(), empresa.getRazonSocial(), oferta.getStockActualizadoEn(),
                Boolean.TRUE.equals(oferta.getActivo()));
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

    private ResponseStatusException error(HttpStatus status, String mensaje) {
        return new ResponseStatusException(status, mensaje);
    }
}
