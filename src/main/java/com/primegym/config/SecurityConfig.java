package com.primegym.config;

import javax.sql.DataSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.JdbcUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security con sesiones web y usuarios propios en PostgreSQL (RF01, RF02, RNF01, RNF02).
 * Permisos por ruta segun el contrato de navegacion del documento (4.8). CSRF queda activo.
 */
@Configuration
public class SecurityConfig {
    @Bean
    PasswordEncoder passwordEncoder() { return new BCryptPasswordEncoder(); }

    // Autenticacion JDBC: sin clases @Service ni capa de servicio.
    @Bean
    JdbcUserDetailsManager userDetailsManager(DataSource dataSource) {
        JdbcUserDetailsManager manager = new JdbcUserDetailsManager(dataSource);
        manager.setUsersByUsernameQuery("select username, password_hash, activo from primegym.usuarios where username = ?");
        manager.setAuthoritiesByUsernameQuery("select username, concat('ROLE_', rol) from primegym.usuarios where username = ?");
        return manager;
    }

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http.authorizeHttpRequests(auth -> auth
            .requestMatchers("/", "/css/**", "/img/**", "/js/**", "/video/**", "/login", "/acceso-denegado", "/error", "/favicon.ico").permitAll()
            .requestMatchers("/usuarios/**", "/entrenadores/**").hasRole("ADMINISTRADOR")
            .requestMatchers(HttpMethod.GET, "/planes").hasAnyRole("ADMINISTRADOR", "RECEPCIONISTA")
            .requestMatchers("/planes/**").hasRole("ADMINISTRADOR")
            .requestMatchers(HttpMethod.GET, "/socios").hasAnyRole("ADMINISTRADOR", "RECEPCIONISTA", "ENTRENADOR")
            .requestMatchers("/socios/nuevo", "/socios/guardar", "/socios/contacto/**").hasAnyRole("ADMINISTRADOR", "RECEPCIONISTA")
            .requestMatchers("/socios/**").hasRole("ADMINISTRADOR")
            .requestMatchers("/membresias/editar/**", "/membresias/actualizar",
                "/pagos/editar/**", "/pagos/actualizar",
                "/asistencias/editar/**", "/asistencias/actualizar").hasRole("ADMINISTRADOR")
            .requestMatchers("/membresias/**", "/pagos/**", "/asistencias/**").hasAnyRole("ADMINISTRADOR", "RECEPCIONISTA")
            .requestMatchers("/rutinas/**", "/progreso/**").hasRole("ENTRENADOR")
            .requestMatchers("/mi/**").hasRole("SOCIO")
            .anyRequest().authenticated())
            .formLogin(login -> login.loginPage("/login").loginProcessingUrl("/login")
                .defaultSuccessUrl("/dashboard", true).failureUrl("/login?error").permitAll())
            .logout(logout -> logout.logoutUrl("/logout").logoutSuccessUrl("/login?salida")
                .invalidateHttpSession(true).deleteCookies("JSESSIONID").permitAll())
            .exceptionHandling(ex -> ex.accessDeniedPage("/acceso-denegado"));
        return http.build();
    }
}
