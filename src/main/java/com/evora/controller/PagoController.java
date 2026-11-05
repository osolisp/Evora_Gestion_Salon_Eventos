package com.evora.controller;

import com.evora.domain.MetodoPago;
import com.evora.service.PagoService;
import com.evora.util.EvoraException;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU15: registro de pagos por parte del personal. */
@Controller
@RequiredArgsConstructor
@RequestMapping("/pago")
public class PagoController {

    private final PagoService pagoService;
    private final MessageSource messageSource;

    @PostMapping("/guardar")
    public String guardar(@RequestParam Integer idReservacion, @RequestParam BigDecimal monto,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaPago,
            @RequestParam MetodoPago metodo, @RequestParam(required = false) String referencia,
            RedirectAttributes redirectAttributes) {
        try {
            pagoService.registrar(idReservacion, monto, fechaPago, metodo, referencia);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("pago.ok", null, LocaleContextHolder.getLocale()));
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage(e.getClave(), e.getArgs(), LocaleContextHolder.getLocale()));
        }
        return "redirect:/reservacion/detalle/" + idReservacion;
    }
}
