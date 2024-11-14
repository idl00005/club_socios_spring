package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.repositorios.RepositorioActividades;
import es.ujaen.dae.clubsocios.repositorios.RepositorioUsuarios;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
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

    /**
     * @brief Realiza una solicitud para una actividad.
     * @param usuario El usuario que realiza la solicitud.
     * @param actividad La actividad a la que el usuario desea inscribirse.
     * @param nAcompaniantes Número de acompañantes que el usuario desea añadir a la solicitud.
     * @throws ActividadInvalida Si la actividad no es válida (comprueba la coherencia de las fechas de la actividad).
     */
    @Transactional
    public void realizarSolicitud(@NotNull @Valid Usuario usuario, @NotNull @Valid Actividad actividad, @PositiveOrZero int nAcompaniantes){
        if (!actividad.esValida()) {
            throw new ActividadInvalida();
        }
        actividad = repositorioActividades.actualizarActividad(actividad);
        usuario = repositorioUsuarios.actualizar(usuario);

        Solicitud solicitud = actividad.crearSolicitud(nAcompaniantes, usuario);

        // Si tiene la cuota pagada y quedan plazas, se le asigna la plaza automáticamente
        if (usuario.isCuotaPagada() && actividad.getPlazasDisponibles() > 0) {
            solicitud.setPlazasConcedidas(1);
            actividad.setPlazasDisponibles(actividad.getPlazasDisponibles() - 1);
        }
        repositorioActividades.guardarSolicitud(solicitud);
    }


    /**
     * @brief Visualiza las actividades de un usuario.
     * @param u El usuario cuyas actividades se desean visualizar.
     * @return Una lista de objetos Actividad correspondientes a las solicitudes del usuario.
     */
    public ArrayList<Actividad> visualizarActividades(@NotNull @Valid Usuario u){
        ArrayList<Actividad> actividades = new ArrayList<>();
        for(Solicitud s: u.getSolicitudes()){
            actividades.add(s.getActividad());
        }
        return actividades;
    }

    /**
     * @brief Visualiza las actividades de un usuario.
     * @param u El usuario cuyas actividades se desean visualizar.
     * @return Una lista de objetos Actividad correspondientes a las solicitudes del usuario.
     */
    public List<Solicitud> visualizarSolicitudes(@NotNull @Valid Usuario u){
        return repositorioActividades.obtererSolicitudesUsuarioId(u.getEmail());
    }

    /**
     * @brief Modifica el número de acompañantes en una solicitud.
     * @param s La solicitud cuya cantidad de acompañantes se va a modificar.
     * @param n El número de acompañantes a agregar o quitar.
     */
    public void modificarAcompaniantesSolicitud(@NotNull Solicitud s,@PositiveOrZero int n){
        servicioDirectivos.modificarAcompaniantesSolicitudUsuario(s,n);
    }

    public List<Solicitud>obtenerSolicitudes(){
        return repositorioActividades.obtenerSolicitudes();
    }
}
