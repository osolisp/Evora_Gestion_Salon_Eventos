package com.evora.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Collectors;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "paquete")
public class Paquete implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_paquete")
    private Integer idPaquete;

    @Column(unique = true, nullable = false, length = 80)
    @NotBlank
    @Size(max = 80)
    private String nombre;

    @Column(columnDefinition = "TEXT")
    private String descripcion;

    @Column(precision = 12, scale = 2, nullable = false)
    @NotNull
    @DecimalMin(value = "0.00", inclusive = true)
    private BigDecimal precio;

    @Column(length = 1024)
    @Size(max = 1024)
    private String rutaImagen;

    @Column(nullable = false)
    private boolean activo;

    /** Servicios incluidos en el paquete. */
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "paquete_servicio",
            joinColumns = @JoinColumn(name = "id_paquete"),
            inverseJoinColumns = @JoinColumn(name = "id_servicio"))
    private Set<Servicio> servicios = new HashSet<>();

    /** Ids de los servicios separados por coma (para las vistas y el JavaScript). */
    public String getIdsServiciosCsv() {
        return servicios.stream().map(s -> String.valueOf(s.getIdServicio())).collect(Collectors.joining(","));
    }
}
