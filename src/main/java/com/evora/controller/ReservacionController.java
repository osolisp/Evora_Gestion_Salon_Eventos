package com.evora.controller;

import com.evora.domain.EstadoReservacion;
import com.evora.domain.MetodoPago;
import com.evora.domain.Reservacion;
import com.evora.domain.TipoEvento;
import com.evora.dto.EventoForm;
import com.evora.service.CalendarioService;
import com.evora.service.ComprobanteService;
import com.evora.service.ConstanteService;
import com.evora.service.PagoService;
import com.evora.service.PaqueteService;
import com.evora.service.ReservacionService;
import com.evora.service.ServicioService;
import com.evora.util.EvoraException;
import com.evora.util.Seguridad;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Reservaciones: solicitud y seguimiento del cliente, y gestion del personal. */
@Controller
@RequiredArgsConstructor
@RequestMapping("/reservacion")
public class ReservacionController {

    private final ReservacionService reservacionService;
    private final PagoService pagoService;
    private final PaqueteService paqueteService;
    private final ServicioService servicioService;
    private final ConstanteService constanteService;
    private final CalendarioService calendarioService;
    private final ComprobanteService comprobanteService;
    private final MessageSource messageSource;

    private String msg(String clave, Object... args) {
        return messageSource.getMessage(clave, args, LocaleContextHolder.getLocale());
    }

    // ===================== CLIENTE =====================

