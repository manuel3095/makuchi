package co.makuchi.api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import co.makuchi.api.dto.FiadoRequest;
import co.makuchi.api.exception.ReglaNegocioException;
import co.makuchi.api.model.Cliente;
import co.makuchi.api.model.EstadoFiado;
import co.makuchi.api.model.Fiado;
import co.makuchi.api.repository.FiadoRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/** Pruebas unitarias del control de cupo de los fiados (RF02.5, RF02.6, RF02.10). */
@ExtendWith(MockitoExtension.class)
class FiadoServiceTest {

    @Mock
    private FiadoRepository fiadoRepository;
    @Mock
    private ClienteService clienteService;
    @Mock
    private VentaService ventaService;
    @InjectMocks
    private FiadoService fiadoService;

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
    @DisplayName("Un fiado dentro del cupo queda vigente y aumenta el saldo")
    void fiadoDentroDelCupo() {
        when(clienteService.buscarEntidad(1)).thenReturn(cliente);
        when(fiadoRepository.save(any(Fiado.class))).thenAnswer(i -> i.getArgument(0));

        var respuesta = fiadoService.registrar(new FiadoRequest(1, new BigDecimal("20000"), null));

        assertThat(respuesta.estado()).isEqualTo("VIGENTE");
        assertThat(cliente.getSaldo()).isEqualByComparingTo("28500");
    }

    @Test
    @DisplayName("Un fiado que supera el cupo queda pendiente y no cambia el saldo")
    void fiadoSobreCupo() {
        when(clienteService.buscarEntidad(1)).thenReturn(cliente);
        when(fiadoRepository.save(any(Fiado.class))).thenAnswer(i -> i.getArgument(0));

        var respuesta = fiadoService.registrar(new FiadoRequest(1, new BigDecimal("145000"), null));

        assertThat(respuesta.estado()).isEqualTo("PENDIENTE");
        assertThat(cliente.getSaldo()).isEqualByComparingTo("8500");
    }

    @Test
    @DisplayName("Aprobar un fiado pendiente lo vuelve vigente y suma al saldo")
    void aprobarPendiente() {
        Fiado fiado = pendiente(new BigDecimal("145000"));
        when(fiadoRepository.findById(7)).thenReturn(Optional.of(fiado));

        var respuesta = fiadoService.resolver(7, true);

        assertThat(respuesta.estado()).isEqualTo("VIGENTE");
        assertThat(fiado.getAutorizadoSobreCupo()).isTrue();
        assertThat(cliente.getSaldo()).isEqualByComparingTo("153500");
    }

    @Test
    @DisplayName("Rechazar un fiado pendiente no cambia el saldo")
    void rechazarPendiente() {
        Fiado fiado = pendiente(new BigDecimal("145000"));
        when(fiadoRepository.findById(7)).thenReturn(Optional.of(fiado));

        var respuesta = fiadoService.resolver(7, false);

        assertThat(respuesta.estado()).isEqualTo("RECHAZADO");
        assertThat(cliente.getSaldo()).isEqualByComparingTo("8500");
        verify(ventaService, never()).anularYDevolver(any(), any());
    }

    @Test
    @DisplayName("No se puede resolver dos veces el mismo fiado")
    void noResuelveDosVeces() {
        Fiado fiado = pendiente(new BigDecimal("1000"));
        fiado.setEstado(EstadoFiado.VIGENTE);
        when(fiadoRepository.findById(7)).thenReturn(Optional.of(fiado));

        assertThatThrownBy(() -> fiadoService.resolver(7, true)).isInstanceOf(ReglaNegocioException.class);
    }

    private Fiado pendiente(BigDecimal valor) {
        Fiado fiado = new Fiado();
        fiado.setIdFiado(7);
        fiado.setCliente(cliente);
        fiado.setValor(valor);
        fiado.setEstado(EstadoFiado.PENDIENTE);
        fiado.setAutorizadoSobreCupo(false);
        return fiado;
    }
}
