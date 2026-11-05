package com.evora.repository;

import com.evora.domain.EstadoReservacion;
import com.evora.domain.Reservacion;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface ReservacionRepository extends JpaRepository<Reservacion, Integer> {

    //Indica si la fecha ya esta tomada por una reservacion activa
    public boolean existsByFechaEventoAndEstadoIn(LocalDate fechaEvento, Collection<EstadoReservacion> estados);

    //Reservaciones activas en un rango de fechas (para dibujar el calendario)
    public List<Reservacion> findByFechaEventoBetweenAndEstadoIn(LocalDate desde, LocalDate hasta,
            Collection<EstadoReservacion> estados);

    @Query("select r from Reservacion r where r.usuario.idUsuario = :idUsuario order by r.fechaEvento desc")
    public List<Reservacion> findByUsuario(@Param("idUsuario") Integer idUsuario);

    public List<Reservacion> findAllByOrderByFechaEventoDesc();

    public List<Reservacion> findByEstadoOrderByFechaEventoDesc(EstadoReservacion estado);
}
