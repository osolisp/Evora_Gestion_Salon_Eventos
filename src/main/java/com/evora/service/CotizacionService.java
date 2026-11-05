package com.evora.service;

import com.evora.domain.Cotizacion;
import com.evora.domain.EstadoCotizacion;
import com.evora.domain.Paquete;
import com.evora.domain.Servicio;
import com.evora.domain.Usuario;
import com.evora.dto.EventoForm;
import com.evora.repository.CotizacionRepository;
import com.evora.repository.UsuarioRepository;
import com.evora.util.EvoraException;
import java.math.BigDecimal;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class CotizacionService {

    private final CotizacionRepository cotizacionRepository;
    private final UsuarioRepository usuarioRepository;
    private final ReservacionService reservacionService;
    private final PrecioService precioService;

    /** HU06: registra la solicitud de cotizacion con un precio estimado. */
    @Transactional
    public Cotizacion solicitar(String correo, EventoForm form) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new EvoraException("usuario.error01"));
        reservacionService.validarEvento(form, false);
        Paquete paquete = reservacionService.resolverPaquete(form.getIdPaquete());
        Set<Servicio> extras = reservacionService.resolverExtras(form.getIdServicios(), paquete);

        Cotizacion c = new Cotizacion();
        c.setUsuario(usuario);
        c.setPaquete(paquete);
        c.setFechaEvento(form.getFechaEvento());
        c.setTipoEvento(form.getTipoEvento());
        c.setCantidadInvitados(form.getCantidadInvitados());
        c.setObservaciones(form.getObservaciones() == null || form.getObservaciones().isBlank()
                ? null : form.getObservaciones().trim());
        c.setServicios(extras);
        c.setPrecio(precioService.calcular(paquete, extras));
        c.setEstado(EstadoCotizacion.PENDIENTE);
        return cotizacionRepository.saveAndFlush(c);
    }

    /** HU07: cotizaciones del cliente. */
    @Transactional(readOnly = true)
    public List<Cotizacion> getCotizacionesDeUsuario(String correo) {
        Usuario usuario = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new EvoraException("usuario.error01"));
        return cotizacionRepository.findByUsuario(usuario.getIdUsuario());
    }

    /** Todas las cotizaciones (personal del salon). */
    @Transactional(readOnly = true)
    public List<Cotizacion> getCotizaciones() {
        return cotizacionRepository.findAllByOrderByIdCotizacionDesc();
    }

    /** El encargado responde la cotizacion con el precio final y un mensaje. */
    @Transactional
    public void responder(Integer idCotizacion, BigDecimal precio, String respuesta) {
        Cotizacion c = cotizacionRepository.findById(idCotizacion)
                .orElseThrow(() -> new EvoraException("cotizacion.error01"));
        if (precio == null || precio.signum() < 0) {
            throw new EvoraException("cotizacion.error02");
        }
        c.setPrecio(precio);
        c.setRespuesta(respuesta == null || respuesta.isBlank() ? null : respuesta.trim());
        c.setEstado(EstadoCotizacion.RESPONDIDA);
        cotizacionRepository.saveAndFlush(c);
    }
}
