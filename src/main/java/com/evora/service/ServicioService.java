package com.evora.service;

import com.evora.domain.Servicio;
import com.evora.repository.ServicioRepository;
import com.evora.util.EvoraException;
import java.io.IOException;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@RequiredArgsConstructor
public class ServicioService {

    //Se enlaza con el repositorio por medio de ServicioRepository
    private final ServicioRepository servicioRepository;
    private final AlmacenImagenService almacenImagenService;

    @Transactional(readOnly = true)
    public List<Servicio> getServicios(boolean activo) {
        if (activo) {
            return servicioRepository.findByActivoTrue();
        } else {
            return servicioRepository.findAll();
        }
    }

    @Transactional(readOnly = true)
    public Optional<Servicio> getServicio(Integer idServicio) {
        return servicioRepository.findById(idServicio);
    }

    //Si el servicio tiene id se hace un update, si no tiene valor, se hace un insert
    @Transactional
    public void save(Servicio servicio, MultipartFile imagenFile) {
        if (imagenFile != null && !imagenFile.isEmpty()) {
            try {
                servicio.setRutaImagen(almacenImagenService.guardar(imagenFile, "servicio"));
            } catch (IOException e) {
                throw new EvoraException("imagen.error.guardar");
            }
        }
        servicioRepository.saveAndFlush(servicio);
    }

    //Valida si el servicio existe y luego intenta eliminar
    public void delete(Integer idServicio) {
        if (!servicioRepository.existsById(idServicio)) {
            throw new IllegalArgumentException("El servicio no existe: " + idServicio);
        }
        try {
            servicioRepository.deleteById(idServicio);
            servicioRepository.flush();
        } catch (DataIntegrityViolationException e) {
            throw new IllegalStateException("No se elimina el servicio, tiene datos asociados: " + idServicio, e);
        }
    }
}
