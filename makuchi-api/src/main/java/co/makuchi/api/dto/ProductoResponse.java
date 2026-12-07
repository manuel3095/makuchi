package co.makuchi.api.dto;

import co.makuchi.api.model.Producto;
import java.math.BigDecimal;
import java.time.LocalDate;

/** Producto para consulta; no incluye el costo (el vendedor no debe verlo, RF01.6). */
public record ProductoResponse(Integer idProducto, String nombre, String codigoBarras, String categoria, String unidadVenta,
        BigDecimal precioVenta, BigDecimal existencia, BigDecimal existenciaMinima, LocalDate fechaVencimiento) {

    public static ProductoResponse de(Producto p) {
        return new ProductoResponse(p.getIdProducto(), p.getNombre(), p.getCodigoBarras(), p.getCategoria().getNombre(),
                p.getUnidadVenta().name(), p.getPrecioVenta(), p.getExistencia(), p.getExistenciaMinima(), p.getFechaVencimiento());
    }
}
