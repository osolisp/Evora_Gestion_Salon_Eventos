package com.evora.repository;

import com.evora.domain.Constante;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ConstanteRepository extends JpaRepository<Constante, Integer> {

    public Optional<Constante> findByAtributo(String atributo);

    public List<Constante> findByAtributoStartingWith(String prefijo);
}
