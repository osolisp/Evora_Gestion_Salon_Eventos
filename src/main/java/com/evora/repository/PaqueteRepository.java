package com.evora.repository;

import com.evora.domain.Paquete;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PaqueteRepository extends JpaRepository<Paquete, Integer> {

    //Consulta derivada para recuperar SOLO los paquetes activos
    public List<Paquete> findByActivoTrue();
}
