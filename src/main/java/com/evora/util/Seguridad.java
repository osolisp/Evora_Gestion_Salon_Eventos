package com.evora.util;

import org.springframework.security.core.Authentication;

/** Utilidades para consultar el rol del usuario autenticado. */
public final class Seguridad {

    private Seguridad() {
    }

    /** Devuelve true si el usuario es administrador o encargado de eventos. */
    public static boolean esPersonal(Authentication auth) {
        if (auth == null) {
            return false;
        }
        return auth.getAuthorities().stream().anyMatch(a
                -> a.getAuthority().equals("ROLE_ADMIN") || a.getAuthority().equals("ROLE_ENCARGADO"));
    }
}
