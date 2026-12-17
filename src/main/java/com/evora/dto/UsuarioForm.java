package com.evora.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

/** Datos del formulario de registro (HU04) y de la administracion de usuarios. */
@Getter
@Setter
public class UsuarioForm {

    private Integer idUsuario;

    @NotBlank
    @Size(max = 40)
    private String nombre;

    @NotBlank
    @Size(max = 60)
    private String apellidos;

    @NotBlank
    @Email
    @Size(max = 75)
    private String correo;

    @Size(max = 25)
    private String telefono;

    private String password;

    private String confirmarPassword;

    private String rol;

    private boolean activo = true;
}
