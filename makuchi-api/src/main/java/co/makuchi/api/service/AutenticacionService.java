package co.makuchi.api.service;

import co.makuchi.api.dto.LoginRequest;
import co.makuchi.api.dto.LoginResponse;
import co.makuchi.api.dto.RegistroUsuarioRequest;
import co.makuchi.api.dto.UsuarioResponse;
import co.makuchi.api.exception.CredencialesInvalidasException;
import co.makuchi.api.exception.ReglaNegocioException;
import co.makuchi.api.model.Usuario;
import co.makuchi.api.repository.UsuarioRepository;
import co.makuchi.api.security.TokenService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Registro de usuarios e inicio de sesión (RF01.1, RF01.3).
 */
@Service
public class AutenticacionService {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;

    public AutenticacionService(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder, TokenService tokenService) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.tokenService = tokenService;
    }

    /**
     * Verifica el usuario y la contraseña y entrega un token.
     *
     * @param solicitud usuario y contraseña
     * @return mensaje de autenticación satisfactoria, token y datos del usuario
     * @throws CredencialesInvalidasException si el usuario no existe, está inactivo o la contraseña no coincide
     */
    @Transactional(readOnly = true)
    public LoginResponse iniciarSesion(LoginRequest solicitud) {
        Usuario usuario = usuarioRepository.findByUsuario(solicitud.usuario().trim())
                .filter(Usuario::getActivo)
                .orElseThrow(CredencialesInvalidasException::new);
        if (!passwordEncoder.matches(solicitud.contrasena(), usuario.getContrasenaHash())) {
            throw new CredencialesInvalidasException();
        }
        return new LoginResponse("Autenticación satisfactoria.", tokenService.generar(usuario), usuario.getIdUsuario(),
                usuario.getNombre(), usuario.getRol().name());
    }

    /**
     * Registra un usuario con la contraseña cifrada (RNF07).
     *
     * @param solicitud datos del nuevo usuario
     * @return usuario creado, sin la contraseña
     * @throws ReglaNegocioException si el nombre de usuario ya existe
     */
    @Transactional
    public UsuarioResponse registrar(RegistroUsuarioRequest solicitud) {
        String nombreUsuario = solicitud.usuario().trim().toLowerCase();
        if (usuarioRepository.existsByUsuario(nombreUsuario)) {
            throw new ReglaNegocioException("Ya existe un usuario con el nombre «" + nombreUsuario + "».");
        }
        Usuario usuario = new Usuario();
        usuario.setNombre(solicitud.nombre().trim());
        usuario.setUsuario(nombreUsuario);
        usuario.setContrasenaHash(passwordEncoder.encode(solicitud.contrasena()));
        usuario.setRol(solicitud.rol());
        usuario.setActivo(true);
        return UsuarioResponse.de(usuarioRepository.save(usuario));
    }
}
