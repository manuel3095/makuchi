package co.makuchi.movil.ui;

/** Fila de una lista: título, detalle, valor a la derecha y el objeto que representa. */
public class Fila {

    public final String titulo;
    public final String detalle;
    public final String valor;
    public final boolean alerta;
    public final Object dato;

    public Fila(String titulo, String detalle, String valor, boolean alerta, Object dato) {
        this.titulo = titulo;
        this.detalle = detalle;
        this.valor = valor;
        this.alerta = alerta;
        this.dato = dato;
    }
}
