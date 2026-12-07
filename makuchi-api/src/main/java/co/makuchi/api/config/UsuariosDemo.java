package co.makuchi.api.config;

import co.makuchi.api.repository.UsuarioRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Solo para desarrollo y pruebas (makuchi.demo.activar=true): asigna contraseñas cifradas a los usuarios
 * de demostración «admin» y «vendedor1» creados por el script 03_datos_prueba.sql.
 */
@Component
@ConditionalOnProperty(name = "makuchi.demo.activar", havingValue = "true")
public class UsuariosDemo implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(UsuariosDemo.class);

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;
    private final String claveAdmin;
    private final String claveVendedor;

    public UsuariosDemo(UsuarioRepository usuarioRepository, PasswordEncoder passwordEncoder,
            @Value("${makuchi.demo.clave-admin}") String claveAdmin, @Value("${makuchi.demo.clave-vendedor}") String claveVendedor) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
        this.claveAdmin = claveAdmin;
        this.claveVendedor = claveVendedor;
    }

    @Override
    @Transactional
    public void run(String... argumentos) {
        asignar("admin", claveAdmin);
        asignar("vendedor1", claveVendedor);
    }

    private void asignar(String usuario, String clave) {
        if (clave == null || clave.isBlank()) {
            return;
        }
        usuarioRepository.findByUsuario(usuario).ifPresent(u -> {
            u.setContrasenaHash(passwordEncoder.encode(clave));
            LOG.info("Contraseña de demostración asignada a {}", usuario);
        });
    }
}
