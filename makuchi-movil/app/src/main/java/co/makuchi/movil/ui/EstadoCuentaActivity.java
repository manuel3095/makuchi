package co.makuchi.movil.ui;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import co.makuchi.movil.R;
import co.makuchi.movil.dominio.Formato;
import co.makuchi.movil.dominio.Validaciones;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

/** Estado de cuenta del cliente (HU-06) con el registro de fiados (HU-04) y abonos (HU-05). */
public class EstadoCuentaActivity extends BaseActivity {

    private static final String[] MEDIOS = {"EFECTIVO", "NEQUI", "DAVIPLATA"};

    private int idCliente;
    private BigDecimal saldo = BigDecimal.ZERO;
    private BigDecimal disponible = BigDecimal.ZERO;
    private FilasAdapter adaptador;
    private TextView textoCliente;
    private TextView textoCupo;
    private TextView textoPendientes;
    private TextView textoMensaje;
    private ProgressBar progreso;

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (!sesion.activa()) {
            return;
        }
        setContentView(R.layout.activity_estado_cuenta);
        idCliente = getIntent().getIntExtra("idCliente", 0);
        textoCliente = findViewById(R.id.textoCliente);
        textoCupo = findViewById(R.id.textoCupo);
        textoPendientes = findViewById(R.id.textoPendientes);
        textoMensaje = findViewById(R.id.textoMensaje);
        progreso = findViewById(R.id.progreso);
        RecyclerView lista = findViewById(R.id.lista);
        lista.setLayoutManager(new LinearLayoutManager(this));
        lista.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        adaptador = new FilasAdapter(null);
        lista.setAdapter(adaptador);
        findViewById(R.id.botonFiado).setOnClickListener(v -> dialogoFiado());
        findViewById(R.id.botonAbono).setOnClickListener(v -> dialogoAbono());
        cargar();
    }

    private void cargar() {
        progreso.setVisibility(View.VISIBLE);
        enSegundoPlano(() -> api.estadoCuenta(idCliente), this::mostrar, e -> {
            progreso.setVisibility(View.GONE);
            mensaje(e.getMessage(), true);
        });
    }

    private void mostrar(JSONObject cuenta) {
        progreso.setVisibility(View.GONE);
        JSONObject cliente = cuenta.optJSONObject("cliente");
        saldo = decimal(cliente, "saldo");
        disponible = decimal(cliente, "disponible");
        textoCliente.setText(cliente.optString("nombre"));
        textoCupo.setText("Cupo " + Formato.pesos(decimal(cliente, "cupo")) + " · Saldo " + Formato.pesos(saldo)
                + " · Disponible " + Formato.pesos(disponible));
        JSONArray pendientes = cuenta.optJSONArray("pendientes");
        if (pendientes != null && pendientes.length() > 0) {
            StringBuilder texto = new StringBuilder("Fiados pendientes de autorización: ");
            for (int i = 0; i < pendientes.length(); i++) {
                texto.append(i > 0 ? ", " : "").append(Formato.pesos(decimal(pendientes.optJSONObject(i), "valor")));
            }
            textoPendientes.setText(texto);
            textoPendientes.setVisibility(View.VISIBLE);
        } else {
            textoPendientes.setVisibility(View.GONE);
        }
        List<Fila> filas = new ArrayList<>();
        JSONArray movimientos = cuenta.optJSONArray("movimientos");
        for (int i = movimientos.length() - 1; i >= 0; i--) {
            JSONObject m = movimientos.optJSONObject(i);
            BigDecimal valor = decimal(m, "valor");
            filas.add(new Fila(m.optString("tipo") + "  " + Formato.pesos(valor), fechaHora(m.optString("fecha")),
                    "Saldo " + Formato.pesos(decimal(m, "saldo")), false, m));
        }
        adaptador.mostrar(filas);
        if (filas.isEmpty()) {
            mensaje("El cliente no tiene movimientos.", false);
        }
    }

    private void dialogoFiado() {
        View vista = LayoutInflater.from(this).inflate(R.layout.dialogo_campos, null);
        ((TextView) vista.findViewById(R.id.textoAyuda)).setText("Cupo disponible: " + Formato.pesos(disponible)
                + ". Si el valor lo supera, el fiado queda pendiente de autorización del administrador.");
        EditText campoValor = vista.findViewById(R.id.campoValor);
        TextView textoError = vista.findViewById(R.id.textoError);
        AlertDialog dialogo = new AlertDialog.Builder(this).setTitle(R.string.registrar_fiado).setView(vista)
                .setPositiveButton("Registrar", null).setNegativeButton("Cancelar", null).create();
        dialogo.setOnShowListener(d -> dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            BigDecimal valor = Formato.numero(campoValor.getText().toString());
            if (valor.signum() <= 0) {
                textoError.setText("Escriba un valor mayor que cero.");
                return;
            }
            JSONObject fiado;
            try {
                fiado = new JSONObject().put("idCliente", idCliente).put("valor", valor);
            } catch (JSONException e) {
                return;
            }
            dialogo.dismiss();
            enSegundoPlano(() -> api.registrarFiado(fiado), r -> {
                boolean pendiente = "PENDIENTE".equals(r.optString("estado"));
                mensaje(pendiente ? "El fiado supera el cupo: quedó pendiente de autorización del administrador."
                        : "Fiado de " + Formato.pesos(valor) + " registrado.", pendiente);
                cargar();
            }, e -> mensaje(e.getMessage(), true));
        }));
        dialogo.show();
    }

    private void dialogoAbono() {
        View vista = LayoutInflater.from(this).inflate(R.layout.dialogo_campos, null);
        ((TextView) vista.findViewById(R.id.textoAyuda)).setText("Saldo actual: " + Formato.pesos(saldo));
        EditText campoValor = vista.findViewById(R.id.campoValor);
        EditText campoComprobante = vista.findViewById(R.id.campoComprobante);
        View capaComprobante = vista.findViewById(R.id.capaComprobante);
        TextView textoError = vista.findViewById(R.id.textoError);
        Spinner selector = vista.findViewById(R.id.selectorMedio);
        selector.setVisibility(View.VISIBLE);
        selector.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item,
                new String[] {"Efectivo", "Nequi", "Daviplata"}));
        selector.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> p, View v, int posicion, long id) {
                capaComprobante.setVisibility(posicion == 0 ? View.GONE : View.VISIBLE);
            }
            @Override public void onNothingSelected(AdapterView<?> p) { }
        });
        AlertDialog dialogo = new AlertDialog.Builder(this).setTitle(R.string.registrar_abono).setView(vista)
                .setPositiveButton("Registrar", null).setNegativeButton("Cancelar", null).create();
        dialogo.setOnShowListener(d -> dialogo.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            BigDecimal valor = Formato.numero(campoValor.getText().toString());
            String medio = MEDIOS[selector.getSelectedItemPosition()];
            String comprobante = campoComprobante.getText().toString().trim();
            String error = Validaciones.validarAbono(valor, saldo, medio, comprobante);
            if (error != null) {
                textoError.setText(error);
                return;
            }
            JSONObject abono;
            try {
                abono = new JSONObject().put("idCliente", idCliente).put("valor", valor).put("medioPago", medio);
                if (!"EFECTIVO".equals(medio)) {
                    abono.put("numeroComprobante", comprobante);
                }
            } catch (JSONException e) {
                return;
            }
            dialogo.dismiss();
            enSegundoPlano(() -> api.registrarAbono(abono), r -> {
                mensaje("Abono registrado. Nuevo saldo: " + Formato.pesos(decimal(r, "saldoCliente")), false);
                cargar();
            }, e -> mensaje(e.getMessage(), true));
        }));
        dialogo.show();
    }

    private void mensaje(String texto, boolean alerta) {
        textoMensaje.setText(texto);
        textoMensaje.setTextColor(getColor(alerta ? R.color.mk_alerta : R.color.mk_acento));
        textoMensaje.setVisibility(View.VISIBLE);
    }
}
