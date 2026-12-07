package co.makuchi.movil.datos;

import android.content.Context;
import android.content.SharedPreferences;
import co.makuchi.movil.BuildConfig;

/**
 * Guarda en el teléfono la dirección del servidor y los datos de la sesión (token, nombre y rol).
 * La contraseña nunca se guarda.
 */
public class Sesion {

    private static final String ARCHIVO = "makuchi_sesion";
    private final SharedPreferences preferencias;

    public Sesion(Context contexto) {
        preferencias = contexto.getApplicationContext().getSharedPreferences(ARCHIVO, Context.MODE_PRIVATE);
    }

    public String getServidor() {
        return preferencias.getString("servidor", BuildConfig.API_URL);
    }

    public void setServidor(String servidor) {
        String limpio = servidor.trim();
        while (limpio.endsWith("/")) {
            limpio = limpio.substring(0, limpio.length() - 1);
        }
        preferencias.edit().putString("servidor", limpio).apply();
    }

    public void iniciar(String token, String nombre, String rol) {
        preferencias.edit().putString("token", token).putString("nombre", nombre).putString("rol", rol).apply();
    }

    public void cerrar() {
        preferencias.edit().remove("token").remove("nombre").remove("rol").apply();
    }

    public boolean activa() {
        return getToken() != null;
    }

    public String getToken() {
        return preferencias.getString("token", null);
    }

    public String getNombre() {
        return preferencias.getString("nombre", "");
    }

    public boolean esAdministrador() {
        return "ADMINISTRADOR".equals(preferencias.getString("rol", ""));
    }
}
