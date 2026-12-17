package com.evora.repository;

import com.evora.domain.Cotizacion;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface CotizacionRepository extends JpaRepository<Cotizacion, Integer> {

    @Query("select c from Cotizacion c where c.usuario.idUsuario = :idUsuario order by c.idCotizacion desc")
    public List<Cotizacion> findByUsuario(@Param("idUsuario") Integer idUsuario);

    public List<Cotizacion> findAllByOrderByIdCotizacionDesc();
}
