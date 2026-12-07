package co.makuchi.api.dto;

/** Respuesta de un inicio de sesión correcto: token y datos del usuario. */
public record LoginResponse(String mensaje, String token, Integer idUsuario, String nombre, String rol) {
}
