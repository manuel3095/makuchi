package co.makuchi.api.service;

import co.makuchi.api.dto.PanelResponse;
import co.makuchi.api.model.EstadoFiado;
import co.makuchi.api.model.EstadoRegistro;
import co.makuchi.api.model.MedioPago;
import co.makuchi.api.model.PagoVenta;
import co.makuchi.api.repository.ClienteRepository;
import co.makuchi.api.repository.FiadoRepository;
import co.makuchi.api.repository.PagoVentaRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Indicadores del panel del administrador (RF10.1). */
@Service
public class PanelService {

    private final PagoVentaRepository pagoVentaRepository;
    private final ClienteRepository clienteRepository;
    private final FiadoRepository fiadoRepository;
    private final ProductoService productoService;

    public PanelService(PagoVentaRepository pagoVentaRepository, ClienteRepository clienteRepository,
            FiadoRepository fiadoRepository, ProductoService productoService) {
        this.pagoVentaRepository = pagoVentaRepository;
        this.clienteRepository = clienteRepository;
        this.fiadoRepository = fiadoRepository;
        this.productoService = productoService;
    }

    @Transactional(readOnly = true)
    public PanelResponse obtener() {
        List<PagoVenta> pagos = pagoVentaRepository.buscarPorPeriodo(EstadoRegistro.VIGENTE, Reloj.inicioDeHoy(), Reloj.finDeHoy());
        return new PanelResponse(sumar(pagos, MedioPago.EFECTIVO), sumar(pagos, MedioPago.NEQUI), sumar(pagos, MedioPago.DAVIPLATA),
                clienteRepository.sumarCartera(), productoService.enExistenciaMinima(), fiadoRepository.countByEstado(EstadoFiado.PENDIENTE));
    }

    private static BigDecimal sumar(List<PagoVenta> pagos, MedioPago medio) {
        return pagos.stream().filter(p -> p.getMedioPago() == medio).map(PagoVenta::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
