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

    // ----- Consultas del modulo de consultas (derivada, JPQL y SQL nativo) -----

    public List<Reservacion> findByFechaEventoBetweenOrderByFechaEventoAsc(LocalDate inicio, LocalDate fin);

    @Query("select r from Reservacion r where r.fechaEvento between :inicio and :fin order by r.fechaEvento asc")
    public List<Reservacion> consultaJPQL(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    @Query(value = "select * from reservacion where fecha_evento between :inicio and :fin order by fecha_evento asc",
            nativeQuery = true)
    public List<Reservacion> consultaSQL(@Param("inicio") LocalDate inicio, @Param("fin") LocalDate fin);

    // ----- Reportes -----

    @Query("select r.estado, count(r) from Reservacion r group by r.estado")
    public List<Object[]> contarPorEstado();

    @Query("select month(r.fechaEvento), count(r) from Reservacion r "
            + "where year(r.fechaEvento) = :anio and r.estado in :estados group by month(r.fechaEvento)")
    public List<Object[]> contarPorMes(@Param("anio") int anio, @Param("estados") Collection<EstadoReservacion> estados);

    @Query("select coalesce(sum(r.total), 0) from Reservacion r where r.estado in :estados")
    public java.math.BigDecimal sumarTotal(@Param("estados") Collection<EstadoReservacion> estados);
}
