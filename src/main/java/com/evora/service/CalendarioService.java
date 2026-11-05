package com.evora.service;

import com.evora.domain.EstadoReservacion;
import com.evora.domain.Reservacion;
import com.evora.dto.DiaCalendario;
import com.evora.repository.ReservacionRepository;
import com.evora.util.Fechas;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.temporal.TemporalAdjusters;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Construye la cuadricula mensual del calendario (HU02 publico, HU13 personal). */
@Service
@RequiredArgsConstructor
public class CalendarioService {

    private final ReservacionRepository reservacionRepository;

    /**
     * @param detallado true para el personal (incluye cliente y estado), false para el publico
     * @return lista de semanas (lunes a domingo), cada una con 7 dias
     */
    @Transactional(readOnly = true)
    public List<List<DiaCalendario>> construirMes(YearMonth mes, boolean detallado) {
        LocalDate hoy = Fechas.hoy();
        LocalDate inicio = mes.atDay(1).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        LocalDate fin = mes.atEndOfMonth().with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY));

        Map<LocalDate, Reservacion> ocupadas = new HashMap<>();
        for (Reservacion r : reservacionRepository.findByFechaEventoBetweenAndEstadoIn(
                inicio, fin, EstadoReservacion.queOcupanFecha())) {
            ocupadas.putIfAbsent(r.getFechaEvento(), r);
        }

        List<List<DiaCalendario>> semanas = new ArrayList<>();
        List<DiaCalendario> semana = new ArrayList<>();
        for (LocalDate d = inicio; !d.isAfter(fin); d = d.plusDays(1)) {
            Reservacion r = ocupadas.get(d);
            boolean ocupado = r != null;
            boolean pasado = !d.isAfter(hoy);
            boolean reservable = !pasado && !ocupado;
            semana.add(new DiaCalendario(
                    d,
                    YearMonth.from(d).equals(mes),
                    pasado,
                    ocupado,
                    reservable,
                    detallado && ocupado ? r.getIdReservacion() : null,
                    detallado && ocupado ? r.getEstado() : null,
                    detallado && ocupado ? r.getUsuario().getNombreCompleto() : null));
            if (semana.size() == 7) {
                semanas.add(semana);
                semana = new ArrayList<>();
            }
        }
        return semanas;
    }
}
