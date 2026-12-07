package co.makuchi.movil.dominio;

import java.math.BigDecimal;

/** Valores digitados en la sección de pago de la venta. */
public class Pago {

    public final BigDecimal efectivo;
    public final BigDecimal recibido;
    public final BigDecimal nequi;
    public final BigDecimal daviplata;
    public final String comprobante;

    public Pago(BigDecimal efectivo, BigDecimal recibido, BigDecimal nequi, BigDecimal daviplata, String comprobante) {
        this.efectivo = efectivo;
        this.recibido = recibido;
        this.nequi = nequi;
        this.daviplata = daviplata;
        this.comprobante = comprobante == null ? "" : comprobante.trim();
    }

    public BigDecimal pagado() {
        return efectivo.add(nequi).add(daviplata);
    }

    /** @return vuelto del efectivo, nunca negativo */
    public BigDecimal vuelto() {
        BigDecimal v = recibido.subtract(efectivo);
        return v.signum() > 0 && efectivo.signum() > 0 ? v : BigDecimal.ZERO;
    }
}
