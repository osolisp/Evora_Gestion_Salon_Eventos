package com.evora.controller;

import com.evora.dto.UsuarioForm;
import com.evora.service.CorreoService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU04: registro de clientes, activacion por correo y recuperacion de contrasena. */
@Controller
@RequiredArgsConstructor
@RequestMapping("/registro")
public class RegistroController {

    private final UsuarioService usuarioService;
    private final CorreoService correoService;
    private final MessageSource messageSource;

    private String msg(String clave, Object... args) {
        return messageSource.getMessage(clave, args, LocaleContextHolder.getLocale());
    }

    private String salida(Model model, String titulo, String mensaje, boolean ok) {
        model.addAttribute("titulo", msg(titulo));
        model.addAttribute("mensaje", mensaje);
        model.addAttribute("exito", ok);
        return "registro/salida";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("usuarioForm", new UsuarioForm());
        return "registro/nuevo";
    }

    @PostMapping("/crear")
    public String crear(@Valid UsuarioForm usuarioForm, BindingResult bindingResult,
            Model model, RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("error", msg("usuario.error04"));
            return "registro/nuevo";
        }
        try {
            boolean requiereActivacion = usuarioService.registrarCliente(usuarioForm);
            if (requiereActivacion) {
                return salida(model, "registro.activar.titulo",
                        msg("registro.activacion.enviada", usuarioForm.getCorreo()), true);
            }
        } catch (EvoraException e) {
            model.addAttribute("error", msg(e.getClave(), e.getArgs()));
            return "registro/nuevo";
        }
        redirectAttributes.addFlashAttribute("todoOk", msg("registro.ok"));
        return "redirect:/login";
    }

    //Enlace que llega por correo
    @GetMapping("/activar/{token}")
    public String activar(@PathVariable String token, Model model) {
        try {
            usuarioService.activarCuenta(token);
            return salida(model, "registro.activar.titulo", msg("registro.activada"), true);
        } catch (EvoraException e) {
            return salida(model, "registro.activar.titulo", msg(e.getClave()), false);
        }
    }

    @GetMapping("/recordar")
    public String recordar(Model model) {
        model.addAttribute("correoHabilitado", correoService.isHabilitado());
        return "registro/recordar";
    }

    @PostMapping("/recordarUsuario")
    public String recordarUsuario(@RequestParam String correo, Model model) {
        usuarioService.solicitarRecuperacion(correo);
        //Siempre el mismo mensaje, para no revelar si el correo existe
        return salida(model, "registro.recordar.titulo", msg("registro.recordar.enviado"), true);
    }

    @GetMapping("/restablecer/{token}")
    public String restablecer(@PathVariable String token, Model model) {
        try {
            usuarioService.validarToken(token);
            model.addAttribute("token", token);
            return "registro/restablecer";
        } catch (EvoraException e) {
            return salida(model, "registro.recordar.titulo", msg(e.getClave()), false);
        }
    }

    @PostMapping("/restablecer")
    public String restablecerClave(@RequestParam String token, @RequestParam String password,
            @RequestParam String confirmarPassword, Model model, RedirectAttributes redirectAttributes) {
        try {
            usuarioService.restablecerClave(token, password, confirmarPassword);
            redirectAttributes.addFlashAttribute("todoOk", msg("registro.clave.cambiada"));
            return "redirect:/login";
        } catch (EvoraException e) {
            model.addAttribute("token", token);
            model.addAttribute("error", msg(e.getClave(), e.getArgs()));
            return "registro/restablecer";
        }
    }
}
