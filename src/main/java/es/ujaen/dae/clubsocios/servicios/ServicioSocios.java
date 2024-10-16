package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Validated
@Service
public class ServicioSocios {
    /**
     * @brief Mapa que almacena los socios registrados.
     *
     * Este mapa contiene los objetos de tipo Usuario, indexados por su correo electrónico.
     */

    @Autowired
    ServicioDirectivos servicioDirectivos;

    /**
     * @brief Realiza una solicitud para una actividad.
     * @param usuario El usuario que realiza la solicitud.
     * @param actividad La actividad a la que el usuario desea inscribirse.
     * @param nAcompaniantes Número de acompañantes que el usuario desea añadir a la solicitud.
     * @throws ActividadInvalida Si la actividad no es válida (comprueba la coherencia de las fechas de la actividad).
     */
    public void realizarSolicitud(@Valid Usuario usuario, @NotNull @Valid Actividad actividad, @PositiveOrZero int nAcompaniantes){
        if (!actividad.esValida()) {
            throw new ActividadInvalida();
        }
        Solicitud solicitud = actividad.crearSolicitud(nAcompaniantes, usuario);

        // Asociamos la solicitud en la simulación de base de datos
        servicioDirectivos.aniadirSolicitudEnActividad(actividad.getId(), solicitud);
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
     * @brief Modifica el número de acompañantes en una solicitud.
     * @param s La solicitud cuya cantidad de acompañantes se va a modificar.
     * @param n El número de acompañantes a agregar o quitar.
     */
    public void modificarAcompaniantesSolicitud(@NotNull Solicitud s, int n){
        s.modificarAcompaniantes(n);
        servicioDirectivos.modificarAcompaniantesSolicitudUsuario(s,n);
    }
}
