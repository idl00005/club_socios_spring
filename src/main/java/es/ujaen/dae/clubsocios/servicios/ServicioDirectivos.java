package es.ujaen.dae.clubsocios.servicios;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.PlazasInsuficientes;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import es.ujaen.dae.clubsocios.repositorios.RepositorioActividades;
import es.ujaen.dae.clubsocios.repositorios.RepositorioUsuarios;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.cglib.core.Local;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

@Validated
@Service
public class ServicioDirectivos {

    @Autowired
    RepositorioActividades repositorioActividades;

    @Autowired
    RepositorioUsuarios repositorioUsuarios;
    @Autowired
    EmailService emailService;

    /**
     * @param usr
     * @brief Creación de nuevos usuarios
     */
    public void crearNuevoSocio(@Valid @NotNull Usuario usr) {
        if (repositorioUsuarios.buscar(usr.getEmail()).isPresent()) {
            throw new UsuarioYaRegistrado();
        }
        repositorioUsuarios.guardarUsuario(usr);
    }

    /**
     * @param actividad
     * @brief Añadir nuevas actividades
     */
    public void aniadirActividad(@Valid Actividad actividad) {
        if (!actividad.esValida()) {
            throw new ActividadInvalida();
        }
        repositorioActividades.guardarActividad(actividad);
    }

    @Transactional
    public Optional<Actividad> obtenerActividadPorId(long idActividad) {
        Optional<Actividad> actividad = repositorioActividades.obtenerActividadPorId(idActividad);
        if (actividad.isPresent()) {
            // Se cargan las solicitudes para devolver el objeto completo
            actividad.get().getSolicitudes().size();
        }
        return actividad;
    }

    @Transactional
    public Actividad actividadConSolicitudes(Actividad actividad) {
        actividad = repositorioActividades.actualizarActividad(actividad);
        // Operación que accede a las solicitudes para que se carguen
        actividad.getSolicitudes().size();
        return actividad;
    }


    /**
     * @param email
     * @param clave
     * @return
     * @brief Método para que el usuario pueda loguearse
     */
    public Optional<Usuario> login(String email, String clave) {
        return repositorioUsuarios.buscar(email).filter(usuario -> usuario.getPassword().equals(clave));
    }

    /**
     * @param solicitud     Solicitud a la que se le van a conceder un número de plazas.
     * @param cuantasPlazas Número de plazas que se van a conceder a la solicitud
     * @brief Método que permite aprobar manualmente una solicitud en específico, total o parcialmente
     * Un directivo puede asignar un número de plazas aprobadas a la solicitud
     */
    @Transactional
    public void aprobarSolicitud(@Valid @NotNull Solicitud solicitud, int cuantasPlazas) {
        Actividad actividad = repositorioActividades.actualizarActividad(solicitud.getActividad());
        actividad.aprobarSolicitud(solicitud, cuantasPlazas);
    }


    /**
     * @param actividad Actividad de la que se deben revisar las solicitudes
     * @brief Método que permite revisar las solicitudes y aprobar a aquellos socios que cumplan las condiciones
     * Es el método que puede ejecutar manualmente el directivo al terminar el periodo de inscripción o
     * el que se llama automáticamente desde el método asignarPlazasAutomaticamente()
     */
    @Transactional
    public void revisarSolicitudes(@Valid @NotNull Actividad actividad) {
        Optional<Actividad> act = repositorioActividades.buscarActividadPorId(actividad.getId());
        if (act.isEmpty()) {
            throw new ActividadInvalida();
        }
        actividad = act.get();
        actividad.revisarSolicitudes();
    }

    // Se ejecuta todos los días a las 00:01
    @Scheduled(cron = "0 1 0 * * *")
    @Transactional
    public void asignarPlazasAutomaticamente() {
        // Actividades con fecha de fin de plazo para el día anterior (son las 00:01)
        LocalDate ayer = LocalDate.now().minusDays(1);

        List<Long> ids = repositorioActividades.obtenerIdsDeActividadesConFinDeInscripcion(ayer);

        for (long id : ids) {
            // Por cada actividad cuyo plazo de inscripción acabe de terminar, se revisan sus solicitudes
            // con el criterio dado
            Actividad actividad = repositorioActividades.buscarActividadPorId(id).get();
            actividad.revisarSolicitudes();
        }
        notificarEstadoFinalSolicitudes();
    }


    @Transactional
    public void modificarAcompaniantesSolicitudUsuario(@NotNull Solicitud solicitud, @PositiveOrZero int n) {
        solicitud = repositorioActividades.actualizarSolicitud(solicitud);
        solicitud.modnAcompaniantes(n);
    }

    @Transactional
    public void notificarEstadoFinalSolicitudes() {
        StringBuilder mensaje = new StringBuilder();
        String asunto = "Estado Final de Solicitudes";
        String email = "directivo@mail.es";
        List<Actividad> actividades = repositorioActividades.obtenerActividades();
        if (actividades!=null && actividades.size()>=0) {
            for (Actividad actividad : actividades) {
                if (actividad.getSolicitudes() != null && actividad.getSolicitudes().size() > 0) {
                    mensaje.append("\n\n");
                    mensaje.append("Actividad: ")
                            .append(actividad.getTitulo())
                            .append(" con ")
                            .append(actividad.getPlazasDisponibles())
                            .append(" plazas disponibles")
                            .append("\n");
                    final LocalDate fechaActual = LocalDate.now();
                    if (actividad.getFechaFinInscripcion().isAfter(fechaActual) || actividad.getFechaFinInscripcion().isEqual(fechaActual)) {
                        List<Solicitud> solicitudes = actividad.getSolicitudes();
                        for (Solicitud solicitud : solicitudes) {
                            mensaje.append("Solicitud: ")
                                    .append(solicitud.getId())
                                    .append(" con estado: ");
                            if (solicitud.getNAcompaniantes() <= solicitud.getPlazasConcedidas()) {
                                mensaje.append("Inscrito")
                                        .append("\n");

                            } else {
                                mensaje.append("En lista de espera con ")
                                        .append(solicitud.getNAcompaniantes() - solicitud.getPlazasConcedidas())
                                        .append("plazas pendientes")
                                        .append("\n");
                            }

                        }
                        emailService.sendSimpleEmail(email, asunto, String.valueOf(mensaje));
                    }
                }
            }
        }else{
            System.out.println("No hay solicitudes");
        }
    }
    @Transactional
    void modFechaFinInscripcionActividad(Actividad actividad, LocalDate fecha) {
        Actividad actividadActualizada = repositorioActividades.actualizarActividad(actividad);
        actividadActualizada.setFechaFinInscripcion(fecha);
    }
}




