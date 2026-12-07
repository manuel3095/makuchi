package co.makuchi.api.controller;

import co.makuchi.api.dto.PanelResponse;
import co.makuchi.api.service.PanelService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** Servicio web del panel del administrador. */
@RestController
@RequestMapping("/api/panel")
public class PanelController {

    private final PanelService panelService;

    public PanelController(PanelService panelService) {
        this.panelService = panelService;
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public PanelResponse obtener() {
        return panelService.obtener();
    }
}
