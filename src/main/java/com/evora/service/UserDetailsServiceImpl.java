package com.evora.service;

import com.evora.domain.Usuario;
import com.evora.repository.UsuarioRepository;
import jakarta.servlet.http.HttpSession;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Carga el usuario desde la BD (por correo) para el inicio de sesion. */
@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;
    private final HttpSession session;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String correo) throws UsernameNotFoundException {
        Usuario u = usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new UsernameNotFoundException(correo));
        //La foto del usuario se guarda en la sesion para mostrarla en el menu
        session.setAttribute("imagenUsuario", u.getRutaImagen());
        List<SimpleGrantedAuthority> roles = u.getRoles().stream()
                .map(r -> new SimpleGrantedAuthority("ROLE_" + r.getRol()))
                .toList();
        return User.withUsername(u.getCorreo())
                .password(u.getPassword())
                .authorities(roles)
                .disabled(!u.isActivo())
                .build();
    }
}
