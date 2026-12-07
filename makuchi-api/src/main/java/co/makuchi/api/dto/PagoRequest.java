package co.makuchi.api.dto;

import co.makuchi.api.model.MedioPago;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Pago de una venta con un medio de pago. */
public record PagoRequest(
        @NotNull(message = "Indique el medio de pago.") MedioPago medioPago,
        @NotNull(message = "Indique el valor del pago.") @DecimalMin(value = "1", message = "El valor del pago debe ser mayor que cero.") BigDecimal valor,
        BigDecimal valorRecibido,
        @Size(max = 40, message = "El comprobante tiene máximo 40 caracteres.") String numeroComprobante) {
}
