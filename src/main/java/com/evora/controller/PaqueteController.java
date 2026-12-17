package com.evora.controller;

import com.evora.domain.Paquete;
import com.evora.service.PaqueteService;
import com.evora.service.ServicioService;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import com.evora.util.EvoraException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

/** HU20: administracion de paquetes (solo ADMIN). */
@Controller
@RequiredArgsConstructor
@RequestMapping("/paquete")
public class PaqueteController {

    private final PaqueteService paqueteService;
    private final ServicioService servicioService;
    private final MessageSource messageSource;

    @GetMapping("/listado")
    public String listado(Model model) {
        var paquetes = paqueteService.getPaquetes(false);
        model.addAttribute("paquetes", paquetes);
        model.addAttribute("totalPaquetes", paquetes.size());
        model.addAttribute("servicios", servicioService.getServicios(false));
        return "paquete/listado";
    }

    @PostMapping("/guardar")
    public String guardar(@Valid Paquete paquete, BindingResult bindingResult,
            @RequestParam(value = "idServicios", required = false) List<Integer> idServicios,
            @RequestParam(value = "imagenFile", required = false) MultipartFile imagenFile,
            RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "mensaje.actualizado";
        if (bindingResult.hasErrors()) {
            titulo = "error";
            mensaje = "paquete.error04";
        } else {
            try {
                paqueteService.save(paquete, idServicios, imagenFile);
            } catch (DataIntegrityViolationException e) {
                titulo = "error";
                mensaje = "paquete.error05";
            } catch (EvoraException e) {
                titulo = "error";
                mensaje = e.getClave();
            }
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/paquete/listado";
    }

    @PostMapping("/eliminar")
    public String eliminar(@RequestParam Integer idPaquete, RedirectAttributes redirectAttributes) {
        String titulo = "todoOk";
        String mensaje = "mensaje.eliminado";
        try {
            paqueteService.delete(idPaquete);
        } catch (IllegalStateException e) {
            titulo = "error";
            mensaje = "paquete.error02";
        } catch (IllegalArgumentException e) {
            titulo = "error";
            mensaje = "paquete.error01";
        } catch (Exception e) {
            titulo = "error";
            mensaje = "paquete.error03";
        }
        redirectAttributes.addFlashAttribute(titulo,
                messageSource.getMessage(mensaje, null, LocaleContextHolder.getLocale()));
        return "redirect:/paquete/listado";
    }
}
