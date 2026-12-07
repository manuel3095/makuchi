package co.makuchi.movil;

import static androidx.test.espresso.Espresso.onView;
import static androidx.test.espresso.Espresso.pressBack;
import static androidx.test.espresso.action.ViewActions.click;
import static androidx.test.espresso.action.ViewActions.closeSoftKeyboard;
import static androidx.test.espresso.action.ViewActions.replaceText;
import static androidx.test.espresso.action.ViewActions.scrollTo;
import static androidx.test.espresso.assertion.ViewAssertions.matches;
import static androidx.test.espresso.matcher.RootMatchers.isDialog;
import static androidx.test.espresso.matcher.ViewMatchers.isDisplayed;
import static androidx.test.espresso.matcher.ViewMatchers.withId;
import static androidx.test.espresso.matcher.ViewMatchers.withSubstring;
import static androidx.test.espresso.matcher.ViewMatchers.withText;

import android.content.Context;
import android.os.Bundle;
import android.os.SystemClock;
import androidx.test.core.app.ActivityScenario;
import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;
import co.makuchi.movil.datos.Sesion;
import co.makuchi.movil.ui.LoginActivity;
import org.junit.Test;
import org.junit.runner.RunWith;

/**
 * Recorrido de la app contra la API real (http://10.0.2.2:8080 desde el emulador). Verifica las historias de usuario
 * principales y guarda una captura de cada pantalla. Las contraseñas llegan como argumentos de la instrumentación.
 */
@RunWith(AndroidJUnit4.class)
public class RecorridoCapturasTest {

    private final Bundle argumentos = InstrumentationRegistry.getArguments();
    private final Context contexto = InstrumentationRegistry.getInstrumentation().getTargetContext();

    @Test
    public void recorridoCompleto() throws Exception {
        new Sesion(contexto).cerrar();
        try (ActivityScenario<LoginActivity> escenario = ActivityScenario.launch(LoginActivity.class)) {
            esperarTexto("Iniciar sesión");
            captura("01_ingreso");

            // HU-01: validación de campos y error de autenticación
            onView(withId(R.id.botonIngresar)).perform(click());
            esperarTexto("Escriba el usuario.");
            captura("02_ingreso_campos_vacios");
            ingresar("vendedor1", "clave-equivocada");
            esperarSubtexto("Error en la autenticación");
            captura("03_ingreso_incorrecto");

            // Ingreso del vendedor
            ingresar("vendedor1", argumentos.getString("claveVendedor"));
            esperarTexto("Vendedor");
            captura("04_inicio_vendedor");

            // HU-13: productos con alerta de existencia mínima
            onView(withId(R.id.botonProductos)).perform(click());
            esperarTexto("Arroz Diana 500 g");
            captura("05_productos");
            pressBack();

            // HU-09: venta con pago combinado
            onView(withId(R.id.botonVenta)).perform(click());
            agregarProducto("arroz", "Arroz Diana 500 g", "2");
            agregarProducto("gaseosa", "Gaseosa 1,5 L", "1");
            onView(withId(R.id.campoEfectivo)).perform(scrollTo(), replaceText("6500"));
            onView(withId(R.id.campoRecibido)).perform(scrollTo(), replaceText("10000"));
            onView(withId(R.id.campoNequi)).perform(scrollTo(), replaceText("5000"));
            onView(withId(R.id.campoComprobante)).perform(scrollTo(), replaceText(""), closeSoftKeyboard());
            esperarSubtexto("comprobante de Nequi");
            captura("06_venta_sin_comprobante");
            onView(withId(R.id.campoComprobante)).perform(scrollTo(), replaceText("M800001"), closeSoftKeyboard());
            esperarTexto("Pago completo.");
            onView(withId(R.id.textoTotal)).check(matches(withText("$ 11.500")));
            captura("07_venta_pago_completo");
            onView(withId(R.id.botonConfirmar)).perform(scrollTo(), click());
            esperarTexto("Venta registrada");
            captura("08_venta_registrada");
            onView(withText("Aceptar")).inRoot(isDialog()).perform(click());
            pressBack();

            // HU-03 y HU-06: clientes y estado de cuenta
            onView(withId(R.id.botonClientes)).perform(click());
            esperarSubtexto("Rosa Pérez");
            captura("09_clientes");
            onView(withSubstring("Rosa Pérez")).perform(click());
            esperarTexto("Movimientos");
            esperar(() -> onView(withId(R.id.textoCupo)).check(matches(withSubstring("Saldo $ 8.500"))));
            captura("10_estado_cuenta");

            // HU-05: abono mayor que el saldo y abono válido
            onView(withId(R.id.botonAbono)).perform(click());
            onView(withId(R.id.campoValor)).inRoot(isDialog()).perform(replaceText("20000"), closeSoftKeyboard());
            onView(withText("Registrar")).inRoot(isDialog()).perform(click());
            esperarSubtexto("no puede ser mayor que el saldo");
            captura("11_abono_mayor_que_saldo");
            onView(withId(R.id.campoValor)).inRoot(isDialog()).perform(replaceText("3500"), closeSoftKeyboard());
            onView(withText("Registrar")).inRoot(isDialog()).perform(click());
            esperarSubtexto("Abono registrado");
            captura("12_abono_registrado");

            // HU-04: fiado que supera el cupo
            onView(withId(R.id.botonFiado)).perform(click());
            onView(withId(R.id.campoValor)).inRoot(isDialog()).perform(replaceText("200000"), closeSoftKeyboard());
            captura("13_fiado_dialogo");
            onView(withText("Registrar")).inRoot(isDialog()).perform(click());
            esperarSubtexto("quedó pendiente de autorización");
            captura("14_fiado_pendiente");
            pressBack();
            pressBack();

            // HU-02 y HU-21: el administrador ve el panel del día
            onView(withId(R.id.botonSalir)).perform(click());
            ingresar("admin", argumentos.getString("claveAdmin"));
            esperarTexto("Administrador");
            captura("15_inicio_administrador");
            onView(withId(R.id.botonPanel)).perform(click());
            esperarTexto("Cartera total (fiados por cobrar)");
            captura("16_panel_administrador");
        }
    }

