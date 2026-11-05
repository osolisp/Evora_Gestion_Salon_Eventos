package com.evora.repository;

import com.evora.domain.Pago;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface PagoRepository extends JpaRepository<Pago, Integer> {

    public List<Pago> findByIdReservacionOrderByFechaPagoDescIdPagoDesc(Integer idReservacion);

    //Devuelve pares [idReservacion, totalPagado] para varias reservaciones a la vez
    @Query("select p.idReservacion, sum(p.monto) from Pago p "
            + "where p.idReservacion in :ids group by p.idReservacion")
    public List<Object[]> totalesPorReservacion(@Param("ids") Collection<Integer> ids);
}
