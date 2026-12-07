package co.makuchi.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Venta registrada con su detalle, sus pagos y el vuelto calculado. */
public record VentaResponse(Integer idVenta, LocalDateTime fecha, BigDecimal total, String estado, BigDecimal vuelto,
        List<Detalle> detalle, List<Pago> pagos) {

    /** Producto vendido. */
    public record Detalle(Integer idProducto, String nombre, String unidadVenta, BigDecimal cantidad, BigDecimal precioUnitario,
            BigDecimal subtotal) {
    }

    /** Pago recibido. */
    public record Pago(String medioPago, BigDecimal valor, BigDecimal valorRecibido, String numeroComprobante) {
    }
}
