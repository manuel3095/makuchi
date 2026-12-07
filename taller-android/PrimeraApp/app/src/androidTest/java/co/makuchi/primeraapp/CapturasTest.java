package co.makuchi.primeraapp;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.graphics.Bitmap;
import android.os.SystemClock;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import java.io.File;
import java.io.FileOutputStream;
import org.junit.Test;
import org.junit.runner.RunWith;

/** Ejecuta la primera app en el emulador, verifica el saludo y guarda las capturas. */
@RunWith(AndroidJUnit4.class)
public class CapturasTest {

    @Test
    public void muestraElSaludo() throws Exception {
        try (ActivityScenario<MainActivity> escenario = ActivityScenario.launch(MainActivity.class)) {
            captura("01_inicio");
            onView(withId(R.id.campoNombre)).perform(replaceText("Manuel"), closeSoftKeyboard());
            onView(withId(R.id.botonSaludar)).perform(click());
            onView(withId(R.id.textoSaludo)).check(matches(withText("¡Hola, Manuel! Esta es la primera app Android de MAKUCHI.")));
            captura("02_saludo");
        }
    }

    private void captura(String nombre) throws Exception {
        SystemClock.sleep(600);
        Bitmap imagen = InstrumentationRegistry.getInstrumentation().getUiAutomation().takeScreenshot();
        File carpeta = new File(InstrumentationRegistry.getInstrumentation().getTargetContext().getExternalFilesDir(null), "capturas");
        carpeta.mkdirs();
        try (FileOutputStream salida = new FileOutputStream(new File(carpeta, nombre + ".png"))) {
            imagen.compress(Bitmap.CompressFormat.PNG, 100, salida);
        }
    }
}
