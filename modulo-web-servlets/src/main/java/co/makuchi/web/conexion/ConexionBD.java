package co.makuchi.web.conexion;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Abre conexiones a la base de datos makuchi. Los datos de conexión se leen de variables de entorno para no
 * guardar contraseñas en el código (política de confidencialidad).
 */
public final class ConexionBD {

    private static final String URL = valor("MAKUCHI_DB_URL",
            "jdbc:mysql://localhost:3306/makuchi?serverTimezone=America/Bogota&useUnicode=true&characterEncoding=UTF-8");
    private static final String USUARIO = valor("MAKUCHI_DB_USUARIO", "makuchi_app");
    private static final String CLAVE = valor("MAKUCHI_DB_CLAVE", "");

    static {
        // En Tomcat el controlador que está en WEB-INF/lib se registra explícitamente
        String controlador = valor("MAKUCHI_DB_DRIVER", "com.mysql.cj.jdbc.Driver");
        try {
            Class.forName(controlador);
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("No se encontró el controlador JDBC " + controlador, e);
        }
    }

    private ConexionBD() {
    }

    /**
     * Abre una conexión nueva. Quien la pide debe cerrarla (se recomienda try-with-resources).
     *
     * @return conexión abierta
     * @throws SQLException si el servidor no responde o los datos de acceso son incorrectos
     */
    public static Connection obtener() throws SQLException {
        return DriverManager.getConnection(URL, USUARIO, CLAVE);
    }

    private static String valor(String variable, String porDefecto) {
        String v = System.getenv(variable);
        return v == null || v.isBlank() ? porDefecto : v;
    }
}
