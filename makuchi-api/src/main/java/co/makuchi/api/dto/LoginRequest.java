package co.makuchi.api.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/** Datos para iniciar sesión. */
public record LoginRequest(
        @NotBlank(message = "Escriba el usuario.") @Size(max = 30, message = "El usuario tiene máximo 30 caracteres.") String usuario,
        @NotBlank(message = "Escriba la contraseña.") String contrasena) {
}
