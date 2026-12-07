package co.makuchi.api.service;

import co.makuchi.api.dto.ItemVentaRequest;
import co.makuchi.api.dto.PagoRequest;
import co.makuchi.api.dto.VentaRequest;
import co.makuchi.api.dto.VentaResponse;
import co.makuchi.api.exception.RecursoNoEncontradoException;
import co.makuchi.api.exception.ReglaNegocioException;
import co.makuchi.api.model.DetalleVenta;
import co.makuchi.api.model.EstadoRegistro;
import co.makuchi.api.model.MedioPago;
import co.makuchi.api.model.PagoVenta;
import co.makuchi.api.model.Producto;
import co.makuchi.api.model.UnidadVenta;
import co.makuchi.api.model.Venta;
import co.makuchi.api.repository.VentaRepository;
import co.makuchi.api.security.UsuarioActual;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registro de ventas de contado con pagos combinados (RF05.1 a RF05.4) y descuento de existencias (RF04.3).
 */
@Service
public class VentaService {

    private final VentaRepository ventaRepository;
    private final ProductoService productoService;

    public VentaService(VentaRepository ventaRepository, ProductoService productoService) {
        this.ventaRepository = ventaRepository;
        this.productoService = productoService;
    }

    /**
     * Registra una venta de contado: valida existencias y pagos, descuenta el inventario y calcula el vuelto.
     *
     * @throws ReglaNegocioException si no alcanza la existencia o los pagos no cuadran con el total
     */
    @Transactional
    public VentaResponse registrar(VentaRequest solicitud) {
        Venta venta = crearVentaConDetalle(solicitud.items());
        validarPagos(venta.getTotal(), solicitud.pagos());
        for (PagoRequest p : solicitud.pagos()) {
            PagoVenta pago = new PagoVenta();
            pago.setVenta(venta);
            pago.setMedioPago(p.medioPago());
            pago.setValor(p.valor());
            pago.setValorRecibido(p.medioPago() == MedioPago.EFECTIVO ? p.valorRecibido() : null);
            pago.setNumeroComprobante(p.medioPago() == MedioPago.EFECTIVO ? null : p.numeroComprobante().trim());
            venta.getPagos().add(pago);
        }
        return aRespuesta(ventaRepository.save(venta));
    }

    /**
     * Crea la venta con sus productos y descuenta la existencia. La usa también el fiado de una venta.
     *
     * @param items productos y cantidades
     * @return venta sin guardar, con el total calculado
     */
    Venta crearVentaConDetalle(List<ItemVentaRequest> items) {
        Venta venta = new Venta();
        venta.setFecha(Reloj.ahora());
        venta.setEstado(EstadoRegistro.VIGENTE);
        venta.setIdUsuario(UsuarioActual.id());
        BigDecimal total = BigDecimal.ZERO;
        Set<Integer> vistos = new HashSet<>();
        for (ItemVentaRequest item : items) {
            if (!vistos.add(item.idProducto())) {
                throw new ReglaNegocioException("El producto " + item.idProducto() + " está repetido; sume las cantidades en un solo renglón.");
            }
            Producto producto = productoService.buscarEntidad(item.idProducto());
            if (producto.getUnidadVenta() == UnidadVenta.UNIDAD && item.cantidad().stripTrailingZeros().scale() > 0) {
                throw new ReglaNegocioException("«" + producto.getNombre() + "» se vende por unidades enteras.");
            }
            if (producto.getExistencia().compareTo(item.cantidad()) < 0) {
                throw new ReglaNegocioException("No hay existencia suficiente de «" + producto.getNombre() + "». Disponible: "
                        + producto.getExistencia().stripTrailingZeros().toPlainString() + ".");
            }
            producto.setExistencia(producto.getExistencia().subtract(item.cantidad()));
            DetalleVenta detalle = new DetalleVenta();
            detalle.setVenta(venta);
            detalle.setProducto(producto);
            detalle.setCantidad(item.cantidad());
            detalle.setPrecioUnitario(producto.getPrecioVenta());
            venta.getDetalles().add(detalle);
            total = total.add(subtotal(detalle));
        }
        venta.setTotal(total);
        return venta;
    }

