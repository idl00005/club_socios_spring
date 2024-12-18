package es.ujaen.dae.clubsocios.seguridad;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.expression.WebExpressionAuthorizationManager;

@Configuration
public class ServicioSeguridad {
    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.disable())
                .httpBasic(httpBasic -> httpBasic.realmName("club"))
                .authorizeHttpRequests(request -> request
                        //Sólo un directivo puede registrar usuarios (socios u otros directivos)
                        .requestMatchers(HttpMethod.POST, "/club/usuarios").hasRole("DIRECCION")

                        //Sólo un directivo puede acceder a los detalles de un usuario (o el propio usuario)
                        .requestMatchers(HttpMethod.GET, "/club/usuarios/{email}")
                            .access(new WebExpressionAuthorizationManager("hasRole('DIRECCION') or (hasRole('SOCIO') and #email == principal.username)"))

                        //Sólo un directivo puede crear una nueva actividad
                        .requestMatchers(HttpMethod.POST, "/club/actividades").hasRole("DIRECCION")

                        //Sólo un directivo puede ver las solicitudes de una actividad
                        .requestMatchers(HttpMethod.POST, "/club/actividades/{id}/solicitudes").hasRole("DIRECCION")

                        //Sólo los socios (registrados) pueden realizar solicitudes
                        .requestMatchers(HttpMethod.POST, "/club/solicitudes").hasRole("SOCIO")

                        //Sólo los socios pueden cambiar el numero de acompañantes de las solicitudes
                        .requestMatchers(HttpMethod.PUT, "/club/solicitudes/{id}").hasRole("SOCIO")


                        //El resto de solicitudes se permiten
                        .requestMatchers("/club/**").permitAll()
                ).build();
    }
}