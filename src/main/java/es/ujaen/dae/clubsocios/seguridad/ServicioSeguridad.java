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

                        //Sólo un directivo puede acceder a las solicitudes de un usuario (o el propio usuario)
                        .requestMatchers(HttpMethod.GET, "/club/usuarios/{email}/solicitudes")
                        .access(new WebExpressionAuthorizationManager("hasRole('DIRECCION') or (hasRole('SOCIO') and #email == principal.username)"))

                        //Sólo un directivo puede crear una nueva actividad
                        .requestMatchers(HttpMethod.POST, "/club/actividades").hasRole("DIRECCION")

                        //Sólo un directivo puede ver las solicitudes de una actividad
                        .requestMatchers(HttpMethod.GET, "/club/actividades/{id}/solicitudes").hasRole("DIRECCION")

                        //Sólo un directivo puede hacer que se asignen automáticamente las solicitudes de una actividad
                        .requestMatchers(HttpMethod.PUT, "/club/actividades/{id}/solicitudes").hasRole("DIRECCION")

                        //Sólo los socios y directivos (registrados) pueden realizar solicitudes
                        .requestMatchers(HttpMethod.POST, "/club/solicitudes")
                        .hasAnyRole("SOCIO","DIRECCION")

                        //Sólo los socios pueden cambiar el numero de acompañantes de las solicitudes
                        .requestMatchers(HttpMethod.PUT, "/club/solicitudes/{id}/num_acompaniantes").hasRole("SOCIO")

                        //Sólo los directivos pueden aprobar solicitudes asignando plazas
                        .requestMatchers(HttpMethod.PUT, "/club/solicitudes/{id}/plazas_concedidas").hasRole("DIRECCION")


                        //El resto de solicitudes se permiten
                        .requestMatchers("/club/**").permitAll()
                ).build();
    }
}