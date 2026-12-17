package com.evora.service;

import com.evora.util.EvoraException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

/** Almacenamiento en una carpeta del servidor (por defecto ./uploads); se sirve en /imagenes/**. */
@Service
@ConditionalOnProperty(name = "evora.almacenamiento", havingValue = "local", matchIfMissing = true)
public class ImagenLocalService implements AlmacenImagenService {

    private static final Set<String> EXTENSIONES = Set.of(".jpg", ".jpeg", ".png", ".gif", ".webp");

    private final Path raiz;

    public ImagenLocalService(@Value("${evora.imagenes.ruta:uploads}") String ruta) {
        this.raiz = Paths.get(ruta).toAbsolutePath().normalize();
    }

    @Override
    public String guardar(MultipartFile archivo, String carpeta) throws IOException {
        String extension = extension(archivo);
        Path directorio = raiz.resolve(carpeta).normalize();
        if (!directorio.startsWith(raiz)) {
            throw new EvoraException("imagen.error.invalida");
        }
        Files.createDirectories(directorio);
        String nombre = UUID.randomUUID() + extension;
        try (InputStream in = archivo.getInputStream()) {
            Files.copy(in, directorio.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        }
        return "/imagenes/" + carpeta + "/" + nombre;
    }

    public Path getRaiz() {
        return raiz;
    }

    /** Valida que sea una imagen permitida y devuelve su extension en minuscula. */
    static String extension(MultipartFile archivo) {
        String original = archivo.getOriginalFilename();
        String tipo = archivo.getContentType();
        int punto = original == null ? -1 : original.lastIndexOf('.');
        String extension = punto < 0 ? "" : original.substring(punto).toLowerCase(Locale.ROOT);
        if (!EXTENSIONES.contains(extension) || tipo == null || !tipo.startsWith("image/")) {
            throw new EvoraException("imagen.error.invalida");
        }
        return extension;
    }
}
