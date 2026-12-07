package co.makuchi.api.dto;

import co.makuchi.api.model.MedioPago;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Abono de un cliente a su deuda (RF02.7). */
public record AbonoRequest(
        @NotNull(message = "Seleccione el cliente.") Integer idCliente,
        @NotNull(message = "Escriba el valor del abono.") @DecimalMin(value = "1", message = "El abono debe ser mayor que cero.") BigDecimal valor,
        @NotNull(message = "Elija el medio de pago.") MedioPago medioPago,
        @Size(max = 40, message = "El comprobante tiene máximo 40 caracteres.") String numeroComprobante) {
}
