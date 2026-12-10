package com.corralon_digital.corralon_digital.services;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.corralon_digital.corralon_digital.dto.panel.PanelProveedorResponse;
import com.corralon_digital.corralon_digital.dto.panel.PanelProveedorResponse.ProductoVendido;
import com.corralon_digital.corralon_digital.models.Empresa;
import com.corralon_digital.corralon_digital.models.Usuario;
import com.corralon_digital.corralon_digital.repository.EmpresaRepository;
import com.corralon_digital.corralon_digital.repository.OfertaProveedorRepository;
import com.corralon_digital.corralon_digital.repository.OrdenProveedorRepository;
import com.corralon_digital.corralon_digital.repository.UsuarioRepository;

@Service
public class PanelProveedorService {
    private static final ZoneId ZONA_HORARIA = ZoneId.of("America/Argentina/Buenos_Aires");
    private static final int LIMITE_COMPRADORES = 5;

    private final UsuarioRepository usuarios;
    private final EmpresaRepository empresas;
    private final OfertaProveedorRepository ofertas;
    private final OrdenProveedorRepository ordenes;

    public PanelProveedorService(UsuarioRepository usuarios, EmpresaRepository empresas,
            OfertaProveedorRepository ofertas, OrdenProveedorRepository ordenes) {
        this.usuarios = usuarios;
        this.empresas = empresas;
        this.ofertas = ofertas;
        this.ordenes = ordenes;
    }

    @Transactional(readOnly = true)
    public PanelProveedorResponse resumen(String email, int dias) {
        if (dias != 7 && dias != 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El período debe ser de 7 o 30 días.");
        }

        Usuario usuario = usuarios.findFirstByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesión no identifica un usuario."));
        if (usuario.getRol() == null || !"PROVEEDOR".equalsIgnoreCase(usuario.getRol().getNombre())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "El resumen está disponible para proveedores.");
        }
        Empresa empresa = empresas.findByUsuarioId(usuario.getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu cuenta todavía no tiene una empresa asociada."));

        LocalDate hoy = LocalDate.now(ZONA_HORARIA);
        LocalDate desde = hoy.minusDays(dias - 1L);
        LocalDate hasta = hoy.plusDays(1);
        LocalDateTime desdeFecha = desde.atStartOfDay();
        LocalDateTime hastaFecha = hasta.atStartOfDay();

        var resumen = ordenes.resumenProveedor(empresa.getIdEmpresa(), desdeFecha, hastaFecha);
        List<PanelProveedorResponse.VentaDiaria> ventasDiarias = ventasDiarias(empresa.getIdEmpresa(), desde, hoy,
                desdeFecha, hastaFecha);
        var compradores = ordenes.compradoresFrecuentes(empresa.getIdEmpresa(), desdeFecha, hastaFecha).stream()
                .map(c -> new PanelProveedorResponse.CompradorFrecuente(c.getIdUsuario(), c.getNombre(), c.getEmpresa(),
                        valor(c.getPedidos()), cero(c.getMontoComprado())))
                .toList();

        List<ProductoVendido> productos = productos(empresa.getIdEmpresa(), desdeFecha, hastaFecha);
        Comparator<ProductoVendido> masVendidosPrimero = Comparator
                .comparing(ProductoVendido::unidadesVendidas).reversed()
                .thenComparing(ProductoVendido::pedidos, Comparator.reverseOrder())
                .thenComparing(ProductoVendido::montoVendido, Comparator.reverseOrder());
        List<ProductoVendido> masVendidos = productos.stream().filter(p -> p.unidadesVendidas().signum() > 0)
                .sorted(masVendidosPrimero).limit(LIMITE_COMPRADORES).toList();
        List<ProductoVendido> menosVendidos = productos.stream().sorted(Comparator
                .comparing(ProductoVendido::unidadesVendidas)
                .thenComparing(ProductoVendido::pedidos)
                .thenComparing(ProductoVendido::montoVendido)).limit(LIMITE_COMPRADORES).toList();

        var publicaciones = ofertas.publicacionesParaResumen(empresa.getIdEmpresa());
        long activos = publicaciones.stream()
                .filter(p -> Boolean.TRUE.equals(p.getActivo())).count();
        long totalPublicados = publicaciones.size();

        return new PanelProveedorResponse(
                new PanelProveedorResponse.Metricas(cero(resumen.getVentasConfirmadas()), valor(resumen.getPedidosConfirmados()),
                        valor(resumen.getPedidosPendientes()), activos, totalPublicados - activos),
                ventasDiarias, compradores, masVendidos, menosVendidos);
    }

