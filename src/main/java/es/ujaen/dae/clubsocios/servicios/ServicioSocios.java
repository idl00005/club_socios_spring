package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.SolicitudFueraPlazo;
import es.ujaen.dae.clubsocios.excepciones.UsuarioInexistente;
import es.ujaen.dae.clubsocios.repositorios.RepositorioActividades;
import es.ujaen.dae.clubsocios.repositorios.RepositorioUsuarios;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@Service
public class ServicioSocios {

    @Autowired
    ServicioDirectivos servicioDirectivos;
    @Autowired
    RepositorioActividades repositorioActividades;
    @Autowired
    RepositorioUsuarios repositorioUsuarios;
    @Autowired
    private ServicioCorreo servicioCorreo;

    /**
     * @brief Realiza una solicitud para una actividad.
     * @param mailUsuario El usuario que realiza la solicitud.
     * @param idActividad La actividad a la que el usuario desea inscribirse.
     * @param nAcompaniantes Número de acompañantes que el usuario desea añadir a la solicitud.
     * @throws ActividadInvalida Si la actividad no es válida (comprueba la coherencia de las fechas de la actividad).
     */
    @Transactional
    public Solicitud realizarSolicitud(@NotNull String mailUsuario, @NotNull long idActividad, @PositiveOrZero int nAcompaniantes){
        // Se asegura funcionamiento con entidades desconectadas
        Actividad actividad = repositorioActividades.buscarActividadPorId(idActividad).orElseThrow(ActividadInvalida::new);

        Usuario usuario = repositorioUsuarios.buscar(mailUsuario).orElseThrow(UsuarioInexistente::new);

        // actividad.crearSolicitud se encarga de comprobar las plazas dispobibles y la cuota pagada para
        // conceder una plaza automáticamente
        Solicitud solicitud = actividad.crearSolicitud(nAcompaniantes, usuario);

        repositorioActividades.guardarSolicitud(solicitud);

        // Se notifica al socio el estado de su solicitud
        servicioCorreo.notificarEstadoSolicitud(usuario);
        return solicitud;
    }


    /**
     * @brief Devuelve la lista de actividades en el sistema (sin solicitudes asociadas).
     * Se devolverán las actividades sin asociar las solicitudes, ya que mayormente servirá para hacer listado eficiente
     * de actividades.
     * Un directivo podrá cargar las solicitudes de una actividad mediante el método actividadConSolicitudes(actividad)
     * en ServicioDirectivos
     * @return Una lista de objetos Actividad
     */
    public List<Actividad> obtenerActividadesTemporada(int temporada){
        return repositorioActividades.obtenerActividadesTemporada(temporada);
    }



    /**
     * @brief Visualiza las solicitudes de un usuario.
     * @param u El usuario cuyas solicitudes se desean visualizar.
     * @return Una lista de objetos Solicitud correspondientes a las solicitudes del usuario.
     */
    public List<Solicitud> obtenerSolicitudes(@NotNull @Valid Usuario u){
        return repositorioActividades.obtenerSolicitudesDeUsuarioId(u.getEmail());
    }


    public List<Solicitud> obtenerSolicitudDeActividad(@NotNull String idUsuario, long idActividad){
        return repositorioActividades.obtenerSolicitudDeUsuarioPorActividad(idUsuario, idActividad);
    }

    /**
     * @brief Modifica el número de acompañantes en una solicitud.
     * @param idSolicitud La solicitud cuya cantidad de acompañantes se va a modificar.
     * @param n El número de acompañantes a agregar o quitar.
     */
    public void modificarAcompaniantesSolicitud(@PositiveOrZero long idSolicitud,@PositiveOrZero int n){
        servicioDirectivos.modificarAcompaniantesSolicitudUsuario(idSolicitud, n);
    }

}
