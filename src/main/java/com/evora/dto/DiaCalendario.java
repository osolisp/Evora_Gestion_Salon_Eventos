package com.evora.dto;

import com.evora.domain.EstadoReservacion;
import com.evora.util.Fechas;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Un dia de la cuadricula del calendario. */
@Getter
@AllArgsConstructor
public class DiaCalendario {

    private final LocalDate fecha;
    /** true si el dia pertenece al mes que se muestra. */
    private final boolean delMes;
    /** true si el dia ya paso o es hoy (no se puede reservar). */
    private final boolean pasado;
    /** true si hay una reservacion activa ese dia. */
    private final boolean ocupado;
    /** true si un cliente puede solicitarlo (futuro y libre). */
    private final boolean reservable;
    /** Solo para el personal: datos de la reservacion. */
    private final Integer idReservacion;
    private final EstadoReservacion estado;
    private final String detalle;

    /** Clase CSS de la celda segun el estado del dia. */
    public String claseCss(boolean personal) {
        StringBuilder css = new StringBuilder();
        if (!delMes) {
            css.append("dia-otro-mes");
        } else if (ocupado) {
            css.append(personal && estado != null ? "dia-" + estado.name().toLowerCase() : "dia-ocupado");
        } else if (pasado) {
            css.append("dia-pasado");
        } else {
            css.append("dia-disponible");
        }
        if (delMes && fecha.equals(Fechas.hoy())) {
            css.append(" dia-hoy");
        }
        return css.toString();
    }
}
