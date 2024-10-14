package es.ujaen.dae.clubsocios.servicios;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import jakarta.validation.Valid;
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
    ServicioSocios servicioSocios = new ServicioSocios();

    public void crearNuevoSocio(@Valid Usuario usr){
        if(usr!=null){
            servicioSocios.nuevoSocio(usr);
        }
    }

    public void aniadirActividad(@Valid Actividad actividad){
        if (!actividad.esValida()) {
            throw new ActividadInvalida();
        }
        actividades.put(actividad.getId(), actividad);
    }

    public boolean login(String email, String clave){
        if(servicioSocios.buscarSocio(email).getPassword()==clave){
            return true;
        }else{
            return false;
        }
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
