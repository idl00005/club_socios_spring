package es.ujaen.dae.clubsocios.rest.dto;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.repositorios.RepositorioUsuarios;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
//import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class Mapeador {
    @Autowired
    RepositorioUsuarios repositorioUsuarios;

    public DUsuario dto(Usuario usuario) {
        return new DUsuario(
                    usuario.getNombre(),
                    usuario.getApellidos(),
                    usuario.getEmail(),
                    usuario.getTelefono(),
                    "",
                    usuario.isRol(),
                    usuario.isCuotaPagada()
                );
    }


    public Usuario entidad(DUsuario dUsuario) {
        return new Usuario(
                dUsuario.nombre(), dUsuario.apellidos(), dUsuario.email(), dUsuario.telefono(), dUsuario.password(), dUsuario.rol(), dUsuario.cuotaPagada()
        );
    }

    public Usuario entidadNueva(DUsuario dUsuario) {
        return new Usuario(
                dUsuario.nombre(), dUsuario.apellidos(), dUsuario.email(), dUsuario.telefono(), "sdgdsfg", dUsuario.rol(), dUsuario.cuotaPagada()
        );
    }



    public DActividad dto(Actividad actividad) {
        return new DActividad(
                actividad.getId(),
                actividad.getTitulo(),
                actividad.getDescripcion(),
                actividad.getPrecio(),
                actividad.getTemporada(),
                actividad.getPlazasDisponibles(),
                actividad.getFechaCelebracion(),
                actividad.getFechaIniInscripcion(),
                actividad.getFechaFinInscripcion()
                );
    }
}
