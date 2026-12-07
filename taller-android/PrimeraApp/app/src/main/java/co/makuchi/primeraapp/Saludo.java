package co.makuchi.primeraapp;

/** Construye el mensaje de saludo; se separa de la actividad para poder probarlo con JUnit. */
public final class Saludo {

    private Saludo() {
    }

    public static String para(String nombre) {
        if (nombre == null || nombre.trim().isEmpty()) {
            return "Escriba su nombre para saludarle.";
        }
        return "¡Hola, " + nombre.trim() + "! Esta es la primera app Android de MAKUCHI.";
    }
}
