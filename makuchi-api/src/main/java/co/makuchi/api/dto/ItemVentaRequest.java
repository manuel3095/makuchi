package co.makuchi.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/** Producto y cantidad de una venta. */
public record ItemVentaRequest(
        @NotNull(message = "Indique el producto.") Integer idProducto,
        @NotNull(message = "Indique la cantidad.") @DecimalMin(value = "0.001", message = "La cantidad debe ser mayor que cero.")
        @Digits(integer = 9, fraction = 3, message = "La cantidad admite hasta 3 decimales.") BigDecimal cantidad) {
}
