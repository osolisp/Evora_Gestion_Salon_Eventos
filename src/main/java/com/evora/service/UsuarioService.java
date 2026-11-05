package com.evora.service;

import com.evora.domain.Rol;
import com.evora.domain.Usuario;
import com.evora.dto.UsuarioForm;
import com.evora.repository.RolRepository;
import com.evora.repository.UsuarioRepository;
import com.evora.util.EvoraException;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final int CLAVE_MINIMA = 8;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    /** HU04: un visitante se registra y queda con el rol CLIENTE. */
    @Transactional
    public void registrarCliente(UsuarioForm form) {
        validarClave(form.getPassword(), form.getConfirmarPassword(), true);
        if (usuarioRepository.existsByCorreoIgnoreCase(form.getCorreo().trim())) {
            throw new EvoraException("usuario.error.correoExiste");
        }
        Usuario u = new Usuario();
        aplicarDatos(u, form);
        u.setPassword(passwordEncoder.encode(form.getPassword()));
        u.setActivo(true);
        u.setRoles(new HashSet<>(Set.of(buscarRol("CLIENTE"))));
        guardar(u);
    }

    /** Administracion de usuarios: crea o actualiza (el administrador elige el rol). */
    @Transactional
    public void guardarDesdeAdmin(UsuarioForm form, String correoActual) {
        boolean nuevo = form.getIdUsuario() == null;
        String correo = form.getCorreo().trim();
        Usuario u;
        if (nuevo) {
            u = new Usuario();
            validarClave(form.getPassword(), form.getPassword(), true);
            if (usuarioRepository.existsByCorreoIgnoreCase(correo)) {
                throw new EvoraException("usuario.error.correoExiste");
            }
        } else {
            u = usuarioRepository.findById(form.getIdUsuario())
                    .orElseThrow(() -> new EvoraException("usuario.error01"));
            usuarioRepository.findByCorreoIgnoreCase(correo).ifPresent(otro -> {
                if (!otro.getIdUsuario().equals(u.getIdUsuario())) {
                    throw new EvoraException("usuario.error.correoExiste");
                }
            });
            boolean esElMismo = u.getCorreo().equalsIgnoreCase(correoActual);
            boolean cambiaRol = !u.getRolPrincipal().equals(form.getRol());
            if (esElMismo && (!form.isActivo() || cambiaRol)) {
                throw new EvoraException("usuario.error.propio");
            }
        }
        aplicarDatos(u, form);
        u.setActivo(form.isActivo());
        u.setRoles(new HashSet<>(Set.of(buscarRol(form.getRol()))));
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            validarClave(form.getPassword(), form.getPassword(), false);
            u.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        guardar(u);
    }

    private void aplicarDatos(Usuario u, UsuarioForm form) {
        u.setNombre(form.getNombre().trim());
        u.setApellidos(form.getApellidos().trim());
        u.setCorreo(form.getCorreo().trim().toLowerCase());
        u.setTelefono(form.getTelefono() == null || form.getTelefono().isBlank() ? null : form.getTelefono().trim());
    }

    private void validarClave(String clave, String confirmacion, boolean obligatoria) {
        if (clave == null || clave.isBlank()) {
            if (obligatoria) {
                throw new EvoraException("usuario.error.password");
            }
            return;
        }
        if (clave.length() < CLAVE_MINIMA) {
            throw new EvoraException("usuario.error.password");
        }
        if (!clave.equals(confirmacion)) {
            throw new EvoraException("usuario.error.passwordDiferente");
        }
    }

    private Rol buscarRol(String nombre) {
        return rolRepository.findByRol(nombre == null ? "" : nombre)
                .orElseThrow(() -> new EvoraException("usuario.error.rol"));
    }

    private void guardar(Usuario u) {
        try {
            usuarioRepository.saveAndFlush(u);
        } catch (DataIntegrityViolationException e) {
            throw new EvoraException("usuario.error.correoExiste");
        }
    }
}
