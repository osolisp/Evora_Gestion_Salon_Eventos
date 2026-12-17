package com.evora.controller;

import com.evora.domain.Reservacion;
import com.evora.service.PagoService;
import com.evora.service.ReservacionService;
import com.evora.util.Fechas;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

/**
 * Consultas de reservaciones por rango de fechas, resueltas de tres formas distintas
 * (consulta derivada, JPQL y SQL nativo) tal como se vio en clases. Solo personal.
 */
@Controller
@RequiredArgsConstructor
@RequestMapping("/reservacion/consultas")
public class ConsultaController {

    private final ReservacionService reservacionService;
    private final PagoService pagoService;

    @GetMapping
    public String inicio(Model model) {
        LocalDate hoy = Fechas.hoy();
        model.addAttribute("fechaInicio", hoy.withDayOfMonth(1));
        model.addAttribute("fechaFin", hoy.withDayOfMonth(hoy.lengthOfMonth()));
        return "reservacion/consultas";
    }

    @PostMapping("/derivada")
    public String derivada(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin, Model model) {
        return resultado(model, fechaInicio, fechaFin, "derivada",
                reservacionService.consultaDerivada(fechaInicio, fechaFin));
    }

    @PostMapping("/jpql")
    public String jpql(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin, Model model) {
        return resultado(model, fechaInicio, fechaFin, "jpql",
                reservacionService.consultaJPQL(fechaInicio, fechaFin));
    }

    @PostMapping("/sql")
    public String sql(@RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaInicio,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate fechaFin, Model model) {
        return resultado(model, fechaInicio, fechaFin, "sql",
                reservacionService.consultaSQL(fechaInicio, fechaFin));
    }

    private String resultado(Model model, LocalDate inicio, LocalDate fin, String tipo, List<Reservacion> lista) {
        model.addAttribute("fechaInicio", inicio);
        model.addAttribute("fechaFin", fin);
        model.addAttribute("tipoConsulta", tipo);
        model.addAttribute("reservaciones", lista);
        model.addAttribute("resumenes", pagoService.resumenes(lista));
        return "reservacion/consultas";
    }
}
