package co.makuchi.api.controller;

import co.makuchi.api.dto.ClienteRequest;
import co.makuchi.api.dto.ClienteResponse;
import co.makuchi.api.dto.EstadoCuentaResponse;
import co.makuchi.api.service.ClienteService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Servicio web de clientes. Consultar: todos; crear, editar y desactivar: administrador. */
@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @GetMapping
    public List<ClienteResponse> listar(@RequestParam(required = false) String q) {
        return clienteService.buscar(q);
    }

    @GetMapping("/{id}")
    public ClienteResponse obtener(@PathVariable Integer id) {
        return clienteService.obtener(id);
    }

    @GetMapping("/{id}/estado-cuenta")
    public EstadoCuentaResponse estadoCuenta(@PathVariable Integer id) {
        return clienteService.estadoCuenta(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ClienteResponse crear(@Valid @RequestBody ClienteRequest solicitud) {
        return clienteService.crear(solicitud);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public ClienteResponse actualizar(@PathVariable Integer id, @Valid @RequestBody ClienteRequest solicitud) {
        return clienteService.actualizar(id, solicitud);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public void desactivar(@PathVariable Integer id) {
        clienteService.desactivar(id);
    }
}
