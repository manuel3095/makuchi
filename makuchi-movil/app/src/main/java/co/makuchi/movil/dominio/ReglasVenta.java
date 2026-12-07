package co.makuchi.movil.dominio;

import java.math.BigDecimal;

/** Reglas de la venta que la app valida antes de enviarla a la API (las mismas de la API y del front-end web). */
public final class ReglasVenta {

    private ReglasVenta() {
    }

    /** @return null si la cantidad es válida o el mensaje de error */
    public static String validarCantidad(BigDecimal cantidad, String unidadVenta) {
        if (cantidad == null || cantidad.signum() <= 0) {
            return "La cantidad debe ser mayor que cero.";
        }
        if ("UNIDAD".equals(unidadVenta) && cantidad.stripTrailingZeros().scale() > 0) {
            return "Este producto se vende por unidades enteras.";
        }
        if (cantidad.stripTrailingZeros().scale() > 3) {
            return "La cantidad admite hasta 3 decimales.";
        }
        return null;
    }

    /** @return null si el pago está completo o el mensaje que indica qué corregir */
    public static String validarPago(BigDecimal total, Pago pago, boolean hayProductos) {
        if (!hayProductos) {
            return "Agregue productos a la venta.";
        }
        BigDecimal pagado = pago.pagado();
        if (pagado.compareTo(total) < 0) {
            return "Falta por pagar " + Formato.pesos(total.subtract(pagado)) + ".";
        }
        if (pagado.compareTo(total) > 0) {
            return "Los pagos superan el total en " + Formato.pesos(pagado.subtract(total)) + ".";
        }
        if (pago.efectivo.signum() > 0 && pago.recibido.compareTo(pago.efectivo) < 0) {
            return "El efectivo recibido es menor que el valor en efectivo.";
        }
        if ((pago.nequi.signum() > 0 || pago.daviplata.signum() > 0) && pago.comprobante.isEmpty()) {
            return "Escriba el número de comprobante de Nequi o Daviplata.";
        }
        return null;
    }
}
