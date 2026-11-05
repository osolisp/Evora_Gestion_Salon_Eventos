package com.evora.controller;

import com.evora.service.CalendarioService;
import com.evora.util.Fechas;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.time.format.TextStyle;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.ui.Model;

/** Prepara los datos del calendario mensual para las vistas (publica y del personal). */
public final class CalendarioVista {

    private CalendarioVista() {
    }

    public static void cargar(Model model, CalendarioService calendarioService, YearMonth ym, boolean detallado) {
        Locale locale = LocaleContextHolder.getLocale();
        List<String> dias = Arrays.stream(DayOfWeek.values())
                .map(d -> d.getDisplayName(TextStyle.SHORT, locale)).toList();
        model.addAttribute("semanas", calendarioService.construirMes(ym, detallado));
        model.addAttribute("primerDiaMes", ym.atDay(1));
        model.addAttribute("mesAnterior", ym.minusMonths(1).toString());
        model.addAttribute("mesSiguiente", ym.plusMonths(1).toString());
        model.addAttribute("mesHoy", YearMonth.from(Fechas.hoy()).toString());
        model.addAttribute("diasSemana", dias);
    }

    /** Interpreta el parametro mes (yyyy-MM); si no es valido usa la fecha dada o el mes actual. */
    public static YearMonth interpretarMes(String mes, LocalDate fecha) {
        if (mes != null && !mes.isBlank()) {
            try {
                return YearMonth.parse(mes);
            } catch (DateTimeParseException e) {
                // se ignora y se usa el valor por defecto
            }
        }
        return fecha != null ? YearMonth.from(fecha) : YearMonth.from(Fechas.hoy());
    }
}