    private void ingresar(String usuario, String clave) {
        esperarTexto("Iniciar sesión");
        onView(withId(R.id.campoUsuario)).perform(replaceText(usuario));
        onView(withId(R.id.campoContrasena)).perform(replaceText(clave), closeSoftKeyboard());
        onView(withId(R.id.botonIngresar)).perform(click());
    }

    private void agregarProducto(String busqueda, String nombre, String cantidad) {
        onView(withId(R.id.campoBuscar)).perform(replaceText(busqueda), closeSoftKeyboard());
        esperarTexto(nombre);
        onView(withText(nombre)).perform(click());
        onView(withText("Agregar")).inRoot(isDialog()).check(matches(isDisplayed()));
        onView(withText("1")).inRoot(isDialog()).perform(replaceText(cantidad));
        onView(withText("Agregar")).inRoot(isDialog()).perform(click());
        SystemClock.sleep(500);
    }

    /** Espera hasta 60 s a que aparezca un texto exacto (la API puede tardar). */
    private void esperarTexto(String texto) {
        esperar(() -> onView(withText(texto)).check(matches(isDisplayed())));
    }

    private void esperarSubtexto(String texto) {
        esperar(() -> onView(withSubstring(texto)).check(matches(isDisplayed())));
    }

    private void esperar(Runnable comprobacion) {
        long limite = SystemClock.uptimeMillis() + 60_000;
        while (true) {
            try {
                comprobacion.run();
                return;
            } catch (Throwable error) {
                if (SystemClock.uptimeMillis() > limite) {
                    throw error;
                }
                SystemClock.sleep(400);
            }
        }
    }

    /** Toma la captura con screencap (usuario shell) en /sdcard/Download para poder copiarla con adb pull. */
    private void captura(String nombre) throws Exception {
        SystemClock.sleep(700);
        InstrumentationRegistry.getInstrumentation().waitForIdleSync();
        shell("mkdir -p /sdcard/Download/capturas-movil");
        shell("screencap -p /sdcard/Download/capturas-movil/" + nombre + ".png");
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
