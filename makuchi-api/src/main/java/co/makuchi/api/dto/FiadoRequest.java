package co.makuchi.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;

/**
 * Fiado directo (solo valor) o venta pasada a fiado (con productos). Si llegan productos, el valor
 * se calcula con los precios vigentes.
 */
public record FiadoRequest(
        @NotNull(message = "Seleccione el cliente.") Integer idCliente,
        @DecimalMin(value = "1", message = "El valor del fiado debe ser mayor que cero.") BigDecimal valor,
        List<@Valid ItemVentaRequest> items) {
}
