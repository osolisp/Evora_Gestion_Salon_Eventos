package com.evora.service;

import com.evora.domain.EstadoReservacion;
import com.evora.domain.MetodoPago;
import com.evora.domain.Pago;
import com.evora.domain.Reservacion;
import com.evora.dto.ResumenPago;
import com.evora.repository.PagoRepository;
import com.evora.repository.ReservacionRepository;
import com.evora.util.EvoraException;
import com.evora.util.Fechas;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class PagoService {

    private final PagoRepository pagoRepository;
    private final ReservacionRepository reservacionRepository;
    private final NotificacionService notificacionService;

    @Transactional(readOnly = true)
    public List<Pago> getPagos(Integer idReservacion) {
        return pagoRepository.findByIdReservacionOrderByFechaPagoDescIdPagoDesc(idReservacion);
    }

    /** HU10: costo total, pagado y saldo pendiente de una reservacion. */
    @Transactional(readOnly = true)
    public ResumenPago resumen(Reservacion r) {
        return resumenes(List.of(r)).get(r.getIdReservacion());
    }

    /** Resumen de pagos de varias reservaciones con una sola consulta. */
    @Transactional(readOnly = true)
    public Map<Integer, ResumenPago> resumenes(Collection<Reservacion> reservaciones) {
        Map<Integer, ResumenPago> mapa = new HashMap<>();
        if (reservaciones.isEmpty()) {
            return mapa;
        }
        List<Integer> ids = reservaciones.stream().map(Reservacion::getIdReservacion).toList();
        Map<Integer, BigDecimal> pagado = new HashMap<>();
        for (Object[] fila : pagoRepository.totalesPorReservacion(ids)) {
            pagado.put((Integer) fila[0], (BigDecimal) fila[1]);
        }
        for (Reservacion r : reservaciones) {
            BigDecimal p = pagado.getOrDefault(r.getIdReservacion(), BigDecimal.ZERO);
            mapa.put(r.getIdReservacion(), new ResumenPago(r.getTotal(), p, r.getTotal().subtract(p)));
        }
        return mapa;
    }

    /** HU15: registra un pago y con ello se actualiza el saldo pendiente. */
    @Transactional
    public void registrar(Integer idReservacion, BigDecimal monto, LocalDate fechaPago,
            MetodoPago metodo, String referencia) {
        Reservacion r = reservacionRepository.findById(idReservacion)
                .orElseThrow(() -> new EvoraException("reservacion.error.noExiste"));
        if (r.getEstado() == EstadoReservacion.CANCELADA) {
            throw new EvoraException("pago.error.cancelada");
        }
        if (monto == null || monto.signum() <= 0) {
            throw new EvoraException("pago.error.monto");
        }
        if (fechaPago == null || fechaPago.isAfter(Fechas.hoy())) {
            throw new EvoraException("pago.error.fecha");
        }
        ResumenPago resumen = resumen(r);
        if (monto.compareTo(resumen.getSaldo()) > 0) {
            throw new EvoraException("pago.error.excede", resumen.getSaldo().toPlainString());
        }
        Pago pago = new Pago();
        pago.setIdReservacion(idReservacion);
        pago.setMonto(monto);
        pago.setFechaPago(fechaPago);
        pago.setMetodo(metodo);
        pago.setReferencia(referencia == null || referencia.isBlank() ? null : referencia.trim());
        pagoRepository.saveAndFlush(pago);
        notificacionService.pagoRegistrado(r, monto, resumen.getSaldo().subtract(monto));
    }
}
