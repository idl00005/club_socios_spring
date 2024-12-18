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

                        //Un directivo puede ver todas las solicitudes de una actividad, y un socio sólo su solicitud
                        .requestMatchers(HttpMethod.GET, "/club/actividades/{id}/solicitudes").hasAnyRole("DIRECCION", "SOCIO")

                        //Sólo un directivo puede hacer que se asignen automáticamente las solicitudes de una actividad
                        .requestMatchers(HttpMethod.PUT, "/club/actividades/{id}/solicitudes").hasRole("DIRECCION")

                        //Sólo los socios pueden realizar solicitudes. Los directivos también en nombre de un socio
                        .requestMatchers(HttpMethod.POST, "/club/solicitudes")
                        .hasAnyRole("SOCIO","DIRECCION")

                        //Los directivos pueden cambiar las plazas concedidas y los socios pueden cambiar el numero de acompañantes
                        .requestMatchers(HttpMethod.PUT, "/club/solicitudes/{id}").hasAnyRole("DIRECCION", "SOCIO")

                        //El resto de solicitudes se permiten
                        .requestMatchers("/club/**").permitAll()
                ).build();
    }
}