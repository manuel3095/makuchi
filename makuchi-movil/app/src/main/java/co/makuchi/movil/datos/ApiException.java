package co.makuchi.movil.datos;

/** Error de la API con el código HTTP y el mensaje en español que devuelve el servidor. */
public class ApiException extends Exception {

    private final int estado;

    public ApiException(int estado, String mensaje) {
        super(mensaje);
        this.estado = estado;
    }

    /** @return código HTTP (0 si no hubo conexión) */
    public int getEstado() {
        return estado;
    }
}
