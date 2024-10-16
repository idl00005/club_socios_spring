package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.EliminacionRechazada;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

@Validated
@Service
public class ServicioSocios {
    /**
     * @brief Mapa que almacena los socios registrados.
     *
     * Este mapa contiene los objetos de tipo Usuario, indexados por su correo electrónico.
     */
    private final Map<String, Usuario> socios = new HashMap<>();

    @Autowired
    ServicioDirectivos servicioDirectivos;

    /**
     * @brief Inicia sesión de un socio.
     * @param email Correo electrónico del usuario que desea iniciar sesión.
     * @param password Contraseña del usuario.
     * @return El objeto Usuario si el email y la contraseña coinciden, de lo contrario null.
     */
    public Usuario login(String email, String password){
        Usuario usuario = socios.get(email);
        if(usuario!=null){
            if(usuario.getPassword().equals(password)){
                return usuario;
            }
        }
        return null;
    }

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
        Solicitud solicitud = actividad.aniadirSolicitud(nAcompaniantes, usuario);

        // Si el usuario solicitante tiene la cuota pagada y quedan plazas libres en la actividad, se le asigna
        // automáticamente su plaza
        if (usuario.isCuotaPagada() && actividad.getPlazasDisponibles() > 0) {
            solicitud.setPlazasConcedidas(1);
        }

        // Asociamos la solicitud en la simulación de base de datos (mapa de socios)
        socios.get(usuario.getEmail()).addSolicitud(solicitud);

        // En ServicioDirectivos se actualiza la actividad con su nueva solicitud
        servicioDirectivos.aniadirSolicitudEnActividad(actividad.getId(), solicitud);
    }


    /**
     * @brief Elimina la solicitud de inscripción de un usuario si está en plazo.
     * Si estaba inscrito, se elimina la inscripción
     * @param solicitud La solicitud no nula y con el usuario asociado.
     * @post Elimina la inscripción del usuario en caso de estar inscrito
     */
    public void eliminarSolicitud(@Valid @NotNull Solicitud solicitud) {

        // No se podrá eliminar una solicitud de una actividad ya celebrada
        if (solicitud.getActividad().getFechaCelebracion().isBefore(LocalDate.now())) {
            throw new EliminacionRechazada();
        }

        // Se actualiza la actividad quitando esa solicitud en ServicioDirectivos.
        // ServicioDirectivos es el que liberará las plazas que eran ocupadas por la solicitud.
        servicioDirectivos.eliminarSolicitudEnActividad(solicitud);
    }

    /**
     * @brief Registra un nuevo socio.
     * @param usuario El objeto Usuario que se va a registrar como nuevo socio.
     * @throws UsuarioYaRegistrado Si el usuario ya está registrado en el sistema.
     */
    public void nuevoSocio(@NotNull @Valid Usuario usuario) {
        if (!socios.containsKey(usuario.getEmail())) {
            socios.put(usuario.getEmail(), usuario);
        } else {
            throw new UsuarioYaRegistrado();
        }
    }

    /**
     * @brief Busca un socio por su correo electrónico.
     * @param email El correo electrónico del socio que se busca.
     * @return El objeto Usuario si se encuentra un socio con el email, de lo contrario null.
     */
    public Usuario buscarSocio(String email){
        return socios.get(email);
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
    }
}
