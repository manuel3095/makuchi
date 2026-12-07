package co.makuchi.api.controller;

import co.makuchi.api.dto.AutorizacionRequest;
import co.makuchi.api.dto.FiadoRequest;
import co.makuchi.api.dto.FiadoResponse;
import co.makuchi.api.model.EstadoFiado;
import co.makuchi.api.service.FiadoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Servicio web de fiados y su autorización. */
@RestController
@RequestMapping("/api/fiados")
public class FiadoController {

    private final FiadoService fiadoService;

    public FiadoController(FiadoService fiadoService) {
        this.fiadoService = fiadoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public FiadoResponse registrar(@Valid @RequestBody FiadoRequest solicitud) {
        return fiadoService.registrar(solicitud);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public List<FiadoResponse> listar(@RequestParam(defaultValue = "PENDIENTE") EstadoFiado estado) {
        return fiadoService.listarPorEstado(estado);
    }

    @PatchMapping("/{id}/autorizacion")
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public FiadoResponse resolver(@PathVariable Integer id, @Valid @RequestBody AutorizacionRequest solicitud) {
        return fiadoService.resolver(id, solicitud.aprobar());
    }
}
