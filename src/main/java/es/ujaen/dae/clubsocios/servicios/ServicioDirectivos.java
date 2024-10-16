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
     * @brief Método que permite revisar las solicitudes y aprobar a aquellos socios que cumplan las condiciones
     * @param usuario
     * @param actividad
     */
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


    public void modificarAcompaniantesSolicitudUsuario(@NotNull Solicitud solicitud, int n){
        Usuario solicitante = socios.get(solicitud.getSolicitante().getEmail());
        solicitante.getSolicitudes().get(solicitante.getSolicitudes().indexOf(solicitud)).modificarAcompaniantes(n);
    }
}
