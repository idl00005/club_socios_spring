package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.SolicitudFueraPlazo;
import es.ujaen.dae.clubsocios.repositorios.RepositorioActividades;
import es.ujaen.dae.clubsocios.repositorios.RepositorioUsuarios;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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
    private EmailService emailService;

    /**
     * @brief Realiza una solicitud para una actividad.
     * @param usuario El usuario que realiza la solicitud.
     * @param actividad La actividad a la que el usuario desea inscribirse.
     * @param nAcompaniantes Número de acompañantes que el usuario desea añadir a la solicitud.
     * @throws ActividadInvalida Si la actividad no es válida (comprueba la coherencia de las fechas de la actividad).
     */
    @Transactional
    public Solicitud realizarSolicitud(@NotNull @Valid Usuario usuario, @NotNull @Valid Actividad actividad, @PositiveOrZero int nAcompaniantes){
        // Se asegura funcionamiento con entidades desconectadas
        Optional<Actividad> act = repositorioActividades.buscarActividadPorId(actividad.getId());
        if (act.isEmpty()) {
            throw new ActividadInvalida();
        }

        actividad = act.get();
        usuario = repositorioUsuarios.actualizar(usuario);

        // actividad.crearSolicitud se encarga de comprobar las plazas dispobibles y la cuota pagada para
        // conceder una plaza automáticamente
        Solicitud solicitud = actividad.crearSolicitud(nAcompaniantes, usuario);

        repositorioActividades.guardarSolicitud(solicitud);
        notificarEstadoSolicitud(usuario);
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
    public List<Actividad> obtenerActividades(){
        return repositorioActividades.obtenerActividades();
    }


    /**
     * @brief Visualiza las solicitudes de un usuario.
     * @param u El usuario cuyas solicitudes se desean visualizar.
     * @return Una lista de objetos Solicitud correspondientes a las solicitudes del usuario.
     */
    public List<Solicitud> obtenerSolicitudes(@NotNull @Valid Usuario u){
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

    /**
     * @brief Notifica via email el estado de la solicitud
     * @param socio
     */

    public void notificarEstadoSolicitud(@NotNull Usuario socio) {
        if (!obtenerSolicitudes(socio).isEmpty()) {
            String estado;
            int calculo;
            // Obtener la última solicitud
            Solicitud ultimaSolicitud = obtenerSolicitudes(socio).get(obtenerSolicitudes(socio).size() - 1);
            System.out.println(ultimaSolicitud.getPlazasConcedidas() + " - " + ultimaSolicitud.getNAcompaniantes());
            // Determinar el estado según la última solicitud
            if (ultimaSolicitud.getNAcompaniantes()<=ultimaSolicitud.getPlazasConcedidas()) {
                estado = "Inscrito";
            } else{
                calculo = ultimaSolicitud.getNAcompaniantes()-ultimaSolicitud.getPlazasConcedidas();
                estado = "En lista de espera" + ", queda(n) " + calculo + " plaza(s) pendiente(s)";
            }

            // Construir el mensaje después de determinar el estado
            String mensaje = "Hola, " + socio.getEmail() + ". " +
                    " " +
                    "Su última solicitud está en estado: " + estado;
            String asunto = "Estado de solicitud iniciada";

            System.out.println(asunto);
            emailService.sendSimpleEmail(socio.getEmail(), asunto, mensaje);

        } else {
            System.out.println("No hay solicitud");
        }
    }


}
