package com.evora;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.evora.dto.DiaCalendario;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

/** Pruebas de la clase CSS que se asigna a cada dia del calendario. */
class DiaCalendarioTest {

    @Test
    void diaLibreFuturoEstaDisponible() {
        var dia = new DiaCalendario(LocalDate.now().plusDays(30), true, false, false, true, null, null, null);
        assertEquals("dia-disponible", dia.claseCss(false));
    }

    @Test
    void diaOcupadoSeMarcaComoOcupadoEnLaVistaPublica() {
        var dia = new DiaCalendario(LocalDate.now().plusDays(30), true, false, true, false, null, null, null);
        assertEquals("dia-ocupado", dia.claseCss(false));
    }

    @Test
    void diaDeOtroMesSeAtenua() {
        var dia = new DiaCalendario(LocalDate.now().plusDays(60), false, false, false, true, null, null, null);
        assertEquals("dia-otro-mes", dia.claseCss(false));
    }
}
