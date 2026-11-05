package com.evora;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Seguridad de Evora: inicio de sesion con correo y contrasena (HU05)
 * y acceso a las rutas segun el rol (ADMIN, ENCARGADO, CLIENTE).
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(auth -> auth
                // Rutas publicas (visitante)
                .requestMatchers("/", "/index", "/salon", "/paquetes", "/calendario",
                        "/login", "/registro/**", "/errores/**", "/error",
                        "/css/**", "/js/**", "/fav/**", "/webjars/**").permitAll()
                // Administrador
                .requestMatchers("/servicio/**", "/paquete/**", "/usuario/**").hasRole("ADMIN")
                // Personal del salon: administrador y encargado de eventos
                .requestMatchers("/reservacion/calendario", "/reservacion/listado",
                        "/reservacion/confirmar", "/reservacion/estado", "/reservacion/actualizar",
                        "/pago/**", "/cotizacion/listado", "/cotizacion/responder")
                    .hasAnyRole("ADMIN", "ENCARGADO")
                // Cliente
                .requestMatchers("/cotizacion/nueva", "/cotizacion/guardar", "/cotizacion/mis",
                        "/reservacion/nueva", "/reservacion/solicitar", "/reservacion/mis",
                        "/reservacion/cancelar")
                    .hasRole("CLIENTE")
                // El detalle lo ven el cliente duenio y el personal (se valida en el servicio)
                .requestMatchers("/reservacion/detalle/**").authenticated()
                .anyRequest().authenticated())
            .formLogin(form -> form
                .loginPage("/login")
                .usernameParameter("correo")
                .passwordParameter("password")
                .defaultSuccessUrl("/")
                .failureUrl("/login?error")
                .permitAll())
            .logout(logout -> logout
                .logoutSuccessUrl("/?logout")
                .permitAll())
            .exceptionHandling(ex -> ex.accessDeniedPage("/errores/403"));
        return http.build();
    }
}
