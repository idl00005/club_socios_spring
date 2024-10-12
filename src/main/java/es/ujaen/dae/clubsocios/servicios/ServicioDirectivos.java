package es.ujaen.dae.clubsocios.servicios;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.entidades.Actividad;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ServicioDirectivos {
    Map<Long ,Actividad> Actividades = new HashMap<>();
    Map<String,Usuario> directivo = new HashMap<>();
    ServicioSocios servicioSocios = new ServicioSocios();

    public void crearNuevoSocio(Usuario usr){
        if(usr!=null){
            servicioSocios.nuevoSocio(usr);
        }
    }

    public void aniadirActividad(Actividad actividad){
        if(actividad!=null){
            Actividades.put(actividad.getId(),actividad);
        }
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
                if(Actividades.get(act.getId())!=null && Actividades.get(act.getId()).getPlazasDisponibles()>0){
                    usuario.addActividadInscrita(actividad);
                }
            }
        }
    }
}
