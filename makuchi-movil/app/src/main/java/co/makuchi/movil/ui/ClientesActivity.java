package co.makuchi.movil.ui;

import android.content.Intent;
import co.makuchi.movil.R;
import co.makuchi.movil.dominio.Formato;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** Lista de clientes con su cupo disponible (HU-03); al tocar uno se abre su estado de cuenta. */
public class ClientesActivity extends ListaActivity {

    @Override
    protected String textoAyuda() {
        return getString(R.string.buscar_cliente);
    }

    @Override
    protected void buscar(String texto) {
        cargando(true);
        enSegundoPlano(() -> api.clientes(texto), this::mostrarClientes, e -> mensaje(e.getMessage()));
    }

    private void mostrarClientes(JSONArray clientes) {
        List<Fila> filas = new ArrayList<>();
        for (int i = 0; i < clientes.length(); i++) {
            JSONObject c = clientes.optJSONObject(i);
            String apodo = c.optString("apodo", "");
            String titulo = c.optString("nombre") + (apodo.isEmpty() || "null".equals(apodo) ? "" : " (" + apodo + ")");
            BigDecimal disponible = decimal(c, "disponible");
            String detalle = "Cupo " + Formato.pesos(decimal(c, "cupo")) + " · Saldo " + Formato.pesos(decimal(c, "saldo"));
            filas.add(new Fila(titulo, detalle, Formato.pesos(disponible), disponible.signum() <= 0, c));
        }
        mostrar(filas);
    }

    @Override
    protected void alTocar(Fila fila) {
        JSONObject cliente = (JSONObject) fila.dato;
        Intent intent = new Intent(this, EstadoCuentaActivity.class);
        intent.putExtra("idCliente", cliente.optInt("idCliente"));
        startActivity(intent);
    }
}
