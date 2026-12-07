package co.makuchi.movil.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import co.makuchi.movil.R;
import co.makuchi.movil.dominio.Carrito;
import co.makuchi.movil.dominio.Formato;
import co.makuchi.movil.dominio.ItemCarrito;
import co.makuchi.movil.dominio.Pago;
import co.makuchi.movil.dominio.ReglasVenta;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Registro de una venta con pagos combinados en efectivo, Nequi y Daviplata (HU-09). */
public class VentaActivity extends BaseActivity {

    private final Carrito carrito = new Carrito();
    private FilasAdapter adaptadorResultados;
    private FilasAdapter adaptadorCarrito;
    private EditText campoBuscar;
    private EditText campoEfectivo;
    private EditText campoRecibido;
    private EditText campoNequi;
    private EditText campoDaviplata;
    private EditText campoComprobante;
    private TextView textoTotal;
    private TextView textoVuelto;
    private TextView textoEstadoPago;
    private TextView textoCarritoVacio;
    private Button botonConfirmar;
    private ProgressBar progreso;
    private final Handler espera = new Handler(Looper.getMainLooper());
    private Runnable busquedaPendiente;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (!sesion.activa()) {
            return;
        }
        setContentView(R.layout.activity_venta);
        campoBuscar = findViewById(R.id.campoBuscar);
        campoEfectivo = findViewById(R.id.campoEfectivo);
        campoRecibido = findViewById(R.id.campoRecibido);
        campoNequi = findViewById(R.id.campoNequi);
        campoDaviplata = findViewById(R.id.campoDaviplata);
        campoComprobante = findViewById(R.id.campoComprobante);
        textoTotal = findViewById(R.id.textoTotal);
        textoVuelto = findViewById(R.id.textoVuelto);
        textoEstadoPago = findViewById(R.id.textoEstadoPago);
        textoCarritoVacio = findViewById(R.id.textoCarritoVacio);
        botonConfirmar = findViewById(R.id.botonConfirmar);
        progreso = findViewById(R.id.progreso);

        RecyclerView listaResultados = findViewById(R.id.listaResultados);
        listaResultados.setLayoutManager(new LinearLayoutManager(this));
        adaptadorResultados = new FilasAdapter((fila, posicion) -> pedirCantidad((JSONObject) fila.dato));
        listaResultados.setAdapter(adaptadorResultados);

        RecyclerView listaCarrito = findViewById(R.id.listaCarrito);
        listaCarrito.setLayoutManager(new LinearLayoutManager(this));
        adaptadorCarrito = new FilasAdapter((fila, posicion) -> confirmarQuitar(posicion));
        listaCarrito.setAdapter(adaptadorCarrito);

