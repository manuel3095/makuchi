package co.makuchi.api.service;

import co.makuchi.api.dto.AbonoRequest;
import co.makuchi.api.dto.AbonoResponse;
import co.makuchi.api.exception.ReglaNegocioException;
import co.makuchi.api.model.Abono;
import co.makuchi.api.model.Cliente;
import co.makuchi.api.model.EstadoRegistro;
import co.makuchi.api.model.MedioPago;
import co.makuchi.api.repository.AbonoRepository;
import co.makuchi.api.security.UsuarioActual;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Abonos de los clientes a su deuda (RF02.7, RF02.8). */
@Service
public class AbonoService {

    private final AbonoRepository abonoRepository;
    private final ClienteService clienteService;

    public AbonoService(AbonoRepository abonoRepository, ClienteService clienteService) {
        this.abonoRepository = abonoRepository;
        this.clienteService = clienteService;
    }

    /**
     * Registra el abono y descuenta el saldo del cliente.
     *
     * @throws ReglaNegocioException si el abono supera el saldo o falta el comprobante de Nequi o Daviplata
     */
    @Transactional
    public AbonoResponse registrar(AbonoRequest solicitud) {
        Cliente cliente = clienteService.buscarEntidad(solicitud.idCliente());
        if (cliente.getSaldo().signum() == 0) {
            throw new ReglaNegocioException("El cliente no tiene saldo pendiente.");
        }
        if (solicitud.valor().compareTo(cliente.getSaldo()) > 0) {
            throw new ReglaNegocioException("El abono no puede ser mayor que el saldo del cliente.");
        }
        boolean electronico = solicitud.medioPago() != MedioPago.EFECTIVO;
        if (electronico && (solicitud.numeroComprobante() == null || solicitud.numeroComprobante().isBlank())) {
            throw new ReglaNegocioException("Escriba el número de comprobante del pago electrónico.");
        }
        Abono abono = new Abono();
        abono.setCliente(cliente);
        abono.setFecha(Reloj.ahora());
        abono.setValor(solicitud.valor());
        abono.setMedioPago(solicitud.medioPago());
        abono.setNumeroComprobante(electronico ? solicitud.numeroComprobante().trim() : null);
        abono.setEstado(EstadoRegistro.VIGENTE);
        abono.setIdUsuario(UsuarioActual.id());
        cliente.setSaldo(cliente.getSaldo().subtract(solicitud.valor()));
        return AbonoResponse.de(abonoRepository.save(abono));
    }
}
