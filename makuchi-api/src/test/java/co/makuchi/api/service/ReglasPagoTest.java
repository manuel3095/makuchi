package co.makuchi.api.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import co.makuchi.api.dto.PagoRequest;
import co.makuchi.api.exception.ReglaNegocioException;
import co.makuchi.api.model.MedioPago;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** Pruebas unitarias de las reglas de pago de una venta (RF05.2 a RF05.4). */
class ReglasPagoTest {

    private static final BigDecimal TOTAL = new BigDecimal("11500");

    @Test
    @DisplayName("Acepta efectivo más Nequi cuando la suma es igual al total")
    void aceptaPagoCombinado() {
        var pagos = List.of(new PagoRequest(MedioPago.EFECTIVO, new BigDecimal("6500"), new BigDecimal("10000"), null),
                new PagoRequest(MedioPago.NEQUI, new BigDecimal("5000"), null, "M123456"));
        assertThatCode(() -> VentaService.validarPagos(TOTAL, pagos)).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("Rechaza los pagos cuya suma no es igual al total")
    void rechazaSumaDiferente() {
        var pagos = List.of(new PagoRequest(MedioPago.EFECTIVO, new BigDecimal("10000"), new BigDecimal("10000"), null));
        assertThatThrownBy(() -> VentaService.validarPagos(TOTAL, pagos))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("debe ser igual al total");
    }

    @Test
    @DisplayName("Rechaza Nequi sin número de comprobante")
    void rechazaNequiSinComprobante() {
        var pagos = List.of(new PagoRequest(MedioPago.NEQUI, TOTAL, null, " "));
        assertThatThrownBy(() -> VentaService.validarPagos(TOTAL, pagos))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("comprobante de Nequi");
    }

    @Test
    @DisplayName("Rechaza efectivo recibido menor que el valor")
    void rechazaEfectivoInsuficiente() {
        var pagos = List.of(new PagoRequest(MedioPago.EFECTIVO, TOTAL, new BigDecimal("10000"), null));
        assertThatThrownBy(() -> VentaService.validarPagos(TOTAL, pagos))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("efectivo recibido");
    }
}
