package com.evora.domain;

import jakarta.persistence.*;
import java.io.Serializable;
import lombok.Getter;
import lombok.Setter;

/**
 * Ruta del sitio y el rol que puede acceder a ella. Se lee de la base de datos al
 * arrancar para construir las reglas de seguridad (igual que en clases).
 * Una misma ruta puede tener varias filas (una por cada rol permitido).
 */
@Getter
@Setter
@Entity
@Table(name = "ruta")
public class Ruta implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_ruta")
    private Integer idRuta;

    @Column(nullable = false)
    private String ruta;

    @Column(name = "requiere_rol", nullable = false)
    private boolean requiereRol;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "id_rol")
    private Rol rol;
}
