package co.makuchi.api.dto;

import java.util.Map;

/** Cuerpo uniforme de los errores de la API. */
public record ErrorResponse(int estado, String mensaje, Map<String, String> errores) {
}
