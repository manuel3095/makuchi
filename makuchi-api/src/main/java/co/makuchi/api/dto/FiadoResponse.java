package co.makuchi.api.dto;

import co.makuchi.api.model.Fiado;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Fiado con los datos básicos del cliente. */
public record FiadoResponse(Integer idFiado, Integer idCliente, Integer idVenta, LocalDateTime fecha, BigDecimal valor,
        String estado, ClienteResumen cliente) {

    /** Datos del cliente necesarios para autorizar. */
    public record ClienteResumen(Integer idCliente, String nombre, BigDecimal cupo, BigDecimal saldo) {
    }

    public static FiadoResponse de(Fiado f) {
        var c = f.getCliente();
        return new FiadoResponse(f.getIdFiado(), c.getIdCliente(), f.getIdVenta(), f.getFecha(), f.getValor(),
                f.getEstado().name(), new ClienteResumen(c.getIdCliente(), c.getNombre(), c.getCupo(), c.getSaldo()));
    }
}
