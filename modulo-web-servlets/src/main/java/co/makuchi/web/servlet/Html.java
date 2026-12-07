package co.makuchi.web.servlet;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

/** Utilidades para las vistas JSP: escapar texto y formatear pesos. */
public final class Html {

    private Html() {
    }

    /** Escapa los caracteres especiales para evitar inyección de HTML (XSS). */
    public static String e(Object valor) {
        if (valor == null) {
            return "";
        }
        return valor.toString().replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }

    /** Formatea un valor como pesos colombianos sin decimales: $ 150.000. */
    public static String pesos(BigDecimal valor) {
        if (valor == null) {
            return "";
        }
        NumberFormat formato = NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO"));
        return "$ " + formato.format(valor);
    }
}
