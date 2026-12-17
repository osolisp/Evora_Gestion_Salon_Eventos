package com.evora.controller;

import com.evora.service.CalendarioService;
import com.evora.service.ConstanteService;
import com.evora.service.PaqueteService;
import com.evora.service.ReservacionService;
import com.evora.service.ServicioService;
import com.evora.util.Fechas;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Paginas publicas para el visitante: inicio, salon, paquetes y disponibilidad. */
@Controller
@RequiredArgsConstructor
public class PublicController {

    private final PaqueteService paqueteService;
    private final ServicioService servicioService;
    private final ConstanteService constanteService;
    private final CalendarioService calendarioService;
    private final ReservacionService reservacionService;

    @GetMapping({"/", "/index"})
    public String index(Model model) {
        var destacados = paqueteService.getPaquetes(true).stream().limit(3).toList();
        model.addAttribute("paquetes", destacados);
        model.addAttribute("salon", constanteService.getMapa("salon."));
        return "index";
    }

    //HU01: informacion del salon
    @GetMapping("/salon")
    public String salon(Model model) {
        model.addAttribute("salon", constanteService.getMapa("salon."));
        return "salon";
    }

    //HU03: paquetes y servicios con sus precios
    @GetMapping("/paquetes")
    public String paquetes(Model model) {
        model.addAttribute("paquetes", paqueteService.getPaquetes(true));
        model.addAttribute("servicios", servicioService.getServicios(true));
        model.addAttribute("precioBase", constanteService.getDecimal("salon.precio_base", BigDecimal.ZERO));
        return "paquetes";
    }

    //HU02: calendario publico y consulta de una fecha
    @GetMapping("/calendario")
    public String calendario(
            @RequestParam(required = false) String mes,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fecha,
            Model model) {
        YearMonth ym = CalendarioVista.interpretarMes(mes, fecha);
        if (fecha != null) {
            model.addAttribute("fechaConsultada", fecha);
            model.addAttribute("fechaDisponible", reservacionService.estaDisponible(fecha));
            model.addAttribute("fechaPasada", !fecha.isAfter(Fechas.hoy()));
        }
        CalendarioVista.cargar(model, calendarioService, ym, false);
        return "calendario/consulta";
    }
}
