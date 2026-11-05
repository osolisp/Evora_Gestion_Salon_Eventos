package com.evora.controller;

import com.evora.dto.UsuarioForm;
import com.evora.service.UsuarioService;
import com.evora.util.EvoraException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU04: registro de un nuevo cliente. */
@Controller
@RequiredArgsConstructor
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        return "registro/nuevo";
    }

    @PostMapping("/crear")
    public String crear(@Valid UsuarioForm usuarioForm, BindingResult bindingResult,
            Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", messageSource.getMessage("usuario.error04", null, LocaleContextHolder.getLocale()));
            return "registro/nuevo";
        }
        try {
            usuarioService.registrarCliente(usuarioForm);
        } catch (EvoraException e) {
            model.addAttribute("error", messageSource.getMessage(e.getClave(), e.getArgs(), LocaleContextHolder.getLocale()));
            return "registro/nuevo";
        }
        redirectAttributes.addFlashAttribute("todoOk",
                messageSource.getMessage("registro.ok", null, LocaleContextHolder.getLocale()));
        return "redirect:/login";
    }
}
