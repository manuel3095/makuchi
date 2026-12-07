package co.makuchi.api.controller;

import co.makuchi.api.dto.AbonoRequest;
import co.makuchi.api.dto.AbonoResponse;
import co.makuchi.api.service.AbonoService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Servicio web de abonos. */
@RestController
@RequestMapping("/api/abonos")
public class AbonoController {

    private final AbonoService abonoService;

    public AbonoController(AbonoService abonoService) {
        this.abonoService = abonoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public AbonoResponse registrar(@Valid @RequestBody AbonoRequest solicitud) {
        return abonoService.registrar(solicitud);
    }
}
