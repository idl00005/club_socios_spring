package es.ujaen.dae.clubsocios.rest.dto;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.UsuarioInexistente;
import es.ujaen.dae.clubsocios.repositorios.RepositorioActividades;
import es.ujaen.dae.clubsocios.repositorios.RepositorioUsuarios;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.security.crypto.password.PasswordEncoder;

@Service
public class Mapeador {
    @Autowired
    RepositorioUsuarios repositorioUsuarios;

    @Autowired
    RepositorioActividades repositorioActividades;

    @Autowired
    PasswordEncoder codificador;



    // --- Usuario ---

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
                dUsuario.nombre(), dUsuario.apellidos(), dUsuario.email(), dUsuario.telefono(), codificador.encode(dUsuario.password()), dUsuario.rol(), dUsuario.cuotaPagada()
        );
    }




    // --- Actividad ---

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

    public Actividad entidad(DActividad dActividad) {
        return new Actividad(
                dActividad.id(),
                dActividad.titulo(),
                dActividad.descripcion(),
                dActividad.precio(),
                dActividad.temporada(),
                dActividad.plazasDisponibles(),
                dActividad.fechaCelebracion(),
                dActividad.fechaIniInscripcion(),
                dActividad.fechaFinInscripcion()
        );
    }
    public Actividad entidadNueva(DActividad dActividad) {
        return new Actividad(
                dActividad.titulo(),
                dActividad.descripcion(),
                dActividad.precio(),
                dActividad.temporada(),
                dActividad.plazasDisponibles(),
                dActividad.fechaCelebracion(),
                dActividad.fechaIniInscripcion(),
                dActividad.fechaFinInscripcion()
        );
    }



    // --- Solicitud ---
    public DSolicitud dto(Solicitud solicitud) {
        return new DSolicitud(
                solicitud.getId(),
                solicitud.getNAcompaniantes(),
                solicitud.getFechaSolicitud(),
                solicitud.getPlazasConcedidas(),
                solicitud.getSolicitante().getEmail(),
                solicitud.getActividad().getId()
        );
    }

    public Solicitud entidad(DSolicitud dSolicitud) {
        Usuario solicitante = repositorioUsuarios.buscar(dSolicitud.emailUsuario()).orElseThrow(UsuarioInexistente::new);
        Actividad actividad = repositorioActividades.buscarActividadPorId(dSolicitud.idActividad()).orElseThrow(ActividadInvalida::new);
        return new Solicitud(dSolicitud.id(), dSolicitud.nAcompaniantes(), dSolicitud.fechaSolicitud(), dSolicitud.plazasConcedidas(), solicitante, actividad);
    }

    public Solicitud entidadNueva(DSolicitud dSolicitud) {
        Usuario solicitante = repositorioUsuarios.buscar(dSolicitud.emailUsuario()).orElseThrow(UsuarioInexistente::new);
        Actividad actividad = repositorioActividades.buscarActividadPorId(dSolicitud.idActividad()).orElseThrow(ActividadInvalida::new);
        return new Solicitud(dSolicitud.nAcompaniantes(), solicitante, actividad);
    }

}
