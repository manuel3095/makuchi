package co.makuchi.movil.ui;

import co.makuchi.movil.R;
import co.makuchi.movil.dominio.Formato;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONObject;

/** Consulta de productos con su existencia; marca en rojo los que están en la existencia mínima (HU-13). */
public class ProductosActivity extends ListaActivity {

    @Override
    protected String textoAyuda() {
        return getString(R.string.buscar_producto);
    }

    @Override
    protected void buscar(String texto) {
        cargando(true);
        enSegundoPlano(() -> api.productos(texto), this::mostrarProductos, e -> mensaje(e.getMessage()));
    }

    private void mostrarProductos(JSONArray productos) {
        List<Fila> filas = new ArrayList<>();
        for (int i = 0; i < productos.length(); i++) {
            JSONObject p = productos.optJSONObject(i);
            BigDecimal existencia = decimal(p, "existencia");
            boolean enMinimo = existencia.compareTo(decimal(p, "existenciaMinima")) <= 0;
            String detalle = p.optString("categoria") + " · Existencia " + Formato.cantidad(existencia, p.optString("unidadVenta"))
                    + (enMinimo ? " · ¡En el mínimo!" : "");
            filas.add(new Fila(p.optString("nombre"), detalle, Formato.pesos(decimal(p, "precioVenta")), enMinimo, p));
        }
        mostrar(filas);
    }
}
