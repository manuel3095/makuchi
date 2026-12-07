package co.makuchi.api.dto;

import co.makuchi.api.model.Usuario;

/** Usuario sin la contraseña. */
public record UsuarioResponse(Integer idUsuario, String nombre, String usuario, String rol, Boolean activo) {

    public static UsuarioResponse de(Usuario u) {
        return new UsuarioResponse(u.getIdUsuario(), u.getNombre(), u.getUsuario(), u.getRol().name(), u.getActivo());
    }
}
