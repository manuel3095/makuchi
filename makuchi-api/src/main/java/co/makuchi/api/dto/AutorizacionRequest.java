package co.makuchi.api.dto;

import jakarta.validation.constraints.NotNull;

/** Decisión del administrador sobre un fiado pendiente. */
public record AutorizacionRequest(@NotNull(message = "Indique si se aprueba o no.") Boolean aprobar) {
}
