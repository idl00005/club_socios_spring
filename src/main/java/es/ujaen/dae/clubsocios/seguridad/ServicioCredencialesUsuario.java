package es.ujaen.dae.clubsocios.seguridad;

import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.servicios.ServicioDirectivos;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class ServicioCredencialesUsuario implements UserDetailsService {
    @Autowired
    ServicioDirectivos servicioDirectivos;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Usuario usuario = servicioDirectivos.buscarUsuario(username).orElseThrow(() -> new UsernameNotFoundException(""));
        System.out.println("CONTRASEÑA " + usuario.getPassword());
        return User.withUsername(usuario.getEmail())
                .password(usuario.getPassword())
                .roles(username.equals("admin@club.es") || usuario.isRol() ? "DIRECCION" : "SOCIO")
                .build();
    }
}
