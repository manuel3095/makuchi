package co.makuchi.api.service;

import co.makuchi.api.dto.ClienteRequest;
import co.makuchi.api.dto.ClienteResponse;
import co.makuchi.api.dto.EstadoCuentaResponse;
import co.makuchi.api.dto.FiadoResponse;
import co.makuchi.api.exception.RecursoNoEncontradoException;
import co.makuchi.api.exception.ReglaNegocioException;
import co.makuchi.api.model.Cliente;
import co.makuchi.api.model.EstadoFiado;
import co.makuchi.api.model.EstadoRegistro;
import co.makuchi.api.repository.AbonoRepository;
import co.makuchi.api.repository.ClienteRepository;
import co.makuchi.api.repository.FiadoRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Gestión de clientes y estado de cuenta (RF02.1 a RF02.4, RF02.9, RF02.11).
 */
@Service
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final FiadoRepository fiadoRepository;
    private final AbonoRepository abonoRepository;

    public ClienteService(ClienteRepository clienteRepository, FiadoRepository fiadoRepository, AbonoRepository abonoRepository) {
        this.clienteRepository = clienteRepository;
        this.fiadoRepository = fiadoRepository;
        this.abonoRepository = abonoRepository;
    }

    /** Lista los clientes activos; si q tiene texto, filtra por nombre o apodo. */
    @Transactional(readOnly = true)
    public List<ClienteResponse> buscar(String q) {
        String filtro = (q == null || q.isBlank()) ? null : q.trim();
        return clienteRepository.buscarActivos(filtro).stream().map(ClienteResponse::de).toList();
    }

    @Transactional(readOnly = true)
    public ClienteResponse obtener(Integer idCliente) {
        return ClienteResponse.de(buscarEntidad(idCliente));
    }

    /**
     * Registra un cliente nuevo con saldo cero.
     *
     * @throws ReglaNegocioException si el celular ya está registrado
     */
    @Transactional
    public ClienteResponse crear(ClienteRequest solicitud) {
        String telefono = vacioANulo(solicitud.telefono());
        if (telefono != null && clienteRepository.existsByTelefono(telefono)) {
            throw new ReglaNegocioException("Ya existe un cliente con el celular " + telefono + ".");
        }
        Cliente cliente = new Cliente();
        copiarDatos(solicitud, cliente);
        cliente.setSaldo(BigDecimal.ZERO);
        cliente.setActivo(true);
        return ClienteResponse.de(clienteRepository.save(cliente));
    }

    /**
     * Actualiza los datos y el cupo del cliente.
     *
     * @throws ReglaNegocioException si el celular pertenece a otro cliente o el cupo queda menor que el saldo
     */
    @Transactional
    public ClienteResponse actualizar(Integer idCliente, ClienteRequest solicitud) {
        Cliente cliente = buscarEntidad(idCliente);
        String telefono = vacioANulo(solicitud.telefono());
        if (telefono != null && clienteRepository.existsByTelefonoAndIdClienteNot(telefono, idCliente)) {
            throw new ReglaNegocioException("Ya existe otro cliente con el celular " + telefono + ".");
        }
        if (solicitud.cupo().compareTo(cliente.getSaldo()) < 0) {
            throw new ReglaNegocioException("El cupo no puede ser menor que el saldo actual del cliente.");
        }
        copiarDatos(solicitud, cliente);
        return ClienteResponse.de(cliente);
    }

    /**
     * Desactiva un cliente (no se borra para conservar el historial, RNF09).
     *
     * @throws ReglaNegocioException si el cliente todavía debe dinero
     */
    @Transactional
    public void desactivar(Integer idCliente) {
        Cliente cliente = buscarEntidad(idCliente);
        if (cliente.getSaldo().signum() > 0) {
            throw new ReglaNegocioException("No se puede desactivar un cliente con saldo pendiente.");
        }
        cliente.setActivo(false);
    }

    /** Estado de cuenta con fiados y abonos vigentes en orden de fecha y el saldo acumulado. */
    @Transactional(readOnly = true)
    public EstadoCuentaResponse estadoCuenta(Integer idCliente) {
        Cliente cliente = buscarEntidad(idCliente);
        List<EstadoCuentaResponse.Movimiento> movimientos = new ArrayList<>();
        fiadoRepository.findByClienteIdClienteAndEstadoOrderByFechaAsc(idCliente, EstadoFiado.VIGENTE)
                .forEach(f -> movimientos.add(new EstadoCuentaResponse.Movimiento(f.getFecha(), "Fiado", f.getValor(), null)));
        abonoRepository.findByClienteIdClienteAndEstadoOrderByFechaAsc(idCliente, EstadoRegistro.VIGENTE)
                .forEach(a -> movimientos.add(new EstadoCuentaResponse.Movimiento(a.getFecha(),
                        "Abono (" + a.getMedioPago().name().toLowerCase() + ")", a.getValor().negate(), null)));
        movimientos.sort(Comparator.comparing(EstadoCuentaResponse.Movimiento::fecha));

        // Saldo acumulado movimiento por movimiento
        List<EstadoCuentaResponse.Movimiento> conSaldo = new ArrayList<>();
        BigDecimal saldo = BigDecimal.ZERO;
        for (var m : movimientos) {
            saldo = saldo.add(m.valor());
            conSaldo.add(new EstadoCuentaResponse.Movimiento(m.fecha(), m.tipo(), m.valor(), saldo));
        }
        List<FiadoResponse> pendientes = fiadoRepository.findByClienteIdClienteAndEstadoOrderByFechaAsc(idCliente, EstadoFiado.PENDIENTE)
                .stream().map(FiadoResponse::de).toList();
        return new EstadoCuentaResponse(ClienteResponse.de(cliente), conSaldo, pendientes);
    }

    /** Busca un cliente activo o lanza 404. */
    Cliente buscarEntidad(Integer idCliente) {
        return clienteRepository.findById(idCliente).filter(Cliente::getActivo)
                .orElseThrow(() -> new RecursoNoEncontradoException("El cliente " + idCliente + " no existe o está inactivo."));
    }

    private void copiarDatos(ClienteRequest solicitud, Cliente cliente) {
        cliente.setNombre(solicitud.nombre().trim());
        cliente.setApodo(vacioANulo(solicitud.apodo()));
        cliente.setTelefono(vacioANulo(solicitud.telefono()));
        cliente.setDireccion(vacioANulo(solicitud.direccion()));
        cliente.setCupo(solicitud.cupo());
    }

    private static String vacioANulo(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
