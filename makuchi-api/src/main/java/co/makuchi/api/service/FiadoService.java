package co.makuchi.api.service;

import co.makuchi.api.dto.FiadoRequest;
import co.makuchi.api.dto.FiadoResponse;
import co.makuchi.api.exception.RecursoNoEncontradoException;
import co.makuchi.api.exception.ReglaNegocioException;
import co.makuchi.api.model.Cliente;
import co.makuchi.api.model.EstadoFiado;
import co.makuchi.api.model.Fiado;
import co.makuchi.api.model.Venta;
import co.makuchi.api.repository.FiadoRepository;
import co.makuchi.api.security.UsuarioActual;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Fiados con control de cupo (RF02.5, RF02.6) y autorización del administrador cuando superan el cupo (RF02.10).
 */
@Service
public class FiadoService {

    private final FiadoRepository fiadoRepository;
    private final ClienteService clienteService;
    private final VentaService ventaService;

    public FiadoService(FiadoRepository fiadoRepository, ClienteService clienteService, VentaService ventaService) {
        this.fiadoRepository = fiadoRepository;
        this.clienteService = clienteService;
        this.ventaService = ventaService;
    }

    /**
     * Registra un fiado. Si trae productos se crea la venta y el valor es su total. Si el saldo más el valor supera
     * el cupo, el fiado queda PENDIENTE y no suma al saldo hasta que el administrador lo apruebe.
     *
     * @throws ReglaNegocioException si no trae valor ni productos
     */
    @Transactional
    public FiadoResponse registrar(FiadoRequest solicitud) {
        Cliente cliente = clienteService.buscarEntidad(solicitud.idCliente());
        boolean conProductos = solicitud.items() != null && !solicitud.items().isEmpty();
        BigDecimal valor;
        Integer idVenta = null;
        if (conProductos) {
            Venta venta = ventaService.guardar(ventaService.crearVentaConDetalle(solicitud.items()));
            valor = venta.getTotal();
            idVenta = venta.getIdVenta();
        } else if (solicitud.valor() != null) {
            valor = solicitud.valor();
        } else {
            throw new ReglaNegocioException("Escriba el valor del fiado o agregue productos.");
        }
        Fiado fiado = new Fiado();
        fiado.setCliente(cliente);
        fiado.setIdVenta(idVenta);
        fiado.setFecha(Reloj.ahora());
        fiado.setValor(valor);
        fiado.setAutorizadoSobreCupo(false);
        fiado.setIdUsuario(UsuarioActual.id());
        if (cliente.getSaldo().add(valor).compareTo(cliente.getCupo()) > 0) {
            fiado.setEstado(EstadoFiado.PENDIENTE);
        } else {
            fiado.setEstado(EstadoFiado.VIGENTE);
            cliente.setSaldo(cliente.getSaldo().add(valor));
        }
        return FiadoResponse.de(fiadoRepository.save(fiado));
    }

    /** Lista los fiados en un estado (por ejemplo, los pendientes de autorización). */
    @Transactional(readOnly = true)
    public List<FiadoResponse> listarPorEstado(EstadoFiado estado) {
        return fiadoRepository.findByEstadoOrderByFechaAsc(estado).stream().map(FiadoResponse::de).toList();
    }

    /**
     * El administrador aprueba o rechaza un fiado pendiente. Al aprobar, el valor se suma al saldo; al rechazar,
     * se anula la venta asociada y se devuelven las existencias.
     *
     * @throws ReglaNegocioException si el fiado ya no está pendiente
     */
    @Transactional
    public FiadoResponse resolver(Integer idFiado, boolean aprobar) {
        Fiado fiado = fiadoRepository.findById(idFiado)
                .orElseThrow(() -> new RecursoNoEncontradoException("El fiado " + idFiado + " no existe."));
        if (fiado.getEstado() != EstadoFiado.PENDIENTE) {
            throw new ReglaNegocioException("El fiado " + idFiado + " ya fue resuelto.");
        }
        fiado.setIdAutorizador(UsuarioActual.id());
        if (aprobar) {
            fiado.setEstado(EstadoFiado.VIGENTE);
            fiado.setAutorizadoSobreCupo(true);
            Cliente cliente = fiado.getCliente();
            cliente.setSaldo(cliente.getSaldo().add(fiado.getValor()));
        } else {
            fiado.setEstado(EstadoFiado.RECHAZADO);
            fiado.setMotivoAnulacion("Rechazado por el administrador: supera el cupo.");
            if (fiado.getIdVenta() != null) {
                ventaService.anularYDevolver(fiado.getIdVenta(), "Fiado rechazado por superar el cupo.");
            }
        }
        return FiadoResponse.de(fiado);
    }
}
