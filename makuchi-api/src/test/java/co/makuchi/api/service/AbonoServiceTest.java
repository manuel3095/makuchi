package co.makuchi.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.makuchi.api.dto.AbonoRequest;
import co.makuchi.api.exception.ReglaNegocioException;
import co.makuchi.api.model.Abono;
import co.makuchi.api.model.Cliente;
import co.makuchi.api.model.MedioPago;
import co.makuchi.api.repository.AbonoRepository;
import java.math.BigDecimal;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pruebas unitarias de las reglas de los abonos (RF02.7, RF02.8). Agregadas en la Guía 11 para subir la cobertura. */
@ExtendWith(MockitoExtension.class)
class AbonoServiceTest {

    @Mock
    private AbonoRepository abonoRepository;
    @Mock
    private ClienteService clienteService;
    @InjectMocks
    private AbonoService abonoService;

    private Cliente cliente;

    @BeforeEach
    void prepararCliente() {
        cliente = new Cliente();
        cliente.setIdCliente(1);
        cliente.setNombre("Rosa Pérez");
        cliente.setCupo(new BigDecimal("150000"));
        cliente.setSaldo(new BigDecimal("8500"));
        cliente.setActivo(true);
    }

    @Test
    @DisplayName("Un abono en efectivo descuenta el saldo y no guarda comprobante")
    void abonoEnEfectivo() {
        when(clienteService.buscarEntidad(1)).thenReturn(cliente);
        when(abonoRepository.save(any(Abono.class))).thenAnswer(i -> i.getArgument(0));

        var respuesta = abonoService.registrar(new AbonoRequest(1, new BigDecimal("5000"), MedioPago.EFECTIVO, "X"));

        assertThat(respuesta.saldoCliente()).isEqualByComparingTo("3500");
        assertThat(respuesta.numeroComprobante()).isNull();
        assertThat(respuesta.medioPago()).isEqualTo("EFECTIVO");
    }

    @Test
    @DisplayName("Un abono por Nequi guarda el comprobante sin espacios")
    void abonoPorNequi() {
        when(clienteService.buscarEntidad(1)).thenReturn(cliente);
        when(abonoRepository.save(any(Abono.class))).thenAnswer(i -> i.getArgument(0));

        var respuesta = abonoService.registrar(new AbonoRequest(1, new BigDecimal("8500"), MedioPago.NEQUI, "  M450001 "));

        assertThat(respuesta.numeroComprobante()).isEqualTo("M450001");
        assertThat(cliente.getSaldo()).isEqualByComparingTo("0");
    }

    @Test
    @DisplayName("No se puede abonar más que el saldo")
    void abonoMayorQueSaldo() {
        when(clienteService.buscarEntidad(1)).thenReturn(cliente);

        assertThatThrownBy(() -> abonoService.registrar(new AbonoRequest(1, new BigDecimal("9000"), MedioPago.EFECTIVO, null)))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("mayor que el saldo");
        verify(abonoRepository, never()).save(any());
    }

    @Test
    @DisplayName("No se puede abonar a un cliente sin saldo")
    void clienteSinSaldo() {
        cliente.setSaldo(BigDecimal.ZERO);
        when(clienteService.buscarEntidad(1)).thenReturn(cliente);

        assertThatThrownBy(() -> abonoService.registrar(new AbonoRequest(1, new BigDecimal("1000"), MedioPago.EFECTIVO, null)))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("no tiene saldo");
    }

    @Test
    @DisplayName("Daviplata sin comprobante se rechaza")
    void daviplataSinComprobante() {
        when(clienteService.buscarEntidad(1)).thenReturn(cliente);

        assertThatThrownBy(() -> abonoService.registrar(new AbonoRequest(1, new BigDecimal("1000"), MedioPago.DAVIPLATA, " ")))
                .isInstanceOf(ReglaNegocioException.class).hasMessageContaining("comprobante");
    }
}