    /** Anula una venta y devuelve las cantidades al inventario (se usa al rechazar un fiado). */
    void anularYDevolver(Integer idVenta, String motivo) {
        ventaRepository.findById(idVenta).ifPresent(v -> {
            v.setEstado(EstadoRegistro.ANULADO);
            v.setMotivoAnulacion(motivo);
            v.getDetalles().forEach(d -> d.getProducto().setExistencia(d.getProducto().getExistencia().add(d.getCantidad())));
        });
    }

    Venta guardar(Venta venta) {
        return ventaRepository.save(venta);
    }

    /**
     * Reglas de los pagos: la suma debe ser igual al total, el efectivo recibido no puede ser menor que el valor
     * y Nequi o Daviplata requieren número de comprobante.
     */
    static void validarPagos(BigDecimal total, List<PagoRequest> pagos) {
        BigDecimal suma = BigDecimal.ZERO;
        for (PagoRequest p : pagos) {
            if (p.medioPago() == MedioPago.EFECTIVO) {
                if (p.valorRecibido() != null && p.valorRecibido().compareTo(p.valor()) < 0) {
                    throw new ReglaNegocioException("El efectivo recibido no puede ser menor que el valor en efectivo.");
                }
            } else if (p.numeroComprobante() == null || p.numeroComprobante().isBlank()) {
                throw new ReglaNegocioException("Escriba el número de comprobante de " + nombreMedio(p.medioPago()) + ".");
            }
            suma = suma.add(p.valor());
        }
        if (suma.compareTo(total) != 0) {
            throw new ReglaNegocioException("La suma de los pagos ($ " + suma.setScale(0, RoundingMode.HALF_UP).toPlainString()
                    + ") debe ser igual al total de la venta ($ " + total.setScale(0, RoundingMode.HALF_UP).toPlainString() + ").");
        }
    }

    @Transactional(readOnly = true)
    public VentaResponse obtener(Integer idVenta) {
        return aRespuesta(ventaRepository.findById(idVenta)
                .orElseThrow(() -> new RecursoNoEncontradoException("La venta " + idVenta + " no existe.")));
    }

    /** Ventas registradas hoy, de la más reciente a la más antigua (RF05.6). */
    @Transactional(readOnly = true)
    public List<VentaResponse> delDia() {
        return ventaRepository.findByFechaBetweenOrderByFechaDesc(Reloj.inicioDeHoy(), Reloj.finDeHoy()).stream()
                .map(this::aRespuesta).toList();
    }

    VentaResponse aRespuesta(Venta v) {
        var detalle = v.getDetalles().stream().map(d -> new VentaResponse.Detalle(d.getProducto().getIdProducto(),
                d.getProducto().getNombre(), d.getProducto().getUnidadVenta().name(), d.getCantidad(), d.getPrecioUnitario(),
                subtotal(d))).toList();
        var pagos = v.getPagos().stream().map(p -> new VentaResponse.Pago(p.getMedioPago().name(), p.getValor(),
                p.getValorRecibido(), p.getNumeroComprobante())).toList();
        BigDecimal vuelto = v.getPagos().stream()
                .filter(p -> p.getMedioPago() == MedioPago.EFECTIVO && p.getValorRecibido() != null)
                .map(p -> p.getValorRecibido().subtract(p.getValor()))
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return new VentaResponse(v.getIdVenta(), v.getFecha(), v.getTotal(), v.getEstado().name(), vuelto, detalle, pagos);
    }

    private static BigDecimal subtotal(DetalleVenta d) {
        return d.getPrecioUnitario().multiply(d.getCantidad()).setScale(0, RoundingMode.HALF_UP);
    }

    private static String nombreMedio(MedioPago medio) {
        return medio == MedioPago.NEQUI ? "Nequi" : "Daviplata";
    }
}
