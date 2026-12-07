package co.makuchi.api.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/** Estado de cuenta: cliente, movimientos con saldo acumulado y fiados pendientes (RF02.9, RF02.11). */
public record EstadoCuentaResponse(ClienteResponse cliente, List<Movimiento> movimientos, List<FiadoResponse> pendientes) {

    /** Fiado o abono vigente; el valor del abono es negativo. */
    public record Movimiento(LocalDateTime fecha, String tipo, BigDecimal valor, BigDecimal saldo) {
    }
}
