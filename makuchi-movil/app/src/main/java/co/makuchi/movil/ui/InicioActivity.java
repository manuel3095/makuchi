package co.makuchi.movil.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import co.makuchi.movil.R;

/** Menú principal según el rol: el panel del día solo aparece para el administrador. */
public class InicioActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (!sesion.activa()) {
            return;
        }
        setContentView(R.layout.activity_inicio);
        setTitle(R.string.app_name);
        ((TextView) findViewById(R.id.textoSaludo)).setText("Hola, " + sesion.getNombre());
        ((TextView) findViewById(R.id.textoRol)).setText(sesion.esAdministrador() ? "Administrador" : "Vendedor");
        findViewById(R.id.botonVenta).setOnClickListener(v -> startActivity(new Intent(this, VentaActivity.class)));
        findViewById(R.id.botonClientes).setOnClickListener(v -> startActivity(new Intent(this, ClientesActivity.class)));
        findViewById(R.id.botonProductos).setOnClickListener(v -> startActivity(new Intent(this, ProductosActivity.class)));
        View botonPanel = findViewById(R.id.botonPanel);
        botonPanel.setVisibility(sesion.esAdministrador() ? View.VISIBLE : View.GONE);
        botonPanel.setOnClickListener(v -> startActivity(new Intent(this, PanelActivity.class)));
        findViewById(R.id.botonSalir).setOnClickListener(v -> {
            sesion.cerrar();
            irAlIngreso();
        });
    }
}
