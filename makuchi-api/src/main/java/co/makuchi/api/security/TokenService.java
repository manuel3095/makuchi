package co.makuchi.api.security;

import co.makuchi.api.model.Usuario;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

/**
 * Genera el token JWT que el front-end envía en cada petición. Incluye el rol para el control de acceso.
 */
@Service
public class TokenService {

    private final JwtEncoder jwtEncoder;
    private final long minutosVigencia;

    public TokenService(JwtEncoder jwtEncoder, @Value("${makuchi.jwt.minutos}") long minutosVigencia) {
        this.jwtEncoder = jwtEncoder;
        this.minutosVigencia = minutosVigencia;
    }

    /**
     * Crea un token firmado para el usuario.
     *
     * @param usuario usuario autenticado
     * @return token JWT con el id, el nombre y el rol
     */
    public String generar(Usuario usuario) {
        Instant ahora = Instant.now();
        JwtClaimsSet datos = JwtClaimsSet.builder()
                .issuer("makuchi-api")
                .issuedAt(ahora)
                .expiresAt(ahora.plus(minutosVigencia, ChronoUnit.MINUTES))
                .subject(usuario.getUsuario())
                .claim("idUsuario", usuario.getIdUsuario())
                .claim("nombre", usuario.getNombre())
                .claim("rol", usuario.getRol().name())
                .build();
        JwsHeader cabecera = JwsHeader.with(MacAlgorithm.HS256).build();
        return jwtEncoder.encode(JwtEncoderParameters.from(cabecera, datos)).getTokenValue();
    }
}
