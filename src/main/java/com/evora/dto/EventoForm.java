package com.evora.dto;

import com.evora.domain.TipoEvento;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario de solicitud de cotizacion (HU06) y de reservacion (HU08). */
@Getter
@Setter
public class EventoForm {

    @NotNull
    @org.springframework.format.annotation.DateTimeFormat(iso = org.springframework.format.annotation.DateTimeFormat.ISO.DATE)
    private LocalDate fechaEvento;

    @NotNull
    private TipoEvento tipoEvento;

    @NotNull
    @Min(1)
    private Integer cantidadInvitados;

    @org.springframework.format.annotation.DateTimeFormat(pattern = "HH:mm")
    private LocalTime horaInicio;

    @org.springframework.format.annotation.DateTimeFormat(pattern = "HH:mm")
    private LocalTime horaFin;

    private Integer idPaquete;

    private List<Integer> idServicios;

    @Size(max = 2000)
    private String observaciones;
}
