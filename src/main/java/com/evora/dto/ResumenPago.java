package com.evora.dto;

import java.math.BigDecimal;
import lombok.AllArgsConstructor;
import lombok.Getter;

/** Costo total, pagado y saldo pendiente de una reservacion (HU10). */
@Getter
@AllArgsConstructor
public class ResumenPago {

    private final BigDecimal total;
    private final BigDecimal pagado;
    private final BigDecimal saldo;
}
