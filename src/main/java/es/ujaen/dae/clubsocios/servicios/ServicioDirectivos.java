package es.ujaen.dae.clubsocios.servicios;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Validated
@Service
public class ServicioDirectivos {
    Map<Long ,Actividad> actividades = new HashMap<>();
    Map<String,Usuario> directivo = new HashMap<>();
    @Autowired
    ServicioSocios servicioSocios;

    public void crearNuevoSocio(@Valid @NotNull Usuario usr){
            servicioSocios.nuevoSocio(usr);
    }

    public void aniadirActividad(@Valid Actividad actividad){
        if (!actividad.esValida()) {
            throw new ActividadInvalida();
        }
        actividades.put(actividad.getId(), actividad);
    }

    public void aniadirSolicitudEnActividad(long idActividad, @Valid Solicitud solicitud) {
        if (actividades.containsKey(idActividad)) {
            Actividad actividad = actividades.get(idActividad);

            actividad.aniadirSolicitud(solicitud);
            actividades.get(idActividad).aniadirSolicitud(solicitud.getNAcompaniantes(), solicitud.getSolicitante());
        }
    }

    public void eliminarSolicitudEnActividad(@NotNull Solicitud solicitud) {
        // Se elimina la solicitud de la actividad
        long idSolicitud = solicitud.getId();
        if (actividades.containsKey(idSolicitud)) {
            Actividad actividad = actividades.get(idSolicitud);
            // Liberamos las plazas que estaban ocupadas por esa solicitud
            actividad.setPlazasDisponibles(actividad.getPlazasDisponibles() + solicitud.getPlazasConcedidas());

            // Finalmente, eliminamos la solicitud
            actividad.eliminarSolicitud(solicitud.getId());
        }
    }

    public void eliminarSolicitudEnActividad(@NotNull Solicitud solicitud) {
        // Se elimina la solicitud de la actividad
        if (actividades.containsKey(solicitud.getActividad().getId())) {
            actividades.get(solicitud.getActividad().getId()).eliminarSolicitud(solicitud.getId());
        }
    }

    public boolean login(String email, String clave) {
        if (servicioSocios.buscarSocio(email) != null) {
            if (servicioSocios.buscarSocio(email).getPassword() == clave) {
                return true;
            } else {
                return false;
            }
        }
        return false;
    }

    public void revisarSolicitudes(Usuario usuario, Actividad actividad){
        List<Solicitud>solicitudes = usuario.getSolicitudes();
        for(int i=0; i<solicitudes.size(); i++){
            Solicitud solicitud = solicitudes.get(i);
            if(usuario.isCuotaPagada()){
                Actividad act = solicitud.getActividad();
                if(actividades.get(act.getId())!=null && actividades.get(act.getId()).getPlazasDisponibles()>0){
                }
            }
        }
    }
}
