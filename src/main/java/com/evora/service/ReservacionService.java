package com.evora.service;

import com.evora.domain.EstadoReservacion;
import com.evora.domain.Paquete;
import com.evora.domain.Reservacion;
import com.evora.domain.Servicio;
import com.evora.domain.TipoEvento;
import com.evora.domain.Usuario;
import com.evora.dto.EventoForm;
import com.evora.repository.PaqueteRepository;
import com.evora.repository.ReservacionRepository;
import com.evora.repository.ServicioRepository;
import com.evora.repository.UsuarioRepository;
import com.evora.util.EvoraException;
import com.evora.util.Fechas;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ReservacionService {

    private final ReservacionRepository reservacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final PaqueteRepository paqueteRepository;
    private final ServicioRepository servicioRepository;
    private final PrecioService precioService;
    private final ConstanteService constanteService;
    private final NotificacionService notificacionService;

    /** HU02: una fecha esta disponible si es futura y no tiene una reservacion activa. */
    @Transactional(readOnly = true)
    public boolean estaDisponible(LocalDate fecha) {
        return fecha.isAfter(Fechas.hoy())
                && !reservacionRepository.existsByFechaEventoAndEstadoIn(fecha, EstadoReservacion.queOcupanFecha());
    }

    /** HU08: el cliente solicita una fecha disponible; queda en estado PENDIENTE. */
    @Transactional
    public Reservacion solicitar(String correo, EventoForm form) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new EvoraException("usuario.error01"));
        validarEvento(form, true);
        if (!estaDisponible(form.getFechaEvento())) {
            throw new EvoraException("reservacion.error.fechaOcupada");
        }
        Paquete paquete = resolverPaquete(form.getIdPaquete());
        Set<Servicio> extras = resolverExtras(form.getIdServicios(), paquete);

        Reservacion r = new Reservacion();
        r.setUsuario(usuario);
        r.setPaquete(paquete);
        r.setFechaEvento(form.getFechaEvento());
        r.setHoraInicio(form.getHoraInicio());
        r.setHoraFin(form.getHoraFin());
        r.setTipoEvento(form.getTipoEvento());
        r.setCantidadInvitados(form.getCantidadInvitados());
        r.setObservaciones(limpiar(form.getObservaciones()));
        r.setServicios(extras);
        r.setTotal(precioService.calcular(paquete, extras));
        r.setEstado(EstadoReservacion.PENDIENTE);
        try {
            return reservacionRepository.saveAndFlush(r);
        } catch (DataIntegrityViolationException e) {
            // La BD garantiza una sola reservacion activa por fecha (indice unico)
            throw new EvoraException("reservacion.error.fechaOcupada");
        }
    }

    @Transactional(readOnly = true)
    public List<Reservacion> getReservacionesDeUsuario(String correo) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new EvoraException("usuario.error01"));
        return reservacionRepository.findByUsuario(usuario.getIdUsuario());
    }

    @Transactional(readOnly = true)
    public List<Reservacion> getReservaciones(EstadoReservacion estado) {
        if (estado == null) {
            return reservacionRepository.findAllByOrderByFechaEventoDesc();
        }
        return reservacionRepository.findByEstadoOrderByFechaEventoDesc(estado);
    }

    /** Devuelve la reservacion si el usuario es personal o es el cliente duenio. */
    @Transactional(readOnly = true)
    public Reservacion obtener(Integer idReservacion, String correo, boolean personal) {
        Reservacion r = reservacionRepository.findById(idReservacion)
                .orElseThrow(() -> new EvoraException("reservacion.error.noExiste"));
        if (!personal && !r.getUsuario().getCorreo().equalsIgnoreCase(correo)) {
            throw new EvoraException("reservacion.error.noExiste");
        }
        return r;
    }

    /** Servicios contratados = los del paquete + los adicionales (HU11). */
    public List<Servicio> serviciosContratados(Reservacion r) {
        Set<Servicio> todos = new LinkedHashSet<>();
        if (r.getPaquete() != null) {
            todos.addAll(r.getPaquete().getServicios());
        }
        todos.addAll(r.getServicios());
        return new ArrayList<>(todos);
    }

    /** HU12: el cliente cancela una reservacion propia que aun no ha ocurrido. */
    @Transactional
    public void cancelarPorCliente(Integer idReservacion, String correo) {
        Reservacion r = obtener(idReservacion, correo, false);
        if (!puedeCancelar(r)) {
            throw new EvoraException("reservacion.error.noCancelable");
        }
        r.setEstado(EstadoReservacion.CANCELADA);
        reservacionRepository.saveAndFlush(r);
        notificacionService.cambioDeEstado(r);
    }

    public boolean puedeCancelar(Reservacion r) {
        return (r.getEstado() == EstadoReservacion.PENDIENTE || r.getEstado() == EstadoReservacion.CONFIRMADA)
                && r.getFechaEvento().isAfter(Fechas.hoy());
    }

    /** Estados a los que el personal puede cambiar la reservacion (HU14, HU18). */
    public List<EstadoReservacion> estadosPermitidos(Reservacion r) {
        List<EstadoReservacion> lista = new ArrayList<>();
        for (EstadoReservacion e : r.getEstado().siguientes()) {
            if (validarCambio(r, e)) {
                lista.add(e);
            }
        }
        return lista;
    }

    private boolean validarCambio(Reservacion r, EstadoReservacion nuevo) {
        LocalDate hoy = Fechas.hoy();
        return switch (nuevo) {
            case CONFIRMADA -> !r.getFechaEvento().isBefore(hoy);
            case COMPLETADA -> !r.getFechaEvento().isAfter(hoy);
            default -> true;
        };
    }

    /** HU14 y HU18: el personal cambia el estado del evento respetando las transiciones validas. */
    @Transactional
    public void cambiarEstado(Integer idReservacion, EstadoReservacion nuevo) {
        Reservacion r = reservacionRepository.findById(idReservacion)
                .orElseThrow(() -> new EvoraException("reservacion.error.noExiste"));
        if (!r.getEstado().siguientes().contains(nuevo)) {
            throw new EvoraException("reservacion.error.transicion");
        }
        if (!validarCambio(r, nuevo)) {
            throw new EvoraException(nuevo == EstadoReservacion.COMPLETADA
                    ? "reservacion.error.completarFuturo" : "reservacion.error.confirmarPasado");
        }
        r.setEstado(nuevo);
        try {
            reservacionRepository.saveAndFlush(r);
        } catch (DataIntegrityViolationException e) {
            throw new EvoraException("reservacion.error.fechaOcupada");
        }
        notificacionService.cambioDeEstado(r);
    }

    /** HU16: el encargado actualiza los datos permitidos del evento (no cambia fecha ni paquete). */
    @Transactional
    public void actualizarDetalles(Integer idReservacion, TipoEvento tipo, Integer invitados,
            LocalTime horaInicio, LocalTime horaFin, String observaciones) {
        Reservacion r = reservacionRepository.findById(idReservacion)
                .orElseThrow(() -> new EvoraException("reservacion.error.noExiste"));
        if (r.getEstado() == EstadoReservacion.CANCELADA || r.getEstado() == EstadoReservacion.COMPLETADA) {
            throw new EvoraException("reservacion.error.noEditable");
        }
        validarInvitados(invitados);
        validarHorario(horaInicio, horaFin);
        r.setTipoEvento(tipo);
        r.setCantidadInvitados(invitados);
        r.setHoraInicio(horaInicio);
        r.setHoraFin(horaFin);
        r.setObservaciones(limpiar(observaciones));
        reservacionRepository.saveAndFlush(r);
    }

    // ----- Consultas por rango de fechas (derivada, JPQL y SQL nativo, como en clases) -----

    @Transactional(readOnly = true)
    public List<Reservacion> consultaDerivada(LocalDate inicio, LocalDate fin) {
        return reservacionRepository.findByFechaEventoBetweenOrderByFechaEventoAsc(inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<Reservacion> consultaJPQL(LocalDate inicio, LocalDate fin) {
        return reservacionRepository.consultaJPQL(inicio, fin);
    }

    @Transactional(readOnly = true)
    public List<Reservacion> consultaSQL(LocalDate inicio, LocalDate fin) {
        return reservacionRepository.consultaSQL(inicio, fin);
    }

    // ----- Validaciones compartidas con las cotizaciones -----

    public void validarEvento(EventoForm form, boolean requiereHorario) {
        if (form.getFechaEvento() == null || !form.getFechaEvento().isAfter(Fechas.hoy())) {
            throw new EvoraException("evento.error.fechaPasada");
        }
        validarInvitados(form.getCantidadInvitados());
        if (requiereHorario) {
            validarHorario(form.getHoraInicio(), form.getHoraFin());
        }
    }

    private void validarInvitados(Integer invitados) {
        int capacidad = constanteService.getEntero("salon.capacidad", 300);
        if (invitados == null || invitados < 1 || invitados > capacidad) {
            throw new EvoraException("evento.error.capacidad", capacidad);
        }
    }

    private void validarHorario(LocalTime inicio, LocalTime fin) {
        if (inicio == null || fin == null || !fin.isAfter(inicio)) {
            throw new EvoraException("evento.error.horario");
        }
    }

    public Paquete resolverPaquete(Integer idPaquete) {
        if (idPaquete == null) {
            return null;
        }
        Paquete p = paqueteRepository.findById(idPaquete)
                .orElseThrow(() -> new EvoraException("evento.error.paquete"));
        if (!p.isActivo()) {
            throw new EvoraException("evento.error.paquete");
        }
        return p;
    }

    /** Servicios adicionales activos; se excluyen los que ya incluye el paquete para no cobrarlos dos veces. */
    public Set<Servicio> resolverExtras(List<Integer> idServicios, Paquete paquete) {
        Set<Servicio> extras = new HashSet<>();
        if (idServicios == null || idServicios.isEmpty()) {
            return extras;
        }
        for (Servicio s : servicioRepository.findAllById(idServicios)) {
            if (!s.isActivo()) {
                throw new EvoraException("evento.error.servicio", s.getNombre());
            }
            if (paquete == null || !paquete.getServicios().contains(s)) {
                extras.add(s);
            }
        }
        return extras;
    }

    private String limpiar(String texto) {
        return texto == null || texto.isBlank() ? null : texto.trim();
    }
}
