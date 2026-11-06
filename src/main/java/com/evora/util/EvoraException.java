package com.evora.util;

import lombok.Getter;

/**
 * Error de regla de negocio. Lleva la clave del mensaje (messages.properties)
 * para que el controlador lo muestre en el idioma del usuario.
 */
@Getter
public class EvoraException extends RuntimeException {

    private static final long serialVersionUID = 1L;
    private final String clave;
    private final transient Object[]args;
    
    public EvoraException(String clave, Object... args){
        super(clave);
        this.clave = clave;
        this.args = args;
    }
}

 
