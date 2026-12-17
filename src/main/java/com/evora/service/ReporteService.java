package com.evora.service;

import com.evora.domain.EstadoReservacion;
import com.evora.repository.PagoRepository;
import com.evora.repository.ReservacionRepository;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Datos del panel de reportes: reservaciones por estado/mes e ingresos por mes. */
@Service
@RequiredArgsConstructor
public class ReporteService {

    private static final Collection<EstadoReservacion> VIGENTES
            = List.of(EstadoReservacion.CONFIRMADA, EstadoReservacion.COMPLETADA);

    private final ReservacionRepository reservacionRepository;
    private final PagoRepository pagoRepository;

    @Transactional(readOnly = true)
    public Map<EstadoReservacion, Long> reservacionesPorEstado() {
        Map<EstadoReservacion, Long> mapa = new EnumMap<>(EstadoReservacion.class);
        for (EstadoReservacion e : EstadoReservacion.values()) {
            mapa.put(e, 0L);
        }
        for (Object[] fila : reservacionRepository.contarPorEstado()) {
            mapa.put((EstadoReservacion) fila[0], (Long) fila[1]);
        }
        return mapa;
    }

    /** 12 valores (enero a diciembre) con la cantidad de eventos confirmados o completados. */
    @Transactional(readOnly = true)
    public List<Long> eventosPorMes(int anio) {
        List<Long> meses = new ArrayList<>(java.util.Collections.nCopies(12, 0L));
        for (Object[] fila : reservacionRepository.contarPorMes(anio, VIGENTES)) {
            meses.set(((Number) fila[0]).intValue() - 1, ((Number) fila[1]).longValue());
        }
        return meses;
    }

    /** 12 valores (enero a diciembre) con los pagos recibidos. */
    @Transactional(readOnly = true)
    public List<BigDecimal> ingresosPorMes(int anio) {
        List<BigDecimal> meses = new ArrayList<>(java.util.Collections.nCopies(12, BigDecimal.ZERO));
        for (Object[] fila : pagoRepository.ingresosPorMes(anio)) {
            meses.set(((Number) fila[0]).intValue() - 1, (BigDecimal) fila[1]);
        }
        return meses;
    }

    /** Total de eventos confirmados o completados. */
    @Transactional(readOnly = true)
    public BigDecimal totalContratado() {
        return reservacionRepository.sumarTotal(VIGENTES);
    }

    @Transactional(readOnly = true)
    public BigDecimal totalCobrado() {
        return pagoRepository.sumarPagosDeReservaciones(VIGENTES);
    }
}
