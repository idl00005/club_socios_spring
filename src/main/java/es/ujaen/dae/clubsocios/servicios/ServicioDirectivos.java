package es.ujaen.dae.clubsocios.servicios;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.SolicitudNoEncontrada;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import es.ujaen.dae.clubsocios.repositorios.RepositorioActividades;
import es.ujaen.dae.clubsocios.repositorios.RepositorioUsuarios;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.transaction.annotation.Transactional;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.*;

@Validated
@Service
public class ServicioDirectivos {

    @Autowired
    RepositorioActividades repositorioActividades;

    @Autowired
    RepositorioUsuarios repositorioUsuarios;
    @Autowired
    ServicioCorreo servicioCorreo;

    // El hash de la contraseña corresponde a la contraseña "admin"
    private static final Usuario ADMIN = new Usuario("admin", " ", "admin@club.es", "606606606", "$2a$10$PWXpqDYXKVolQ4UVkt030.SqdSdg1DdFeQu6JOyqZ7pHydwQjJsj2", true, true);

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


    /**
     * @param email
     * @param clave
     * @return
     * @brief Método para que el usuario pueda loguearse
     */
    public Optional<Usuario> login(String email, String clave) {
        return repositorioUsuarios.buscar(email).filter(usuario -> usuario.getPassword().equals(clave));
    }

    public Optional<Usuario> buscarUsuario(String email) {
        if (email.equals(ADMIN.getEmail())) {
            return Optional.of(ADMIN);
        }
        return repositorioUsuarios.buscar(email);
    }

    /**
     * @param idSolicitud     Solicitud a la que se le van a conceder un número de plazas.
     * @param cuantasPlazas Número de plazas que se van a conceder a la solicitud
     * @brief Método que permite aprobar manualmente una solicitud en específico, total o parcialmente
     * Un directivo puede asignar un número de plazas aprobadas a la solicitud
     */
    @Transactional
    public void aprobarSolicitud(long idSolicitud, int cuantasPlazas) {
        Solicitud solicitud = repositorioActividades.obtenerSolicitudPorId(idSolicitud).orElseThrow(SolicitudNoEncontrada::new);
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
        actividad = repositorioActividades.buscarActividadPorId(actividad.getId()).orElseThrow(ActividadInvalida::new);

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
        servicioCorreo.notificarEstadoFinalSolicitudes();
    }


    @Transactional
    public void modificarAcompaniantesSolicitudUsuario(@PositiveOrZero long idSolicitud, @PositiveOrZero int n) {
        Solicitud solicitud = repositorioActividades.obtenerSolicitudPorId(idSolicitud).orElseThrow(SolicitudNoEncontrada::new);
        solicitud.modnAcompaniantes(n);
    }


    // Para ampliar el plazo de solicitud
    @Transactional
    void modFechaFinInscripcionActividad(Actividad actividad, LocalDate fecha) {
        Actividad actividadActualizada = repositorioActividades.actualizarActividad(actividad);
        actividadActualizada.setFechaFinInscripcion(fecha);
    }
}




