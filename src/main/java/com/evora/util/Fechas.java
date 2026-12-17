package com.evora.util;

import java.time.LocalDate;
import java.time.ZoneId;

/** Utilidades de fecha con la zona horaria del salon (Costa Rica). */
public final class Fechas {

    public static final ZoneId ZONA = ZoneId.of("America/Costa_Rica");

    private Fechas() {
    }

    public static LocalDate hoy() {
        return LocalDate.now(ZONA);
    }
}
