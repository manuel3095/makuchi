package co.makuchi.movil.dominio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.math.BigDecimal;
import org.junit.Test;

/** Pruebas unitarias de formatos y validaciones de formularios. */
public class FormatoYValidacionesTest {

    @Test
    public void formateaPesosYCantidades() {
        assertEquals("$ 11.500", Formato.pesos(new BigDecimal("11500")));
        assertEquals("− $ 20.000", Formato.pesos(new BigDecimal("-20000")));
        assertEquals("1,5 lb", Formato.cantidad(new BigDecimal("1.500"), "LIBRA"));
        assertEquals(0, BigDecimal.ZERO.compareTo(Formato.numero("abc")));
    }

    @Test
    public void validaIngreso() {
        assertEquals("Escriba el usuario.", Validaciones.validarIngreso(" ", "x"));
        assertEquals("Escriba la contraseña.", Validaciones.validarIngreso("admin", ""));
        assertNull(Validaciones.validarIngreso("admin", "clave"));
    }

    @Test
    public void validaAbono() {
        BigDecimal saldo = new BigDecimal("8500");
        assertEquals("Escriba un valor mayor que cero.", Validaciones.validarAbono(BigDecimal.ZERO, saldo, "EFECTIVO", null));
        assertEquals("El abono no puede ser mayor que el saldo ($ 8.500).", Validaciones.validarAbono(new BigDecimal("9000"), saldo, "EFECTIVO", null));
        assertEquals("Escriba el número de comprobante del pago electrónico.", Validaciones.validarAbono(new BigDecimal("1000"), saldo, "NEQUI", ""));
        assertNull(Validaciones.validarAbono(new BigDecimal("1000"), saldo, "NEQUI", "M1"));
    }

    @Test
    public void validaServidor() {
        assertNull(Validaciones.validarServidor("https://makuchi-api.onrender.com"));
        assertEquals("La dirección del servidor debe empezar por http:// o https://", Validaciones.validarServidor("makuchi.com"));
    }
}
