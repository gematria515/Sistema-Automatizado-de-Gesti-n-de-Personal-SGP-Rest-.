package com.sgprest;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.config.annotation.authentication.builders.AuthenticationManagerBuilder;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

    // Rutas publicas
    public static final String[] PUBLIC_URL = {
        "/login", "/css/**", "/js/**",
        "/webjars/**", "/error"
    };

    // Rutas que solo puede acceder un empleado
    public static final String[] EMPLEADO_URL = {
        "/turno/mis", "/asistencia", "/asistencia/**",
        "/solicitud/guardar"
    };

    // Rutas que solo puede acceder un administrador
    public static final String[] ADMIN_URL = {
        "/empleado/**", "/turno/**",
        "/prenomina", "/prenomina/**",
        "/solicitud/*/aprobar",
        "/solicitud/*/rechazar"
    };

    // Rutas que pueden acceder ambos perfiles
    public static final String[] COMUN_URL = {
        "/", "/solicitud/listado", "/acceso_denegado"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http.authorizeHttpRequests(request -> request
                .requestMatchers(PUBLIC_URL).permitAll()
                .requestMatchers(EMPLEADO_URL).hasRole("EMPLEADO")
                .requestMatchers(ADMIN_URL).hasRole("ADMIN")
                .requestMatchers(COMUN_URL).hasAnyRole("ADMIN", "EMPLEADO")
                .requestMatchers("/requisicion/estado/**").hasAnyRole("ADMIN", "ENCARGADO")
                .requestMatchers("/requisicion/**").authenticated()
                .anyRequest().denyAll()
        );

        http.formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
        ).logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
        ).exceptionHandling(exceptions -> exceptions
                .accessDeniedPage("/acceso_denegado")
        ).sessionManagement(session -> session
                .maximumSessions(1)
                .maxSessionsPreventsLogin(false)
        );

        return http.build();
    }

    // Metodo para encriptar las contrasenas
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    // Autenticacion de usuarios desde la base de datos
    @Autowired
    public void configurerGlobal(AuthenticationManagerBuilder build,
            @Lazy PasswordEncoder passwordEncoder,
            @Lazy UserDetailsService userDetailsService) throws Exception {

        build.userDetailsService(userDetailsService)
                .passwordEncoder(passwordEncoder);
    }
}
