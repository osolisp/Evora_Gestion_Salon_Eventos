package com.evora.controller;

import com.evora.domain.Constante;
import com.evora.service.ConstanteService;
import com.evora.util.EvoraException;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Mantenimiento de las constantes del sistema: datos del salon, capacidad, precio base (ADMIN). */
@Controller
@RequiredArgsConstructor
@RequestMapping("/constante")
public class ConstanteController {

    private final ConstanteService constanteService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var lista = constanteService.getConstantes();
        model.addAttribute("constantes", lista);
        model.addAttribute("totalConstantes", lista.size());
        return "constante/listado";
    }

    @PostMapping("/guardar")
    public String guardar(Constante constante, RedirectAttributes redirectAttributes) {
        try {
            constanteService.save(constante);
            redirectAttributes.addFlashAttribute("todoOk",
                    messageSource.getMessage("mensaje.actualizado", null, LocaleContextHolder.getLocale()));
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error",
                    messageSource.getMessage(e.getClave(), e.getArgs(), LocaleContextHolder.getLocale()));
        }
        return "redirect:/constante/listado";
    }
}
