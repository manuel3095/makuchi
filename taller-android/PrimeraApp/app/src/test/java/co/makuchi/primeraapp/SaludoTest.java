package co.makuchi.primeraapp;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class SaludoTest {

    @Test
    public void saludaConElNombre() {
        assertEquals("¡Hola, Manuel! Esta es la primera app Android de MAKUCHI.", Saludo.para(" Manuel "));
    }

    @Test
    public void pideElNombreSiEstaVacio() {
        assertEquals("Escriba su nombre para saludarle.", Saludo.para(""));
    }
}
