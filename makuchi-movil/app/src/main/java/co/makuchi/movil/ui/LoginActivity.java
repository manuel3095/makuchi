package co.makuchi.movil.ui;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ProgressBar;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import co.makuchi.movil.R;
import co.makuchi.movil.dominio.Validaciones;
import com.google.android.material.textfield.TextInputLayout;

/** Pantalla de ingreso (HU-01): valida los campos y pide el token a la API. */
public class LoginActivity extends BaseActivity {

    private EditText campoUsuario;
    private EditText campoContrasena;
    private TextInputLayout capaUsuario;
    private TextInputLayout capaContrasena;
    private TextView textoError;
    private TextView textoServidor;
    private Button botonIngresar;
    private ProgressBar progreso;

    @Override
    protected boolean requiereSesion() {
        return false;
    }

    @Override
    protected void onCreate(Bundle estado) {
        super.onCreate(estado);
        if (sesion.activa()) {
            abrirInicio();
            return;
        }
        setContentView(R.layout.activity_login);
        campoUsuario = findViewById(R.id.campoUsuario);
        campoContrasena = findViewById(R.id.campoContrasena);
        capaUsuario = findViewById(R.id.capaUsuario);
        capaContrasena = findViewById(R.id.capaContrasena);
        textoError = findViewById(R.id.textoError);
        textoServidor = findViewById(R.id.textoServidor);
        botonIngresar = findViewById(R.id.botonIngresar);
        progreso = findViewById(R.id.progreso);
        mostrarServidor();
        botonIngresar.setOnClickListener(v -> ingresar());
        findViewById(R.id.botonServidor).setOnClickListener(v -> cambiarServidor());
    }

    private void ingresar() {
        String usuario = campoUsuario.getText().toString();
        String contrasena = campoContrasena.getText().toString();
        capaUsuario.setError(null);
        capaContrasena.setError(null);
        textoError.setVisibility(View.GONE);
        String error = Validaciones.validarIngreso(usuario, contrasena);
        if (error != null) {
            if (error.contains("usuario")) {
                capaUsuario.setError(error);
            } else {
                capaContrasena.setError(error);
            }
            return;
        }
        cargando(true);
        enSegundoPlano(() -> api.iniciarSesion(usuario.trim(), contrasena), respuesta -> {
            sesion.iniciar(respuesta.optString("token"), respuesta.optString("nombre"), respuesta.optString("rol"));
            abrirInicio();
        }, e -> {
            cargando(false);
            campoContrasena.setText("");
            textoError.setText(e.getMessage());
            textoError.setVisibility(View.VISIBLE);
        });
    }

    private void cambiarServidor() {
        EditText campo = new EditText(this);
        campo.setInputType(InputType.TYPE_TEXT_VARIATION_URI);
        campo.setText(sesion.getServidor());
        new AlertDialog.Builder(this)
                .setTitle(R.string.servidor)
                .setMessage("Ejemplo: https://makuchi-api.onrender.com")
                .setView(campo)
                .setPositiveButton("Guardar", (d, w) -> {
                    String url = campo.getText().toString();
                    String error = Validaciones.validarServidor(url);
                    if (error != null) {
                        textoError.setText(error);
                        textoError.setVisibility(View.VISIBLE);
                    } else {
                        sesion.setServidor(url);
                        mostrarServidor();
                    }
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }

    private void mostrarServidor() {
        textoServidor.setText("Servidor: " + sesion.getServidor());
    }

    private void cargando(boolean si) {
        botonIngresar.setEnabled(!si);
        progreso.setVisibility(si ? View.VISIBLE : View.GONE);
    }

    private void abrirInicio() {
        startActivity(new Intent(this, InicioActivity.class));
        finish();
    }
}
