package co.makuchi.movil.dominio;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Productos de la venta en curso. Si se agrega un producto que ya está, se suma la cantidad. */
public class Carrito {

    private final List<ItemCarrito> items = new ArrayList<>();

    /**
     * Agrega un producto validando la cantidad y la existencia.
     *
     * @return null si se agregó, o el mensaje de error
     */
    public String agregar(ItemCarrito nuevo) {
        String error = ReglasVenta.validarCantidad(nuevo.getCantidad(), nuevo.getUnidadVenta());
        if (error != null) {
            return error;
        }
        for (ItemCarrito item : items) {
            if (item.getIdProducto() == nuevo.getIdProducto()) {
                BigDecimal suma = item.getCantidad().add(nuevo.getCantidad());
                if (suma.compareTo(item.getExistencia()) > 0) {
                    return "No hay existencia suficiente de " + item.getNombre() + ".";
                }
                item.setCantidad(suma);
                return null;
            }
        }
        if (nuevo.getCantidad().compareTo(nuevo.getExistencia()) > 0) {
            return "No hay existencia suficiente de " + nuevo.getNombre() + ".";
        }
        items.add(nuevo);
        return null;
    }

    public void quitar(int posicion) {
        items.remove(posicion);
    }

    public void vaciar() {
        items.clear();
    }

    public BigDecimal total() {
        BigDecimal total = BigDecimal.ZERO;
        for (ItemCarrito item : items) {
            total = total.add(item.subtotal());
        }
        return total;
    }

    public boolean estaVacio() {
        return items.isEmpty();
    }

    public List<ItemCarrito> getItems() {
        return Collections.unmodifiableList(items);
    }
}
