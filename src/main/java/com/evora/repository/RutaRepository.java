package com.evora.repository;

import com.evora.domain.Ruta;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface RutaRepository extends JpaRepository<Ruta, Integer> {

    //Primero las rutas publicas (requiere_rol = false) y luego las que exigen rol
    public List<Ruta> findAllByOrderByRequiereRolAscIdRutaAsc();
}
