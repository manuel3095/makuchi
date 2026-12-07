package co.makuchi.movil.datos;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/**
 * Cliente de la API REST de MAKUCHI. Todas las peticiones de la app pasan por esta clase, que agrega el token,
 * envía y recibe JSON y traduce los errores a {@link ApiException}. Debe llamarse fuera del hilo principal.
 */
public class ApiCliente {

    private static final int TIEMPO_ESPERA_MS = 60_000; // el plan gratuito del servidor tarda hasta un minuto en despertar

    private final Sesion sesion;

    public ApiCliente(Sesion sesion) {
        this.sesion = sesion;
    }

    // ---- Servicios ----

    public JSONObject iniciarSesion(String usuario, String contrasena) throws ApiException {
        try {
            JSONObject cuerpo = new JSONObject().put("usuario", usuario).put("contrasena", contrasena);
            return new JSONObject(peticion("POST", "/api/auth/login", cuerpo.toString(), false));
        } catch (JSONException e) {
            throw new ApiException(0, "Respuesta inválida del servidor.");
        }
    }

    public JSONArray productos(String q) throws ApiException {
        return arreglo(peticion("GET", "/api/productos" + consulta(q), null, true));
    }

    public JSONArray clientes(String q) throws ApiException {
        return arreglo(peticion("GET", "/api/clientes" + consulta(q), null, true));
    }

    public JSONObject estadoCuenta(int idCliente) throws ApiException {
        return objeto(peticion("GET", "/api/clientes/" + idCliente + "/estado-cuenta", null, true));
    }

    public JSONObject registrarVenta(JSONObject venta) throws ApiException {
        return objeto(peticion("POST", "/api/ventas", venta.toString(), true));
    }

    public JSONObject registrarFiado(JSONObject fiado) throws ApiException {
        return objeto(peticion("POST", "/api/fiados", fiado.toString(), true));
    }

    public JSONObject registrarAbono(JSONObject abono) throws ApiException {
        return objeto(peticion("POST", "/api/abonos", abono.toString(), true));
    }

    public JSONObject panel() throws ApiException {
        return objeto(peticion("GET", "/api/panel", null, true));
    }

    // ---- Infraestructura ----

    private String peticion(String metodo, String ruta, String cuerpo, boolean conToken) throws ApiException {
        HttpURLConnection conexion = null;
        try {
            conexion = (HttpURLConnection) new URL(sesion.getServidor() + ruta).openConnection();
            conexion.setRequestMethod(metodo);
            conexion.setConnectTimeout(TIEMPO_ESPERA_MS);
            conexion.setReadTimeout(TIEMPO_ESPERA_MS);
            conexion.setRequestProperty("Accept", "application/json");
            if (conToken && sesion.getToken() != null) {
                conexion.setRequestProperty("Authorization", "Bearer " + sesion.getToken());
            }
            if (cuerpo != null) {
                conexion.setDoOutput(true);
                conexion.setRequestProperty("Content-Type", "application/json; charset=UTF-8");
                try (OutputStream salida = conexion.getOutputStream()) {
                    salida.write(cuerpo.getBytes(StandardCharsets.UTF_8));
                }
            }
            int estado = conexion.getResponseCode();
            String texto = leer(estado >= 400 ? conexion.getErrorStream() : conexion.getInputStream());
            if (estado >= 400) {
                if (estado == 401 && conToken) {
                    sesion.cerrar();
                }
                throw new ApiException(estado, mensajeDeError(texto, estado));
            }
            return texto;
        } catch (IOException e) {
            throw new ApiException(0, "No se pudo conectar con el servidor. Revise la conexión e intente de nuevo.");
        } finally {
            if (conexion != null) {
                conexion.disconnect();
            }
        }
    }

    private static String leer(InputStream entrada) throws IOException {
        if (entrada == null) {
            return "";
        }
        try (InputStream in = entrada; ByteArrayOutputStream buffer = new ByteArrayOutputStream()) {
            byte[] bloque = new byte[4096];
            int n;
            while ((n = in.read(bloque)) != -1) {
                buffer.write(bloque, 0, n);
            }
            return buffer.toString("UTF-8");
        }
    }

    private static String mensajeDeError(String texto, int estado) {
        try {
            String mensaje = new JSONObject(texto).optString("mensaje", "");
            if (!mensaje.isEmpty()) {
                return mensaje;
            }
        } catch (JSONException ignorado) {
            // El cuerpo no es JSON: se usa el mensaje general
        }
        return estado == 403 ? "No tiene permiso para esta opción." : "Ocurrió un error en el servidor.";
    }

    private static String consulta(String q) {
        if (q == null || q.trim().isEmpty()) {
            return "";
        }
        try {
            return "?q=" + URLEncoder.encode(q.trim(), "UTF-8");
        } catch (IOException e) {
            return "";
        }
    }

    private static JSONArray arreglo(String texto) throws ApiException {
        try {
            return new JSONArray(texto);
        } catch (JSONException e) {
            throw new ApiException(0, "Respuesta inválida del servidor.");
        }
    }

    private static JSONObject objeto(String texto) throws ApiException {
        try {
            return new JSONObject(texto);
        } catch (JSONException e) {
            throw new ApiException(0, "Respuesta inválida del servidor.");
        }
    }
}
