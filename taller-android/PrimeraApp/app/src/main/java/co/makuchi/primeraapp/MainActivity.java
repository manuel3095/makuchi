package co.makuchi.primeraapp;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

/** Actividad principal: muestra un mensaje de bienvenida y saluda con el nombre escrito. */
public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
        EditText campoNombre = findViewById(R.id.campoNombre);
        TextView textoSaludo = findViewById(R.id.textoSaludo);
        findViewById(R.id.botonSaludar).setOnClickListener(v ->
                textoSaludo.setText(Saludo.para(campoNombre.getText().toString())));
    }
}
