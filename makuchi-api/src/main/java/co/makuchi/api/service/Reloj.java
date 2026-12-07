package co.makuchi.api.service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

/** Fecha y hora de la tienda (zona horaria de Colombia). */
public final class Reloj {

    public static final ZoneId ZONA = ZoneId.of("America/Bogota");

    private Reloj() {
    }

    /** @return fecha y hora actual en Riohacha, sin fracciones de segundo */
    public static LocalDateTime ahora() {
        return LocalDateTime.now(ZONA).truncatedTo(ChronoUnit.SECONDS);
    }

    /** @return inicio del día de hoy */
    public static LocalDateTime inicioDeHoy() {
        return LocalDate.now(ZONA).atStartOfDay();
    }

    /** @return último segundo del día de hoy */
    public static LocalDateTime finDeHoy() {
        return LocalDate.now(ZONA).atTime(23, 59, 59);
    }
}
