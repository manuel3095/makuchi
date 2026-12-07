package co.makuchi.movil.dominio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.math.BigDecimal;
import org.junit.Test;

/** Pruebas unitarias de las reglas de venta de la app. */
public class ReglasVentaTest {

    private static BigDecimal n(String v) {
        return new BigDecimal(v);
    }

    private static Pago pago(String efectivo, String recibido, String nequi, String comprobante) {
        return new Pago(n(efectivo), n(recibido), n(nequi), BigDecimal.ZERO, comprobante);
    }

    @Test
    public void exigeProductos() {
        assertEquals("Agregue productos a la venta.", ReglasVenta.validarPago(BigDecimal.ZERO, pago("0", "0", "0", ""), false));
    }

    @Test
    public void informaLoQueFalta() {
        assertEquals("Falta por pagar $ 5.000.", ReglasVenta.validarPago(n("11500"), pago("6500", "10000", "0", ""), true));
    }

    @Test
    public void rechazaPagosMayoresQueElTotal() {
        assertTrue(ReglasVenta.validarPago(n("1000"), pago("2000", "2000", "0", ""), true).startsWith("Los pagos superan"));
    }

    @Test
    public void rechazaEfectivoRecibidoMenor() {
        assertEquals("El efectivo recibido es menor que el valor en efectivo.",
                ReglasVenta.validarPago(n("5000"), pago("5000", "2000", "0", ""), true));
    }

    @Test
    public void exigeComprobanteDeNequi() {
        assertEquals("Escriba el número de comprobante de Nequi o Daviplata.",
                ReglasVenta.validarPago(n("5000"), pago("0", "0", "5000", " "), true));
    }

    @Test
    public void aceptaPagoCombinadoYCalculaVuelto() {
        Pago p = pago("6500", "10000", "5000", "M1");
        assertNull(ReglasVenta.validarPago(n("11500"), p, true));
        assertEquals(0, n("3500").compareTo(p.vuelto()));
    }

    @Test
    public void validaCantidades() {
        assertEquals("Este producto se vende por unidades enteras.", ReglasVenta.validarCantidad(n("1.5"), "UNIDAD"));
        assertNull(ReglasVenta.validarCantidad(n("1.5"), "LIBRA"));
        assertEquals("La cantidad debe ser mayor que cero.", ReglasVenta.validarCantidad(BigDecimal.ZERO, "UNIDAD"));
    }
}
