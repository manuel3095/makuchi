package co.makuchi.api.exception;

/** Usuario o contraseña incorrectos; se responde con HTTP 401. */
public class CredencialesInvalidasException extends RuntimeException {

    public CredencialesInvalidasException() {
        super("Error en la autenticación: usuario o contraseña incorrectos.");
    }
}
