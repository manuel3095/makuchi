package co.makuchi.movil.ui;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import co.makuchi.movil.datos.ApiCliente;
import co.makuchi.movil.datos.ApiException;
import co.makuchi.movil.datos.Sesion;
import java.math.BigDecimal;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.json.JSONObject;

/**
 * Base de las pantallas: da acceso a la sesión y a la API, ejecuta las peticiones fuera del hilo principal
 * y devuelve el resultado a la interfaz. Si la sesión venció, vuelve a la pantalla de ingreso.
 */
public abstract class BaseActivity extends AppCompatActivity {

    /** Trabajo que se ejecuta en segundo plano. */
    protected interface Tarea<T> {
        T ejecutar() throws ApiException;
    }

    /** Acción con el resultado, en el hilo principal. */
    protected interface Exito<T> {
        void con(T resultado);
    }

    /** Acción con el error, en el hilo principal. */
    protected interface Fallo {
        void con(ApiException error);
    }

    protected Sesion sesion;
    protected ApiCliente api;
    private final ExecutorService hilo = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        sesion = new Sesion(this);
        api = new ApiCliente(sesion);
        if (requiereSesion() && !sesion.activa()) {
            irAlIngreso();
        }
    }

    /** @return true si la pantalla necesita una sesión iniciada */
    protected boolean requiereSesion() {
        return true;
    }

    protected <T> void enSegundoPlano(Tarea<T> tarea, Exito<T> exito, Fallo fallo) {
        hilo.execute(() -> {
            try {
                T resultado = tarea.ejecutar();
                principal.post(() -> {
                    if (!isFinishing()) {
                        exito.con(resultado);
                    }
                });
            } catch (ApiException e) {
                principal.post(() -> {
                    if (isFinishing()) {
                        return;
                    }
                    if (e.getEstado() == 401 && requiereSesion()) {
                        Toast.makeText(this, "La sesión venció. Ingrese de nuevo.", Toast.LENGTH_LONG).show();
                        irAlIngreso();
                    } else {
                        fallo.con(e);
                    }
                });
            }
        });
    }

    protected void irAlIngreso() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    /** Lee un número de un objeto JSON como BigDecimal (cero si falta). */
    protected static BigDecimal decimal(JSONObject objeto, String campo) {
        Object valor = objeto.opt(campo);
        if (valor == null || valor == JSONObject.NULL) {
            return BigDecimal.ZERO;
        }
        return new BigDecimal(valor.toString());
    }

    /** Convierte 2025-12-05T09:10:00 en 05/12/2025 09:10. */
    protected static String fechaHora(String iso) {
        if (iso == null || iso.length() < 16) {
            return iso == null ? "" : iso;
        }
        return iso.substring(8, 10) + "/" + iso.substring(5, 7) + "/" + iso.substring(0, 4) + " " + iso.substring(11, 16);
    }

    @Override
    protected void onDestroy() {
        hilo.shutdownNow();
        super.onDestroy();
    }
}
