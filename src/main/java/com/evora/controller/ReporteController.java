package com.evora.controller;

import com.evora.domain.EstadoReservacion;
import com.evora.service.ReporteService;
import com.evora.util.Fechas;
import java.math.BigDecimal;
import java.time.Month;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import lombok.RequiredArgsConstructor;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/** Panel de reportes con graficos (Chart.js) para el personal del salon. */
@Controller
@RequiredArgsConstructor
@RequestMapping("/reportes")
public class ReporteController {

    private final ReporteService reporteService;

    @GetMapping
    public String panel(@RequestParam(required = false) Integer anio, Model model) {
        int actual = Fechas.hoy().getYear();
        int anioConsulta = anio == null || anio < 2000 || anio > 2100 ? actual : anio;
        Locale locale = LocaleContextHolder.getLocale();

        List<String> meses = new ArrayList<>();
        for (Month m : Month.values()) {
            meses.add(m.getDisplayName(TextStyle.SHORT, locale));
        }
        var porEstado = reporteService.reservacionesPorEstado();
        List<String> estados = new ArrayList<>();
        List<Long> cantidades = new ArrayList<>();
        for (EstadoReservacion e : EstadoReservacion.values()) {
            estados.add(e.name());
            cantidades.add(porEstado.get(e));
        }
        BigDecimal contratado = reporteService.totalContratado();
        BigDecimal cobrado = reporteService.totalCobrado();
        List<Long> eventos = reporteService.eventosPorMes(anioConsulta);
        List<BigDecimal> ingresos = reporteService.ingresosPorMes(anioConsulta);

        model.addAttribute("anio", anioConsulta);
        model.addAttribute("meses", meses);
        model.addAttribute("eventosPorMes", eventos);
        model.addAttribute("ingresosPorMes", ingresos);
        model.addAttribute("estadosClaves", estados);
        model.addAttribute("estadosCantidad", cantidades);
        model.addAttribute("porEstado", porEstado);
        model.addAttribute("totalContratado", contratado);
        model.addAttribute("totalCobrado", cobrado);
        model.addAttribute("porCobrar", contratado.subtract(cobrado));
        model.addAttribute("totalIngresosAnio", ingresos.stream().reduce(BigDecimal.ZERO, BigDecimal::add));
        return "reportes/panel";
    }
}
