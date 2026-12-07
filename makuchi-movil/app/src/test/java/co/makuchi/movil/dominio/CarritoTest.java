package co.makuchi.movil.dominio;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import java.math.BigDecimal;
import org.junit.Test;

/** Pruebas unitarias del carrito de la venta. */
public class CarritoTest {

    private static ItemCarrito arroz(String cantidad) {
        return new ItemCarrito(1, "Arroz Diana 500 g", "UNIDAD", new BigDecimal("3200"), new BigDecimal("30"), new BigDecimal(cantidad));
    }

    @Test
    public void sumaCantidadesDelMismoProductoYCalculaTotal() {
        Carrito carrito = new Carrito();
        assertNull(carrito.agregar(arroz("1")));
        assertNull(carrito.agregar(arroz("1")));
        assertNull(carrito.agregar(new ItemCarrito(3, "Gaseosa 1,5 L", "UNIDAD", new BigDecimal("5100"), new BigDecimal("24"), BigDecimal.ONE)));
        assertEquals(2, carrito.getItems().size());
        assertEquals(0, new BigDecimal("11500").compareTo(carrito.total()));
    }

    @Test
    public void rechazaCantidadMayorQueLaExistencia() {
        Carrito carrito = new Carrito();
        assertNotNull(carrito.agregar(arroz("31")));
        assertNull(carrito.agregar(arroz("30")));
        assertNotNull(carrito.agregar(arroz("1")));
    }

    @Test
    public void subtotalPorPesoSeRedondea() {
        ItemCarrito queso = new ItemCarrito(2, "Queso costeño", "LIBRA", new BigDecimal("9000"), new BigDecimal("12"), new BigDecimal("1.5"));
        assertEquals(0, new BigDecimal("13500").compareTo(queso.subtotal()));
    }
}
