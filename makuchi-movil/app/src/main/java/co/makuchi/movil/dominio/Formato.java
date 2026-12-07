package co.makuchi.movil.dominio;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/** Formatos de presentación usados en la app: pesos colombianos y cantidades. */
public final class Formato {

    private Formato() {
    }

    /** @return valor en pesos sin decimales, con punto de miles: $ 11.500 */
    public static String pesos(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        DecimalFormat formato = new DecimalFormat("#,##0", simbolos);
        String texto = formato.format(valor.abs().setScale(0, RoundingMode.HALF_UP));
        return (valor.signum() < 0 ? "− $ " : "$ ") + texto;
    }

    /** @return cantidad sin ceros sobrantes, con coma decimal y la unidad abreviada: 1,5 lb */
    public static String cantidad(BigDecimal cantidad, String unidad) {
        String numero = cantidad.stripTrailingZeros().toPlainString().replace('.', ',');
        switch (unidad == null ? "" : unidad) {
            case "KILOGRAMO": return numero + " kg";
            case "LIBRA": return numero + " lb";
            case "GRAMO": return numero + " g";
            default: return numero + " und";
        }
    }

    /** Convierte el texto de un campo numérico en BigDecimal; vacío o inválido devuelve cero. */
    public static BigDecimal numero(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return BigDecimal.ZERO;
        }
        try {
            return new BigDecimal(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            return BigDecimal.ZERO;
        }
    }
}
