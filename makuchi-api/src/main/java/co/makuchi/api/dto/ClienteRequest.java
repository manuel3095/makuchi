package co.makuchi.api.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

/** Datos para registrar o actualizar un cliente (RF02.1, RF02.3). */
public record ClienteRequest(
        @NotBlank(message = "Escriba el nombre.") @Size(max = 100, message = "El nombre tiene máximo 100 caracteres.")
        @Pattern(regexp = "^[A-Za-zÁÉÍÓÚÜÑáéíóúüñ .'-]+$", message = "El nombre solo puede tener letras y espacios.") String nombre,
        @Size(max = 50, message = "El apodo tiene máximo 50 caracteres.") String apodo,
        @Pattern(regexp = "^3\\d{9}$", message = "Escriba un celular de 10 dígitos que empiece por 3.") String telefono,
        @Size(max = 150, message = "La dirección tiene máximo 150 caracteres.") String direccion,
        @NotNull(message = "Escriba el cupo.") @DecimalMin(value = "0", message = "El cupo no puede ser negativo.")
        @DecimalMax(value = "10000000", message = "El cupo máximo es $ 10.000.000.") BigDecimal cupo) {
}
