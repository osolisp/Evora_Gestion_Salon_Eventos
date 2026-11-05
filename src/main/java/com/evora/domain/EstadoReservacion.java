package com.evora.domain;

import java.util.List;

/** Estados de una reservacion/evento (HU09, HU14, HU18). */
public enum EstadoReservacion {
    PENDIENTE, CONFIRMADA, COMPLETADA, CANCELADA;

    /** Estados validos a los que se puede pasar desde el estado actual. */
    public List<EstadoReservacion> siguientes() {
        return switch (this) {
            case PENDIENTE -> List.of(CONFIRMADA, CANCELADA);
            case CONFIRMADA -> List.of(COMPLETADA, CANCELADA);
            case COMPLETADA, CANCELADA -> List.of();
        };
    }

    /** Estados que bloquean la fecha en el calendario. */
    public static List<EstadoReservacion> queOcupanFecha() {
        return List.of(PENDIENTE, CONFIRMADA, COMPLETADA);
    }
}
