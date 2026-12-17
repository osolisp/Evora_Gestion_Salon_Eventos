package com.evora.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "cotizacion")
public class Cotizacion implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_cotizacion")
    private Integer idCotizacion;

    @ManyToOne(fetch = FetchType.EAGER, optional = false)
    @JoinColumn(name = "id_usuario")
    private Usuario usuario;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_paquete")
    private Paquete paquete;

    @Column(name = "fecha_evento", nullable = false)
    private LocalDate fechaEvento;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_evento", nullable = false, length = 20)
    private TipoEvento tipoEvento;

    @Column(name = "cantidad_invitados", nullable = false)
    private Integer cantidadInvitados;

    @Column(columnDefinition = "TEXT")
    private String observaciones;

    /**Precio estimado al solicitar, el encargado puede ajustarlo al responder.*/
    @Column(precision = 12, scale = 2, nullable = false)
    private BigDecimal precio;
    
    @Column(columnDefinition = "TEXT")
    private String respuesta;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 15)
    private EstadoCotizacion estado;
    
    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "cotizacion_servicio",
            joinColumns= @JoinColumn(name ="id_cotizacion"),
            inverseJoinColumns= @JoinColumn(name = "id_servicio"))
    private Set <Servicio> servicios = new HashSet <>();
}
