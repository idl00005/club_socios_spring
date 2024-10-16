package es.ujaen.dae.clubsocios.servicios;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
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
    private final Map<String, Usuario> socios = new HashMap<>();

    public void crearNuevoSocio(@Valid @NotNull Usuario usr){
            if(!socios.containsKey(usr.getEmail())){
                socios.put(usr.getEmail(), usr);
            }else{
                throw new UsuarioYaRegistrado();
            }
    }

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

    public void revisarSolicitudes(Usuario usuario, Actividad actividad){
        List<Solicitud>solicitudes = usuario.getSolicitudes();
        for(int i=0; i<solicitudes.size(); i++){
            Solicitud solicitud = solicitudes.get(i);
            if(usuario.isCuotaPagada()){
                Actividad act = solicitud.getActividad();
                if(actividades.get(act.getId())!=null && actividades.get(act.getId()).getPlazasDisponibles()>0){
                    usuario.addActividadInscrita(actividad);
                }
            }
        }
    }
}
