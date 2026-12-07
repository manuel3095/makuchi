package co.makuchi.movil.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** Producto agregado a la venta con su cantidad. */
public class ItemCarrito {

    private final int idProducto;
    private final String nombre;
    private final String unidadVenta;
    private final BigDecimal precio;
    private final BigDecimal existencia;
    private BigDecimal cantidad;

    public ItemCarrito(int idProducto, String nombre, String unidadVenta, BigDecimal precio, BigDecimal existencia, BigDecimal cantidad) {
        this.idProducto = idProducto;
        this.nombre = nombre;
        this.unidadVenta = unidadVenta;
        this.precio = precio;
        this.existencia = existencia;
        this.cantidad = cantidad;
    }

    /** @return precio por cantidad, redondeado a pesos */
    public BigDecimal subtotal() {
        return precio.multiply(cantidad).setScale(0, RoundingMode.HALF_UP);
    }

    public int getIdProducto() { return idProducto; }
    public String getNombre() { return nombre; }
    public String getUnidadVenta() { return unidadVenta; }
    public BigDecimal getPrecio() { return precio; }
    public BigDecimal getExistencia() { return existencia; }
    public BigDecimal getCantidad() { return cantidad; }
    public void setCantidad(BigDecimal cantidad) { this.cantidad = cantidad; }
}
