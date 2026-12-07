package co.makuchi.movil.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import co.makuchi.movil.R;
import co.makuchi.movil.dominio.Formato;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** Indicadores del día para el administrador (HU-21): ventas por medio de pago, cartera y alertas. */
public class PanelActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (!sesion.activa()) {
            return;
        }
        setContentView(R.layout.activity_panel);
        RecyclerView lista = findViewById(R.id.lista);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        FilasAdapter adaptador = new FilasAdapter(null);
        lista.setAdapter(adaptador);
        ProgressBar progreso = findViewById(R.id.progreso);
        TextView textoMensaje = findViewById(R.id.textoMensaje);
        progreso.setVisibility(View.VISIBLE);
        enSegundoPlano(() -> api.panel(), panel -> {
            progreso.setVisibility(View.GONE);
            List<Fila> filas = new ArrayList<>();
            filas.add(new Fila("Ventas en efectivo hoy", null, Formato.pesos(decimal(panel, "ventasEfectivo")), false, null));
            filas.add(new Fila("Ventas por Nequi hoy", null, Formato.pesos(decimal(panel, "ventasNequi")), false, null));
            filas.add(new Fila("Ventas por Daviplata hoy", null, Formato.pesos(decimal(panel, "ventasDaviplata")), false, null));
            filas.add(new Fila("Cartera total (fiados por cobrar)", null, Formato.pesos(decimal(panel, "cartera")), false, null));
            filas.add(new Fila("Fiados pendientes de autorización", null, String.valueOf(panel.optLong("fiadosPendientes")),
                    panel.optLong("fiadosPendientes") > 0, null));
            JSONArray alertas = panel.optJSONArray("alertasExistencia");
            for (int i = 0; alertas != null && i < alertas.length(); i++) {
                JSONObject p = alertas.optJSONObject(i);
                filas.add(new Fila("Existencia mínima: " + p.optString("nombre"), "Mínimo " + Formato.cantidad(decimal(p, "existenciaMinima"),
                        p.optString("unidadVenta")), Formato.cantidad(decimal(p, "existencia"), p.optString("unidadVenta")), true, p));
            }
            adaptador.mostrar(filas);
        }, e -> {
            progreso.setVisibility(View.GONE);
            textoMensaje.setText(e.getMessage());
            textoMensaje.setVisibility(View.VISIBLE);
        });
    }
}
