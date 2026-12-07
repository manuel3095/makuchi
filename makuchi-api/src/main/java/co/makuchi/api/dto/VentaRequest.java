package co.makuchi.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

/** Venta de contado: productos y pagos combinados (RF05.1 a RF05.4). */
public record VentaRequest(
        @NotEmpty(message = "Agregue al menos un producto.") List<@Valid ItemVentaRequest> items,
        @NotEmpty(message = "Agregue al menos un pago.") List<@Valid PagoRequest> pagos) {
}
