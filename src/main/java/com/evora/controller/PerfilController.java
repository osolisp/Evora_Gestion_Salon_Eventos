package com.evora.controller;

import com.evora.service.UsuarioService;
import com.evora.util.EvoraException;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** Perfil del usuario autenticado: datos personales, foto y cambio de contrasena. */
@Controller
@RequiredArgsConstructor
@RequestMapping("/perfil")
public class PerfilController {

    private final UsuarioService usuarioService;
    private final MessageSource messageSource;

    private String msg(String clave, Object... args) {
        return messageSource.getMessage(clave, args, LocaleContextHolder.getLocale());
    }

    @GetMapping
    public String perfil(Authentication auth, Model model) {
        model.addAttribute("usuario", usuarioService.getPorCorreo(auth.getName()));
        return "perfil/perfil";
    }

    @PostMapping("/guardar")
    public String guardar(@RequestParam String nombre, @RequestParam String apellidos,
            @RequestParam(required = false) String telefono,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            Authentication auth, HttpSession session, RedirectAttributes redirectAttributes) {
        try {
            String foto = usuarioService.actualizarPerfil(auth.getName(), nombre, apellidos, telefono, imagenFile);
            session.setAttribute("imagenUsuario", foto);
            redirectAttributes.addFlashAttribute("todoOk", msg("mensaje.actualizado"));
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
        }
        return "redirect:/perfil";
    }

    @PostMapping("/clave")
    public String clave(@RequestParam String actual, @RequestParam String nueva,
            @RequestParam String confirmar, Authentication auth, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.cambiarClave(auth.getName(), actual, nueva, confirmar);
            redirectAttributes.addFlashAttribute("todoOk", msg("registro.clave.cambiada"));
        } catch (EvoraException e) {
            redirectAttributes.addFlashAttribute("error", msg(e.getClave(), e.getArgs()));
        }
        return "redirect:/perfil";
    }
}
