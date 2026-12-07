package co.makuchi.movil.dominio;

import java.math.BigDecimal;

/** Validaciones de los formularios de la app. */
public final class Validaciones {

    private Validaciones() {
    }

    /** @return null si los datos de ingreso están completos o el mensaje de error */
    public static String validarIngreso(String usuario, String contrasena) {
        if (usuario == null || usuario.trim().isEmpty()) {
            return "Escriba el usuario.";
        }
        if (usuario.trim().length() > 30) {
            return "El usuario tiene máximo 30 caracteres.";
        }
        if (contrasena == null || contrasena.isEmpty()) {
            return "Escriba la contraseña.";
        }
        return null;
    }

    /** @return null si el valor del abono es válido frente al saldo o el mensaje de error */
    public static String validarAbono(BigDecimal valor, BigDecimal saldo, String medio, String comprobante) {
        if (valor.signum() <= 0) {
            return "Escriba un valor mayor que cero.";
        }
        if (valor.compareTo(saldo) > 0) {
            return "El abono no puede ser mayor que el saldo (" + Formato.pesos(saldo) + ").";
        }
        if (!"EFECTIVO".equals(medio) && (comprobante == null || comprobante.trim().isEmpty())) {
            return "Escriba el número de comprobante del pago electrónico.";
        }
        return null;
    }

    /** @return null si la dirección del servidor es válida o el mensaje de error */
    public static String validarServidor(String url) {
        if (url == null || !(url.trim().startsWith("http://") || url.trim().startsWith("https://"))) {
            return "La dirección del servidor debe empezar por http:// o https://";
        }
        return null;
    }
}
