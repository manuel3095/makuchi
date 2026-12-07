package co.makuchi.jdbc.dao;

/** Error de validación o de una regla antes de llegar a la base de datos. */
public class DatoInvalidoException extends RuntimeException {

    public DatoInvalidoException(String mensaje) {
        super(mensaje);
    }
}