    //HU08: formulario para solicitar una fecha disponible
    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha, Model model) {
        model.addAttribute("fecha", fecha);
        if (fecha != null) {
            model.addAttribute("fechaDisponible", reservacionService.estaDisponible(fecha));
        }
        model.addAttribute("paquetes", paqueteService.getPaquetes(true));
        model.addAttribute("servicios", servicioService.getServicios(true));
        model.addAttribute("tipos", TipoEvento.values());
        model.addAttribute("capacidad", constanteService.getEntero("salon.capacidad", 300));
        model.addAttribute("precioBase", constanteService.getDecimal("salon.precio_base", BigDecimal.ZERO));
        return "reservacion/nueva";
    }

    @PostMapping("/solicitar")
    public String solicitar(@Valid EventoForm form, BindingResult bindingResult,
            Authentication auth, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", msg("evento.error.datos"));
            return "redirect:/reservacion/nueva";
        }
        try {
            Reservacion r = reservacionService.solicitar(auth.getName(), form);
            redirectAttributes.addFlashAttribute("todoOk", msg("reservacion.ok"));
            return "redirect:/reservacion/detalle/" + r.getIdReservacion();
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
            return "redirect:/reservacion/nueva?fecha=" + form.getFechaEvento();
        }
    }

    //HU09: mis reservaciones con su estado
    @GetMapping("/mis")
    public String mis(Authentication auth, Model model) {
        var reservaciones = reservacionService.getReservacionesDeUsuario(auth.getName());
        model.addAttribute("reservaciones", reservaciones);
        model.addAttribute("resumenes", pagoService.resumenes(reservaciones));
        return "reservacion/mis";
    }

    //HU12: cancelar una reservacion propia
    @PostMapping("/cancelar")
    public String cancelar(@RequestParam Integer idReservacion, Authentication auth,
            RedirectAttributes redirectAttributes) {
        try {
            reservacionService.cancelarPorCliente(idReservacion, auth.getName());
            redirectAttributes.addFlashAttribute("todoOk", msg("reservacion.cancelada"));
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
        }
        return "redirect:/reservacion/mis";
    }

    // ===================== CLIENTE Y PERSONAL =====================

    //HU10 y HU11: detalle del evento, servicios, pagos y saldo; el personal ve ademas al cliente (HU17)
    @GetMapping("/detalle/{id}")
    public String detalle(@PathVariable Integer id, Authentication auth, Model model,
            RedirectAttributes redirectAttributes) {
        boolean personal = Seguridad.esPersonal(auth);
        try {
            Reservacion r = reservacionService.obtener(id, auth.getName(), personal);
            model.addAttribute("reservacion", r);
            model.addAttribute("serviciosContratados", reservacionService.serviciosContratados(r));
            model.addAttribute("pagos", pagoService.getPagos(id));
            model.addAttribute("resumen", pagoService.resumen(r));
            model.addAttribute("puedeCancelar", !personal && reservacionService.puedeCancelar(r));
            model.addAttribute("estadosPermitidos", reservacionService.estadosPermitidos(r));
            model.addAttribute("editable", r.getEstado() == EstadoReservacion.PENDIENTE
                    || r.getEstado() == EstadoReservacion.CONFIRMADA);
            model.addAttribute("tipos", TipoEvento.values());
            model.addAttribute("metodos", MetodoPago.values());
            model.addAttribute("capacidad", constanteService.getEntero("salon.capacidad", 300));
            return "reservacion/detalle";
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
            return personal ? "redirect:/reservacion/listado" : "redirect:/reservacion/mis";
        }
    }

    //Comprobante en PDF de la reservacion (OpenPDF)
    @GetMapping("/comprobante/{id}")
    public ResponseEntity<byte[]> comprobante(@PathVariable Integer id, Authentication auth) {
        Reservacion r;
        try {
            r = reservacionService.obtener(id, auth.getName(), Seguridad.esPersonal(auth));
        } catch (EvoraException e) {
            return ResponseEntity.notFound().build();
        }
        byte[] pdf = comprobanteService.generar(r, reservacionService.serviciosContratados(r),
                pagoService.getPagos(id), pagoService.resumen(r), LocaleContextHolder.getLocale());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=comprobante-evora-" + id + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    // ===================== PERSONAL (ADMIN / ENCARGADO) =====================

    //HU13: calendario con las reservaciones y las fechas disponibles
    @GetMapping("/calendario")
    public String calendario(@RequestParam(required = false) String mes, Model model) {
        YearMonth ym = CalendarioVista.interpretarMes(mes, null);
        CalendarioVista.cargar(model, calendarioService, ym, true);
        return "reservacion/calendario";
    }

    @GetMapping("/listado")
    public String listado(@RequestParam(required = false) EstadoReservacion estado, Model model) {
        var reservaciones = reservacionService.getReservaciones(estado);
        model.addAttribute("reservaciones", reservaciones);
        model.addAttribute("resumenes", pagoService.resumenes(reservaciones));
        model.addAttribute("estadoFiltro", estado);
        model.addAttribute("estados", EstadoReservacion.values());
        model.addAttribute("totalReservaciones", reservaciones.size());
        return "reservacion/listado";
    }

    //HU14: confirmar una solicitud pendiente (desde el listado)
    @PostMapping("/confirmar")
    public String confirmar(@RequestParam Integer idReservacion, RedirectAttributes redirectAttributes) {
        try {
            reservacionService.cambiarEstado(idReservacion, EstadoReservacion.CONFIRMADA);
            redirectAttributes.addFlashAttribute("todoOk", msg("reservacion.confirmada"));
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
        }
        return "redirect:/reservacion/listado";
    }

    //HU18: cambiar el estado del evento (desde el detalle)
    @PostMapping("/estado")
    public String estado(@RequestParam Integer idReservacion, @RequestParam EstadoReservacion estado,
            RedirectAttributes redirectAttributes) {
        try {
            reservacionService.cambiarEstado(idReservacion, estado);
            redirectAttributes.addFlashAttribute("todoOk", msg("mensaje.actualizado"));
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
        }
        return "redirect:/reservacion/detalle/" + idReservacion;
    }

    //HU16: actualizar los detalles del evento
    @PostMapping("/actualizar")
    public String actualizar(@RequestParam Integer idReservacion, @RequestParam TipoEvento tipoEvento,
            @RequestParam Integer cantidadInvitados,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime horaInicio,
            @RequestParam @DateTimeFormat(pattern = "HH:mm") LocalTime horaFin,
            @RequestParam(required = false) String observaciones,
            RedirectAttributes redirectAttributes) {
        try {
            reservacionService.actualizarDetalles(idReservacion, tipoEvento, cantidadInvitados,
                    horaInicio, horaFin, observaciones);
            redirectAttributes.addFlashAttribute("todoOk", msg("mensaje.actualizado"));
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
        }
        return "redirect:/reservacion/detalle/" + idReservacion;
    }
}
