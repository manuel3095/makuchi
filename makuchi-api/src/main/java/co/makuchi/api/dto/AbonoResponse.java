package co.makuchi.api.dto;

import co.makuchi.api.model.Abono;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Abono registrado y saldo resultante del cliente. */
public record AbonoResponse(Integer idAbono, Integer idCliente, LocalDateTime fecha, BigDecimal valor, String medioPago,
        String numeroComprobante, BigDecimal saldoCliente) {

    public static AbonoResponse de(Abono a) {
        return new AbonoResponse(a.getIdAbono(), a.getCliente().getIdCliente(), a.getFecha(), a.getValor(),
                a.getMedioPago().name(), a.getNumeroComprobante(), a.getCliente().getSaldo());
    }
}
