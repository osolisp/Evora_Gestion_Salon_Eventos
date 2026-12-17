package com.evora;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.evora.domain.EstadoReservacion;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Pruebas de las reglas de transicion de estados de una reservacion. */
class EstadoReservacionTest {

    @Test
    void pendientePuedeConfirmarseOCancelarse() {
        assertEquals(List.of(EstadoReservacion.CONFIRMADA, EstadoReservacion.CANCELADA),
                EstadoReservacion.PENDIENTE.siguientes());
    }

    @Test
    void confirmadaPuedeCompletarseOCancelarse() {
        assertEquals(List.of(EstadoReservacion.COMPLETADA, EstadoReservacion.CANCELADA),
                EstadoReservacion.CONFIRMADA.siguientes());
    }

    @Test
    void completadaYCanceladaSonEstadosFinales() {
        assertTrue(EstadoReservacion.COMPLETADA.siguientes().isEmpty());
        assertTrue(EstadoReservacion.CANCELADA.siguientes().isEmpty());
    }

    @Test
    void cancelarLiberaLaFecha() {
        assertFalse(EstadoReservacion.queOcupanFecha().contains(EstadoReservacion.CANCELADA));
        assertTrue(EstadoReservacion.queOcupanFecha().contains(EstadoReservacion.PENDIENTE));
    }
}
