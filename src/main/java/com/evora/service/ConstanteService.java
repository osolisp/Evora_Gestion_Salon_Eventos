package com.evora.service;

import com.evora.domain.Constante;
import com.evora.repository.ConstanteRepository;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Lee las constantes del sistema (informacion del salon, precio base, capacidad). */
@Service
@RequiredArgsConstructor
public class ConstanteService {

    private final ConstanteRepository constanteRepository;

    @Transactional(readOnly = true)
    public String getValor(String atributo, String porDefecto) {
        return constanteRepository.findByAtributo(atributo).map(Constante::getValor).orElse(porDefecto);
    }

    @Transactional(readOnly = true)
    public int getEntero(String atributo, int porDefecto) {
        try {
            return Integer.parseInt(getValor(atributo, String.valueOf(porDefecto)).trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }

    @Transactional(readOnly = true)
    public BigDecimal getDecimal(String atributo, BigDecimal porDefecto) {
        try {
            return new BigDecimal(getValor(atributo, porDefecto.toPlainString()).trim());
        } catch (NumberFormatException e) {
            return porDefecto;
        }
    }

    /** Devuelve las constantes que empiezan con el prefijo, con la clave sin el prefijo. */
    @Transactional(readOnly = true)
    public Map<String, String> getMapa(String prefijo) {
        Map<String, String> mapa = new LinkedHashMap<>();
        for (Constante c : constanteRepository.findByAtributoStartingWith(prefijo)) {
            mapa.put(c.getAtributo().substring(prefijo.length()), c.getValor());
        }
        return mapa;
    }
}
