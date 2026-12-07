package co.makuchi.movil.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import co.makuchi.movil.R;
import com.google.android.material.textfield.TextInputLayout;
import java.util.List;

/** Pantalla con búsqueda y lista; la usan Productos y Clientes. Busca mientras se escribe. */
public abstract class ListaActivity extends BaseActivity {

    protected FilasAdapter adaptador;
    private TextView textoMensaje;
    private ProgressBar progreso;
    private final Handler espera = new Handler(Looper.getMainLooper());
    private Runnable busquedaPendiente;

    protected abstract String textoAyuda();

    protected abstract void buscar(String texto);

    protected void alTocar(Fila fila) {
    }

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (!sesion.activa()) {
            return;
        }
        setContentView(R.layout.activity_lista);
        ((TextInputLayout) findViewById(R.id.capaBuscar)).setHint(textoAyuda());
        textoMensaje = findViewById(R.id.textoMensaje);
        progreso = findViewById(R.id.progreso);
        RecyclerView lista = findViewById(R.id.lista);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adaptador = new FilasAdapter((fila, posicion) -> alTocar(fila));
        lista.setAdapter(adaptador);
        EditText campo = findViewById(R.id.campoBuscar);
        campo.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                if (busquedaPendiente != null) {
                    espera.removeCallbacks(busquedaPendiente);
                }
                busquedaPendiente = () -> buscar(s.toString());
                espera.postDelayed(busquedaPendiente, 350);
            }
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (adaptador != null) {
            EditText campo = findViewById(R.id.campoBuscar);
            buscar(campo.getText().toString());
        }
    }

    protected void cargando(boolean si) {
        progreso.setVisibility(si ? View.VISIBLE : View.GONE);
    }

    protected void mostrar(List<Fila> filas) {
        cargando(false);
        adaptador.mostrar(filas);
        mensaje(filas.isEmpty() ? getString(R.string.sin_resultados) : null);
    }

    protected void mensaje(String texto) {
        cargando(false);
        textoMensaje.setText(texto);
        textoMensaje.setVisibility(texto == null ? View.GONE : View.VISIBLE);
    }
}
