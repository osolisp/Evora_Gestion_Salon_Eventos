package com.evora.service;

import com.evora.domain.Rol;
import com.evora.domain.Usuario;
import com.evora.dto.UsuarioForm;
import com.evora.repository.RolRepository;
import com.evora.repository.UsuarioRepository;
import com.evora.util.EvoraException;
import jakarta.mail.MessagingException;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Locale;
import java.util.UUID;
import org.springframework.context.MessageSource;
import org.springframework.context.i18n.LocaleContextHolder;
import org.springframework.web.multipart.MultipartFile;
import lombok.extern.slf4j.Slf4j;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class UsuarioService {

    private static final int CLAVE_MINIMA = 8;

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;
    private final CorreoService correoService;
    private final ConstanteService constanteService;
    private final AlmacenImagenService almacenImagenService;
    private final MessageSource messageSource;

    @Transactional(readOnly = true)
    public List<Usuario> getUsuarios() {
        return usuarioRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<Rol> getRoles() {
        return rolRepository.findAll();
    }

    /**
     * HU04: un visitante se registra y queda con el rol CLIENTE.
     * Si el correo esta habilitado la cuenta queda inactiva hasta que active el enlace que recibe.
     *
     * @return true si se envio un correo de activacion; false si la cuenta ya quedo activa
     */
    @Transactional
    public boolean registrarCliente(UsuarioForm form) {
        validarClave(form.getPassword(), form.getConfirmarPassword(), true);
        if (usuarioRepository.existsByCorreoIgnoreCase(form.getCorreo().trim())) {
            throw new EvoraException("usuario.error.correoExiste");
        }
        boolean porCorreo = correoService.isHabilitado();
        Usuario u = new Usuario();
        aplicarDatos(u, form);
        u.setPassword(passwordEncoder.encode(form.getPassword()));
        u.setActivo(!porCorreo);
        u.setRoles(new HashSet<>(Set.of(buscarRol("CLIENTE"))));
        if (porCorreo) {
            u.setToken(nuevoToken());
            u.setTokenExpira(LocalDateTime.now().plusHours(24));
        }
        guardar(u);
        if (porCorreo) {
            enviarCorreo(u, "registro.correo.activar.asunto", "registro.correo.activar", "/registro/activar/" + u.getToken());
        }
        return porCorreo;
    }

    /** Activa la cuenta con el codigo recibido por correo. */
    @Transactional
    public void activarCuenta(String token) {
        Usuario u = buscarPorToken(token);
        u.setActivo(true);
        u.setToken(null);
        u.setTokenExpira(null);
        usuarioRepository.saveAndFlush(u);
    }

    /** Envia un enlace para restablecer la contrasena. No revela si el correo existe. */
    @Transactional
    public void solicitarRecuperacion(String correo) {
        if (correo == null || correo.isBlank()) {
            return;
        }
        usuarioRepository.findByCorreoIgnoreCase(correo.trim()).ifPresent(u -> {
            u.setToken(nuevoToken());
            u.setTokenExpira(LocalDateTime.now().plusHours(1));
            usuarioRepository.saveAndFlush(u);
            enviarCorreo(u, "registro.correo.recordar.asunto", "registro.correo.recordar", "/registro/restablecer/" + u.getToken());
        });
    }

    /** Verifica que el codigo de restablecimiento sea valido (para mostrar el formulario). */
    @Transactional(readOnly = true)
    public void validarToken(String token) {
        buscarPorToken(token);
    }

    @Transactional
    public void restablecerClave(String token, String password, String confirmacion) {
        Usuario u = buscarPorToken(token);
        validarClave(password, confirmacion, true);
        u.setPassword(passwordEncoder.encode(password));
        u.setToken(null);
        u.setTokenExpira(null);
        usuarioRepository.saveAndFlush(u);
    }

    @Transactional(readOnly = true)
    public Usuario getPorCorreo(String correo) {
        return usuarioRepository.findByCorreoIgnoreCase(correo)
                .orElseThrow(() -> new EvoraException("usuario.error01"));
    }

    /** Perfil: el usuario modifica sus datos y su foto. Devuelve la ruta de la foto vigente. */
    @Transactional
    public String actualizarPerfil(String correo, String nombre, String apellidos, String telefono, MultipartFile imagen) {
        Usuario u = getPorCorreo(correo);
        if (nombre == null || nombre.isBlank() || apellidos == null || apellidos.isBlank()) {
            throw new EvoraException("usuario.error04");
        }
        u.setNombre(nombre.trim());
        u.setApellidos(apellidos.trim());
        u.setTelefono(telefono == null || telefono.isBlank() ? null : telefono.trim());
        if (imagen != null && !imagen.isEmpty()) {
            try {
                u.setRutaImagen(almacenImagenService.guardar(imagen, "usuario"));
            } catch (IOException e) {
                throw new EvoraException("imagen.error.guardar");
            }
        }
        usuarioRepository.saveAndFlush(u);
        return u.getRutaImagen();
    }

    @Transactional
    public void cambiarClave(String correo, String actual, String nueva, String confirmacion) {
        Usuario u = getPorCorreo(correo);
        if (actual == null || !passwordEncoder.matches(actual, u.getPassword())) {
            throw new EvoraException("perfil.error.claveActual");
        }
        validarClave(nueva, confirmacion, true);
        u.setPassword(passwordEncoder.encode(nueva));
        usuarioRepository.saveAndFlush(u);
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

    private String nuevoToken() {
        return UUID.randomUUID().toString().replace("-", "") + Long.toHexString(System.nanoTime());
    }

    private Usuario buscarPorToken(String token) {
        Usuario u = token == null ? null : usuarioRepository.findByToken(token).orElse(null);
        if (u == null || u.getTokenExpira() == null || u.getTokenExpira().isBefore(LocalDateTime.now())) {
            throw new EvoraException("registro.error.token");
        }
        return u;
    }

    private void enviarCorreo(Usuario u, String claveAsunto, String claveMensaje, String ruta) {
        Locale locale = LocaleContextHolder.getLocale();
        String enlace = constanteService.getValor("app.url", "http://localhost:8080") + ruta;
        String asunto = messageSource.getMessage(claveAsunto, null, locale);
        String cuerpo = messageSource.getMessage(claveMensaje, new Object[]{u.getNombre(), enlace}, locale);
        try {
            correoService.enviarCorreoHtml(u.getCorreo(), asunto, cuerpo);
        } catch (MessagingException | RuntimeException e) {
            log.error("No se pudo enviar el correo a {}", u.getCorreo(), e);
            throw new EvoraException("registro.error.correo");
        }
    }

    private void guardar(Usuario u) {
        try {
            usuarioRepository.saveAndFlush(u);
        } catch (DataIntegrityViolationException e) {
            throw new EvoraException("usuario.error.correoExiste");
        }
    }
}
