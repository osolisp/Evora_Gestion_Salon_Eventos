package com.evora.controller;

import com.evora.domain.TipoEvento;
import com.evora.dto.EventoForm;
import com.evora.service.ConstanteService;
import com.evora.service.CotizacionService;
import com.evora.service.PaqueteService;
import com.evora.service.ServicioService;
import com.evora.util.EvoraException;
import com.evora.util.Fechas;
import jakarta.validation.Valid;
import java.math.BigDecimal;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Cotizaciones: solicitud (HU06) y consulta (HU07) del cliente; respuesta del personal. */
@Controller
@RequiredArgsConstructor
@RequestMapping("/cotizacion")
public class CotizacionController {

    private final CotizacionService cotizacionService;
    private final PaqueteService paqueteService;
    private final ServicioService servicioService;
    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    private String msg(String clave, Object... args) {
        return messageSource.getMessage(clave, args, LocaleContextHolder.getLocale());
    }

    //HU06: formulario de solicitud
    @GetMapping("/nueva")
    public String nueva(@RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) java.time.LocalDate fecha, Model model) {
        model.addAttribute("fecha", fecha);
        model.addAttribute("paquetes", paqueteService.getPaquetes(true));
        model.addAttribute("servicios", servicioService.getServicios(true));
        model.addAttribute("tipos", TipoEvento.values());
        model.addAttribute("capacidad", constanteService.getEntero("salon.capacidad", 300));
        model.addAttribute("precioBase", constanteService.getDecimal("salon.precio_base", BigDecimal.ZERO));
        return "cotizacion/nueva";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid EventoForm form, BindingResult bindingResult,
            Authentication auth, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            redirectAttributes.addFlashAttribute("error", msg("evento.error.datos"));
            return "redirect:/cotizacion/nueva";
        }
        try {
            cotizacionService.solicitar(auth.getName(), form);
            redirectAttributes.addFlashAttribute("todoOk", msg("cotizacion.ok"));
            return "redirect:/cotizacion/mis";
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
            return "redirect:/cotizacion/nueva";
        }
    }

    //HU07: mis cotizaciones
    @GetMapping("/mis")
    public String mis(Authentication auth, Model model) {
        var cotizaciones = cotizacionService.getCotizacionesDeUsuario(auth.getName());
        model.addAttribute("cotizaciones", cotizaciones);
        model.addAttribute("hoy", Fechas.hoy());
        return "cotizacion/mis";
    }

    //Personal: todas las cotizaciones
    @GetMapping("/listado")
    public String listado(Model model) {
        var cotizaciones = cotizacionService.getCotizaciones();
        model.addAttribute("cotizaciones", cotizaciones);
        model.addAttribute("totalCotizaciones", cotizaciones.size());
        return "cotizacion/listado";
    }

    @PostMapping("/responder")
    public String responder(@RequestParam Integer idCotizacion, @RequestParam BigDecimal precio,
            @RequestParam(required = false) String respuesta, RedirectAttributes redirectAttributes) {
        try {
            cotizacionService.responder(idCotizacion, precio, respuesta);
            redirectAttributes.addFlashAttribute("todoOk", msg("mensaje.actualizado"));
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
        }
        return "redirect:/cotizacion/listado";
    }
}
