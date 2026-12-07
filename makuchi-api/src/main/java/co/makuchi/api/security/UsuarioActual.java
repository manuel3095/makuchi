package co.makuchi.api.security;

import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;

/**
 * Obtiene el usuario autenticado a partir del token, para registrar quién hace cada operación (RNF09).
 */
public final class UsuarioActual {

    private UsuarioActual() {
    }

    /** @return id del usuario del token, o null si no hay sesión */
    public static Integer id() {
        var autenticacion = SecurityContextHolder.getContext().getAuthentication();
        if (autenticacion instanceof JwtAuthenticationToken jwt) {
            Object valor = jwt.getToken().getClaim("idUsuario");
            return valor == null ? null : ((Number) valor).intValue();
        }
        return null;
    }
}
