package com.evora.service;

import java.io.IOException;
import org.springframework.web.multipart.MultipartFile;

/** Guarda las imagenes que suben los usuarios (servicios, paquetes, fotos de perfil). */
public interface AlmacenImagenService {

    /**
     * Guarda la imagen y devuelve la ruta/URL con la que se muestra en las vistas.
     *
     * @param archivo imagen recibida del formulario
     * @param carpeta subcarpeta logica (servicio, paquete, usuario)
     */
    String guardar(MultipartFile archivo, String carpeta) throws IOException;
}