    @Transactional(readOnly = true)
    public List<ProductoVendido> estadisticasProductos(String email, int dias) {
        if (dias != 7 && dias != 30) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "El período debe ser de 7 o 30 días.");
        }
        Usuario usuario = usuarios.findFirstByEmailIgnoreCase(email)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED, "La sesión no identifica un usuario."));
        if (usuario.getRol() == null || !"PROVEEDOR".equalsIgnoreCase(usuario.getRol().getNombre())) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Las estadísticas están disponibles para proveedores.");
        }
        Empresa empresa = empresas.findByUsuarioId(usuario.getIdUsuario())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.FORBIDDEN, "Tu cuenta todavía no tiene una empresa asociada."));
        LocalDate hoy = LocalDate.now(ZONA_HORARIA);
        LocalDate desde = hoy.minusDays(dias - 1L);
        return productos(empresa.getIdEmpresa(), desde.atStartOfDay(), hoy.plusDays(1).atStartOfDay());
    }

    private List<PanelProveedorResponse.VentaDiaria> ventasDiarias(Long idEmpresa, LocalDate desde, LocalDate hoy,
            LocalDateTime desdeFecha, LocalDateTime hastaFecha) {
        Map<LocalDate, OrdenProveedorRepository.VentaDiariaProveedorProjection> agregados = new HashMap<>();
        ordenes.ventasDiariasProveedor(idEmpresa, desdeFecha, hastaFecha)
                .forEach(registro -> agregados.put(LocalDate.parse(registro.getFecha()), registro));

        List<PanelProveedorResponse.VentaDiaria> resultado = new ArrayList<>();
        for (LocalDate fecha = desde; !fecha.isAfter(hoy); fecha = fecha.plusDays(1)) {
            var registro = agregados.get(fecha);
            resultado.add(new PanelProveedorResponse.VentaDiaria(fecha,
                    registro == null ? 0 : valor(registro.getPedidos()),
                    registro == null ? BigDecimal.ZERO : cero(registro.getMonto())));
        }
        return resultado;
    }

    private List<ProductoVendido> productos(Long idEmpresa, LocalDateTime desde, LocalDateTime hasta) {
        Map<Long, OrdenProveedorRepository.ProductoVendidoProjection> ventas = new HashMap<>();
        ordenes.productosVendidosProveedor(idEmpresa, desde, hasta)
                .forEach(producto -> ventas.put(producto.getIdProducto(), producto));

        return ofertas.publicacionesParaResumen(idEmpresa).stream().map(publicacion -> {
            var venta = ventas.get(publicacion.getIdProducto());
            return new ProductoVendido(publicacion.getIdOferta(), publicacion.getIdProducto(), publicacion.getNombre(),
                    publicacion.getMarca(), publicacion.getUnidad(), venta == null ? BigDecimal.ZERO : cero(venta.getUnidadesVendidas()),
                    venta == null ? 0 : valor(venta.getPedidos()), venta == null ? BigDecimal.ZERO : cero(venta.getMontoVendido()),
                    Boolean.TRUE.equals(publicacion.getActivo()));
        }).toList();
    }

    private static BigDecimal cero(BigDecimal valor) { return valor == null ? BigDecimal.ZERO : valor; }
    private static long valor(Long valor) { return valor == null ? 0 : valor; }
}
