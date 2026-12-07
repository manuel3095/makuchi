package co.makuchi.api.dto;

import java.math.BigDecimal;
import java.util.List;

/** Indicadores del día para el administrador (RF10.1). */
public record PanelResponse(BigDecimal ventasEfectivo, BigDecimal ventasNequi, BigDecimal ventasDaviplata, BigDecimal cartera,
        List<ProductoResponse> alertasExistencia, long fiadosPendientes) {
}
