package com.evora;

import com.evora.domain.Ruta;
import com.evora.service.RutaService;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Seguridad de Evora: inicio de sesion con correo y contrasena y acceso a las rutas segun el rol
 * (ADMIN, ENCARGADO, CLIENTE). Las rutas y los roles se leen de la tabla ruta de la base de datos,
 * de modo que se puede cambiar quien accede a cada pagina sin tocar el codigo.
 */
@Slf4j
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    //Siempre publicas, aunque la tabla ruta este vacia (recursos estaticos y login)
    private static final String[] SIEMPRE_PUBLICAS = {
        "/login", "/error", "/css/**", "/js/**", "/fav/**", "/webjars/**"
    };

    //Se usan solo si la tabla ruta no tiene datos
    private static final String[] PUBLICAS_POR_DEFECTO = {
        "/", "/index", "/salon", "/paquetes", "/calendario", "/registro/**", "/errores/**", "/imagenes/**"
    };

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http,
            @Lazy RutaService rutaService) throws Exception {
        List<Ruta> rutas = rutaService.getRutas();

        // Se agrupan los roles por ruta: una ruta puede permitirse a varios roles
        Map<String, Set<String>> rolesPorRuta = new LinkedHashMap<>();
        Set<String> publicas = new LinkedHashSet<>();
        for (Ruta r : rutas) {
            if (r.isRequiereRol() && r.getRol() != null) {
                rolesPorRuta.computeIfAbsent(r.getRuta(), k -> new LinkedHashSet<>()).add(r.getRol().getRol());
            } else {
                publicas.add(r.getRuta());
            }
        }
        if (rutas.isEmpty()) {
            log.warn("La tabla ruta esta vacia: solo las paginas publicas basicas estaran disponibles. Ejecute creaTablas.sql");
            publicas.addAll(List.of(PUBLICAS_POR_DEFECTO));
        }

        http.authorizeHttpRequests(request -> {
            request.requestMatchers(SIEMPRE_PUBLICAS).permitAll();
            publicas.forEach(ruta -> request.requestMatchers(ruta).permitAll());
            rolesPorRuta.forEach((ruta, roles)
                    -> request.requestMatchers(ruta).hasAnyRole(roles.toArray(String[]::new)));
            // Lo demas (detalle de reservacion, comprobante, perfil...) solo exige haber iniciado sesion
            request.anyRequest().authenticated();
        });
        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("correo")
                .passwordParameter("password")
                .defaultSuccessUrl("/")
                .failureUrl("/login?error")
                .permitAll()
        ).logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/errores/403")
        ).sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );
        return http.build();
    }
}
