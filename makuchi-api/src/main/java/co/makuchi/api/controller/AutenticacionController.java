package co.makuchi.api.controller;

import co.makuchi.api.dto.LoginRequest;
import co.makuchi.api.dto.LoginResponse;
import co.makuchi.api.dto.RegistroUsuarioRequest;
import co.makuchi.api.dto.UsuarioResponse;
import co.makuchi.api.service.AutenticacionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/** Servicio web de autenticación: inicio de sesión y registro de usuarios. */
@RestController
@RequestMapping("/api/auth")
public class AutenticacionController {

    private final AutenticacionService autenticacionService;

    public AutenticacionController(AutenticacionService autenticacionService) {
        this.autenticacionService = autenticacionService;
    }

    /** Inicia sesión; responde «Autenticación satisfactoria.» o 401 con «error en la autenticación». */
    @PostMapping("/login")
    public LoginResponse iniciarSesion(@Valid @RequestBody LoginRequest solicitud) {
        return autenticacionService.iniciarSesion(solicitud);
    }

    /** Registra un usuario (solo el administrador). */
    @PostMapping("/registro")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMINISTRADOR')")
    public UsuarioResponse registrar(@Valid @RequestBody RegistroUsuarioRequest solicitud) {
        return autenticacionService.registrar(solicitud);
    }
}