        campoBuscar.addTextChangedListener(new Observador(() -> {
            if (busquedaPendiente != null) {
                espera.removeCallbacks(busquedaPendiente);
            }
            busquedaPendiente = this::buscar;
            espera.postDelayed(busquedaPendiente, 350);
        }));
        Observador recalcular = new Observador(this::actualizarPago);
        for (EditText campo : new EditText[] {campoEfectivo, campoRecibido, campoNequi, campoDaviplata, campoComprobante}) {
            campo.addTextChangedListener(recalcular);
        }
        botonConfirmar.setOnClickListener(v -> confirmar());
        actualizarCarrito();
    }

    private void buscar() {
        String texto = campoBuscar.getText().toString().trim();
        if (texto.length() < 2) {
            adaptadorResultados.mostrar(new ArrayList<>());
            return;
        }
        enSegundoPlano(() -> api.productos(texto), productos -> {
            List<Fila> filas = new ArrayList<>();
            for (int i = 0; i < productos.length() && i < 6; i++) {
                JSONObject p = productos.optJSONObject(i);
                filas.add(new Fila(p.optString("nombre"), "Existencia " + Formato.cantidad(decimal(p, "existencia"), p.optString("unidadVenta")),
                        Formato.pesos(decimal(p, "precioVenta")), false, p));
            }
            adaptadorResultados.mostrar(filas);
        }, e -> textoEstadoPago.setText(e.getMessage()));
    }

    private void pedirCantidad(JSONObject producto) {
        EditText campo = new EditText(this);
        boolean porUnidad = "UNIDAD".equals(producto.optString("unidadVenta"));
        campo.setInputType(porUnidad ? InputType.TYPE_CLASS_NUMBER : InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        campo.setText("1");
        campo.setSelectAllOnFocus(true);
        new AlertDialog.Builder(this)
                .setTitle(producto.optString("nombre"))
                .setMessage("Cantidad (" + Formato.cantidad(BigDecimal.ONE, producto.optString("unidadVenta")).replace("1 ", "") + ")")
                .setView(campo)
                .setPositiveButton("Agregar", (d, w) -> {
                    ItemCarrito item = new ItemCarrito(producto.optInt("idProducto"), producto.optString("nombre"),
                            producto.optString("unidadVenta"), decimal(producto, "precioVenta"), decimal(producto, "existencia"),
                            Formato.numero(campo.getText().toString()));
                    String error = carrito.agregar(item);
                    if (error != null) {
                        textoEstadoPago.setText(error);
                    } else {
                        campoBuscar.setText("");
                        adaptadorResultados.mostrar(new ArrayList<>());
                        actualizarCarrito();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void confirmarQuitar(int posicion) {
        ItemCarrito item = carrito.getItems().get(posicion);
        new AlertDialog.Builder(this)
                .setMessage("¿Quitar " + item.getNombre() + " de la venta?")
                .setPositiveButton("Quitar", (d, w) -> {
                    carrito.quitar(posicion);
                    actualizarCarrito();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void actualizarCarrito() {
        List<Fila> filas = new ArrayList<>();
        for (ItemCarrito item : carrito.getItems()) {
            filas.add(new Fila(item.getNombre(), Formato.cantidad(item.getCantidad(), item.getUnidadVenta()) + " × " + Formato.pesos(item.getPrecio())
                    + " · toque para quitar", Formato.pesos(item.subtotal()), false, item));
        }
        adaptadorCarrito.mostrar(filas);
        textoCarritoVacio.setVisibility(carrito.estaVacio() ? View.VISIBLE : View.GONE);
        textoTotal.setText(Formato.pesos(carrito.total()));
        actualizarPago();
    }

    private Pago leerPago() {
        return new Pago(Formato.numero(campoEfectivo.getText().toString()), Formato.numero(campoRecibido.getText().toString()),
                Formato.numero(campoNequi.getText().toString()), Formato.numero(campoDaviplata.getText().toString()),
                campoComprobante.getText().toString());
    }

    private void actualizarPago() {
        Pago pago = leerPago();
        String error = ReglasVenta.validarPago(carrito.total(), pago, !carrito.estaVacio());
        textoVuelto.setText("Vuelto: " + Formato.pesos(pago.vuelto()));
        textoEstadoPago.setText(error == null ? "Pago completo." : error);
        textoEstadoPago.setTextColor(getColor(error == null ? R.color.mk_acento : R.color.mk_alerta));
        botonConfirmar.setEnabled(error == null);
    }

    private void confirmar() {
        Pago pago = leerPago();
        JSONObject venta;
        try {
            JSONArray items = new JSONArray();
            for (ItemCarrito item : carrito.getItems()) {
                items.put(new JSONObject().put("idProducto", item.getIdProducto()).put("cantidad", item.getCantidad()));
            }
            JSONArray pagos = new JSONArray();
            if (pago.efectivo.signum() > 0) {
                pagos.put(new JSONObject().put("medioPago", "EFECTIVO").put("valor", pago.efectivo).put("valorRecibido", pago.recibido));
            }
            if (pago.nequi.signum() > 0) {
                pagos.put(new JSONObject().put("medioPago", "NEQUI").put("valor", pago.nequi).put("numeroComprobante", pago.comprobante));
            }
            if (pago.daviplata.signum() > 0) {
                pagos.put(new JSONObject().put("medioPago", "DAVIPLATA").put("valor", pago.daviplata).put("numeroComprobante", pago.comprobante));
            }
            venta = new JSONObject().put("items", items).put("pagos", pagos);
        } catch (JSONException e) {
            textoEstadoPago.setText("No se pudo preparar la venta.");
            return;
        }
        botonConfirmar.setEnabled(false);
        progreso.setVisibility(View.VISIBLE);
        enSegundoPlano(() -> api.registrarVenta(venta), respuesta -> {
            progreso.setVisibility(View.GONE);
            String mensaje = "Venta V-" + respuesta.optInt("idVenta") + " registrada por " + Formato.pesos(decimal(respuesta, "total")) + ".";
            BigDecimal vuelto = decimal(respuesta, "vuelto");
            if (vuelto.signum() > 0) {
                mensaje += "\nEntregue " + Formato.pesos(vuelto) + " de vuelto.";
            }
            new AlertDialog.Builder(this).setTitle("Venta registrada").setMessage(mensaje).setPositiveButton("Aceptar", null).show();
            carrito.vaciar();
            for (EditText campo : new EditText[] {campoEfectivo, campoRecibido, campoNequi, campoDaviplata, campoComprobante}) {
                campo.setText("");
            }
            actualizarCarrito();
        }, e -> {
            progreso.setVisibility(View.GONE);
            textoEstadoPago.setText(e.getMessage());
            botonConfirmar.setEnabled(true);
        });
    }

    /** Observa los cambios de texto y ejecuta una acción. */
    private static class Observador implements TextWatcher {
        private final Runnable accion;

        Observador(Runnable accion) {
            this.accion = accion;
        }

        @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
        @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
        @Override public void afterTextChanged(Editable s) {
            accion.run();
        }
    }
}
