package es.ujaen.dae.clubsocios.servicios;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.PlazasInsuficientes;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Validated
@Service
public class ServicioDirectivos {
    Map<Long ,Actividad> actividades = new HashMap<>();
    Map<String,Usuario> directivo = new HashMap<>();
    private final Map<String, Usuario> socios = new HashMap<>();

    /**
     *
     * @param usr
     * @brief Creación de nuevos usuarios
     */
    public void crearNuevoSocio(@Valid @NotNull Usuario usr){
            if(!socios.containsKey(usr.getEmail())){
                socios.put(usr.getEmail(), usr);
            }else{
                throw new UsuarioYaRegistrado();
            }
    }

    /**
     *
     * @param actividad
     * @brief Añadir nuevas actividades
     */
    public void aniadirActividad(@Valid Actividad actividad){
        if (!actividad.esValida()) {
            throw new ActividadInvalida();
        }
        actividades.put(actividad.getId(), actividad);
    }


    public void aniadirSolicitudEnActividad(long idActividad, Solicitud solicitud) {
        if (actividades.containsKey(idActividad)) {
            actividades.get(idActividad).crearSolicitud(solicitud.getNAcompaniantes(), solicitud.getSolicitante());
        }
    }

    /**
     *
     * @param email
     * @param clave
     * @brief Método para que el usuario pueda loguearse
     * @return
     */

    public boolean login(String email, String clave) {
        if (socios.get(email) != null) {
            if (socios.get(email).getPassword() == clave) {
                return true;
            } else {
                return false;
            }
        }
        return false;
    }

    /**
     * @brief Método que permite aprobar manualmente una solicitud en específico, total o parcialmente
     * Un directivo puede asignar un número de plazas aprobadas a la solicitud
     * @param solicitud Solicitud a la que se le van a conceder un número de plazas.
     * @param cuantasPlazas Número de plazas que se van a conceder a la solicitud
     */
    public void aprobarSolicitud(@NotNull Solicitud solicitud, int cuantasPlazas) {
        Actividad act = actividades.get(solicitud.getActividad().getId());

        // Si las plazas aprobadas son mayores a las plazas disponibles, se lanza excepción
        if (act.getPlazasDisponibles() < cuantasPlazas) {
            throw new PlazasInsuficientes();
        }

        // Se aprueba la solicitud de la actividad (referencia)
        Solicitud solicitudOriginal = act.getSolicitudes().get(act.getSolicitudes().indexOf(solicitud));
        solicitudOriginal.setPlazasConcedidas(cuantasPlazas);

        // Se actualizan las plazas disponibles de la actividad
        act.setPlazasDisponibles(act.getPlazasDisponibles() - cuantasPlazas);
    }


    /**
     * @brief Método que permite revisar las solicitudes y aprobar a aquellos socios que cumplan las condiciones
     * Es el método que puede ejecutar manualmente el directivo al terminar el periodo de inscripción o
     * el que se llama automáticamente desde el método asignarPlazasAutomaticamente()
     * @param actividad Actividad de la que se deben revisar las solicitudes
     */
    public void revisarSolicitudes(@Valid @NotNull Actividad actividad){
        Actividad actividadOriginal = actividades.get(actividad.getId());
        // Referencia en memoria de la lista de solicitudes asociada a la actividad recuperada de la lista
        List<Solicitud> solicitudesOriginal = actividadOriginal.getSolicitudes();

        Solicitud solicitud;
        // Primero se asigna a miembros corrientes al pago que se quedaron fuera por no haber plazas en ese momento.
        // Inicialmente, se asigna la única plaza del miembro principal (setPlazasConcedidas(1))
        // Se usa for clásico para que no pueda entrar si se verifica la segunda condición de parada
        for (int i = 0; i < solicitudesOriginal.size() && actividadOriginal.getPlazasDisponibles() > 0; i++) {
            solicitud = solicitudesOriginal.get(i);
            if (solicitud.getPlazasConcedidas() == 0 && solicitud.getSolicitante().isCuotaPagada()) {
                solicitud.setPlazasConcedidas(1);
                actividadOriginal.setPlazasDisponibles(actividad.getPlazasDisponibles() - 1);
            }
        }

        // Después se asigna a miembros que se quedaron fuera por no tener la cuota pagada.
        // Inicialmente, se asigna la única plaza del miembro principal (setPlazasConcedidas(1))
        // Se usa for clásico para que no pueda entrar si se verifica la segunda condición de parada
        for (int i = 0; i < solicitudesOriginal.size() && actividadOriginal.getPlazasDisponibles() > 0; i++) {
            solicitud = solicitudesOriginal.get(i);
            if (solicitud.getPlazasConcedidas() == 0) {
                solicitud.setPlazasConcedidas(1);
                actividadOriginal.setPlazasDisponibles(actividad.getPlazasDisponibles() - 1);
            }
        }

        // Si quedan plazas restantes, se asignará en varias rondas una plaza por solicitud, hasta agotar las plazas
        // disponibles.
        boolean quedanSolicitudes = true;

        // Estas solicitudes restantes se asignarán por fecha, por lo que la lista se ordenará por fecha de solicitud
        solicitudesOriginal.sort(new Comparator<Solicitud>() {
            @Override
            public int compare(Solicitud o1, Solicitud o2) {
                return o1.getFechaSolicitud().compareTo(o2.getFechaSolicitud());
            }
        });

        // Bucle while con una variable centinela que indica que sigue habiendo plazas solicitadas sin asignar
        while (quedanSolicitudes) {
            quedanSolicitudes = false;

            for (int i = 0; i < solicitudesOriginal.size() && actividadOriginal.getPlazasDisponibles() > 0; i++) {
                solicitud = solicitudesOriginal.get(i);
                if (solicitud.getPlazasConcedidas() < solicitud.getNAcompaniantes()) {
                    solicitud.setPlazasConcedidas(solicitud.getPlazasConcedidas() + 1);
                    actividadOriginal.setPlazasDisponibles(actividad.getPlazasDisponibles() - 1);

                    // Vuelvo a comprobar si siguen quedando interesados en participar, para que siga haciendo tandas
                    // de comprobación
                    if (solicitud.getPlazasConcedidas() < solicitud.getNAcompaniantes()) {
                        quedanSolicitudes = true;
                    }
                }
            }
        }
    }

    // Se ejecuta todos los días a las 00:01
    @Scheduled(cron = "0 1 0 * * *")
    public void asignarPlazasAutomaticamente() {
        // Actividades con fecha de fin de plazo para el día anterior (son las 00:01)
        List<Actividad> acts = actividades.values().stream()
                .filter(actividad -> actividad.getFechaFinInscripcion().equals(LocalDate.now().minusDays(1)))
                .toList();

        // Por cada actividad cuyo plazo de inscripción acabe de terminar, se revisan sus solicitudes
        // con el criterio dado
        for (Actividad actividad : acts) {
            revisarSolicitudes(actividad);
        }
    }


    public void modificarAcompaniantesSolicitudUsuario(@NotNull Solicitud solicitud, int n){
        Usuario solicitante = socios.get(solicitud.getSolicitante().getEmail());
        solicitante.getSolicitudes().get(solicitante.getSolicitudes().indexOf(solicitud)).modificarAcompaniantes(n);
    }
}
