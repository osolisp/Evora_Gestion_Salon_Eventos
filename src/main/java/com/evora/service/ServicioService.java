package com.evora.service;

import com.evora.domain.Servicio;
import com.evora.repository.ServicioRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ServicioService {

    //Se enlaza con el repositorio por medio de ServicioRepository
    private final ServicioRepository servicioRepository;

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
    public void save(Servicio servicio) {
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
