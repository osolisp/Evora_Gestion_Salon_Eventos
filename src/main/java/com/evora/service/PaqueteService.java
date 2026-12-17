package com.evora.service;

import com.evora.domain.Paquete;
import com.evora.domain.Servicio;
import com.evora.repository.PaqueteRepository;
import com.evora.repository.ServicioRepository;
import com.evora.util.EvoraException;
import java.io.IOException;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class PaqueteService {

    private final PaqueteRepository paqueteRepository;
    private final ServicioRepository servicioRepository;
    private final AlmacenImagenService almacenImagenService;

    @Transactional(readOnly = true)
    public List<Paquete> getPaquetes(boolean activo) {
        if (activo) {
            return paqueteRepository.findByActivoTrue();
        } else {
            return paqueteRepository.findAll();
        }
    }

    @Transactional(readOnly = true)
    public Optional<Paquete> getPaquete(Integer idPaquete) {
        return paqueteRepository.findById(idPaquete);
    }

    //Guarda el paquete junto con los servicios que incluye
    @Transactional
    public void save(Paquete paquete, List<Integer> idServicios, MultipartFile imagenFile) {
        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                paquete.setRutaImagen(almacenImagenService.guardar(imagenFile, "paquete"));
            } catch (IOException e) {
                throw new EvoraException("imagen.error.guardar");
            }
        }
        var servicios = new HashSet<Servicio>();
        if (idServicios != null && !idServicios.isEmpty()) {
            servicios.addAll(servicioRepository.findAllById(idServicios));
        }
        paquete.setServicios(servicios);
        paqueteRepository.saveAndFlush(paquete);
    }

    public void delete(Integer idPaquete) {
        if (!paqueteRepository.existsById(idPaquete)) {
            throw new IllegalArgumentException("El paquete no existe: " + idPaquete);
        }
        try {
            paqueteRepository.deleteById(idPaquete);
            paqueteRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se elimina el paquete, tiene datos asociados: " + idPaquete, e);
        }
    }
}
