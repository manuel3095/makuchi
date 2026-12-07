package co.makuchi.api.model;

/** Estado de un fiado; PENDIENTE cuando supera el cupo y espera autorización. */
public enum EstadoFiado {
    PENDIENTE, VIGENTE, RECHAZADO, ANULADO
}
