package co.makuchi.api.exception;

/** Error por incumplir una regla del negocio; se responde con HTTP 409. */
public class ReglaNegocioException extends RuntimeException {

    public ReglaNegocioException(String mensaje) {
        super(mensaje);
    }
}
