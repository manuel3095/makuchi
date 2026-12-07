package co.makuchi.primeraapp;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.os.SystemClock;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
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

    /** Toma la captura con screencap (usuario shell) en /sdcard/Download para poder copiarla con adb pull. */
    private void captura(String nombre) throws Exception {
        SystemClock.sleep(700);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        shell("mkdir -p /sdcard/Download/capturas-primeraapp");
        shell("screencap -p /sdcard/Download/capturas-primeraapp/" + nombre + ".png");
    }

    private static void shell(String comando) throws Exception {
        android.os.ParcelFileDescriptor salida = InstrumentationRegistry.getInstrumentation().getUiAutomation().executeShellCommand(comando);
        try (java.io.InputStream entrada = new android.os.ParcelFileDescriptor.AutoCloseInputStream(salida)) {
            byte[] bloque = new byte[1024];
            while (entrada.read(bloque) != -1) {
                // Se lee hasta el final para esperar a que el comando termine
            }
        }
    }
}
