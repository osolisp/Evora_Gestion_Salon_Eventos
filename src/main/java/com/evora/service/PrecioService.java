package com.evora.service;

import com.evora.domain.Paquete;
import com.evora.domain.Servicio;
import java.math.BigDecimal;
import java.util.Collection;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

/** Calcula el costo de un evento: alquiler base + paquete + servicios adicionales. */
@Service
@RequiredArgsConstructor
public class PrecioService {

    private final ConstanteService constanteService;

    public BigDecimal calcular(Paquete paquete, Collection<Servicio> extras) {
        BigDecimal total = constanteService.getDecimal("salon.precio_base", BigDecimal.ZERO);
        if (paquete != null) {
            total = total.add(paquete.getPrecio());
        }
        if (extras != null) {
            for (Servicio s : extras) {
                total = total.add(s.getPrecio());
            }
        }
        return total;
    }
}
