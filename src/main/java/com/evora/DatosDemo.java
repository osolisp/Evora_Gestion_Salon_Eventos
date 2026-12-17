package com.evora;

import com.evora.domain.Rol;
import com.evora.domain.Usuario;
import com.evora.repository.RolRepository;
import com.evora.repository.UsuarioRepository;
import java.util.HashSet;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea los usuarios de demostracion la primera vez que se ejecuta la aplicacion
 * (solo si la tabla usuario esta vacia). Se desactiva con evora.datos-demo=false.
 */
@Slf4j
@Component
@RequiredArgsConstructor
@ConditionalOnProperty(name = "evora.datos-demo", havingValue = "true")
public class DatosDemo implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        if (usuarioRepository.count() > 0) {
            return;
        }
        crear("admin@evora.com", "Admin123!", "Andrea", "Vargas Solano", "8888-0001", "ADMIN");
        crear("encargado@evora.com", "Encargado123!", "Mariana", "Rojas Cordero", "8888-0002", "ENCARGADO");
        crear("cliente@evora.com", "Cliente123!", "Carlos", "Mora Jiménez", "8888-0003", "CLIENTE");
        log.info("Usuarios de demostracion creados (admin@evora.com, encargado@evora.com, cliente@evora.com)");
    }

    private void crear(String correo, String clave, String nombre, String apellidos, String telefono, String nombreRol) {
        Rol rol = rolRepository.findByRol(nombreRol).orElse(null);
        if (rol == null) {
            log.warn("No existe el rol {}: ejecute creaTablas.sql", nombreRol);
            return;
        }
        Usuario u = new Usuario();
        u.setCorreo(correo);
        u.setPassword(passwordEncoder.encode(clave));
        u.setNombre(nombre);
        u.setApellidos(apellidos);
        u.setTelefono(telefono);
        u.setActivo(true);
        u.setRoles(new HashSet<>(Set.of(rol)));
        usuarioRepository.save(u);
    }
}
