package co.makuchi.api.dto;

import co.makuchi.api.model.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** Datos para registrar un usuario del sistema (RF01.3). */
public record RegistroUsuarioRequest(
        @NotBlank(message = "Escriba el nombre.") @Size(max = 80, message = "El nombre tiene máximo 80 caracteres.")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ .'-]+$", message = "El nombre solo puede tener letras y espacios.") String nombre,
        @NotBlank(message = "Escriba el usuario.") @Size(min = 4, max = 30, message = "El usuario debe tener entre 4 y 30 caracteres.")
        @Pattern(regexp = "^[a-zA-Z0-9._]+$", message = "El usuario solo puede tener letras, números, punto y guion bajo.") String usuario,
        @NotBlank(message = "Escriba la contraseña.") @Size(min = 8, max = 72, message = "La contraseña debe tener entre 8 y 72 caracteres.") String contrasena,
        @NotNull(message = "Elija el rol: ADMINISTRADOR o VENDEDOR.") Rol rol) {
}
