package com.evora.repository;

import com.evora.domain.Usuario;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {

    public Optional<Usuario> findByCorreoIgnoreCase(String correo);

    public boolean existsByCorreoIgnoreCase(String correo);

    public Optional<Usuario> findByToken(String token);
}
