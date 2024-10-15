package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import jakarta.validation.Valid;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Validated
@Service
public class ServicioSocios {
    private Map<String, Usuario> socios = new HashMap<>();

    public Usuario login(String email, String password){
        Usuario usuario = socios.get(email);
        if(usuario!=null){
            if(usuario.getPassword().equals(password)){
                return usuario;
            }
        }
        return null;
    }

    public void realizarSolicitud(@Valid Usuario usuario, @Valid Actividad actividad,@PositiveOrZero     int nAcompaniantes){
        if (!actividad.esValida()) {
            throw new ActividadInvalida();
        }
        Solicitud solicitud = actividad.crearSolicitud(nAcompaniantes, usuario);
        usuario.addSolicitud(solicitud);
    }

    public void nuevoSocio(Usuario usuario){
        if(usuario!=null){
            if(!socios.containsKey(usuario.getEmail())){
                socios.put(usuario.getEmail(), usuario);
            }else{
                throw new UsuarioYaRegistrado();
            }
        }
    }

    public Usuario buscarSocio(String email){
        if(socios.get(email)!=null){
            return socios.get(email);
        }
        return null;
    }

    public ArrayList<Actividad> visualizarActividades(Usuario u){
        ArrayList<Actividad> actividades = new ArrayList<>();
        for(Solicitud s: u.getSolicitudes()){
            actividades.add(s.getActividad());
        }
        return actividades;
    }

    public void modificarAcompaniantesSolicitud( Solicitud s, int n){
        if(s!=null){
            s.modificarAcompaniantes(n);
        }
    }
}
