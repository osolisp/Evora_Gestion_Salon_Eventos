package com.evora.repository;

import com.evora.domain.Servicio;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ServicioRepository extends JpaRepository<Servicio, Integer> {

    //Consulta derivada para recuperar SOLO los servicios activos
    public List<Servicio> findByActivoTrue();
}
