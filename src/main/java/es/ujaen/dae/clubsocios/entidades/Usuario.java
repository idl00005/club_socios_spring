package es.ujaen.dae.clubsocios.entidades;

import java.util.ArrayList;
import java.util.List;

public class Usuario {
    private String nombre;
    private String apellidos;
    private String email;
    private String telefono;
    private String password;
    private boolean rol;
    private boolean cuotaPagada;
    List<Solicitud> solicitudes;
    
    public Usuario(String nombre, String apellidos, String email, String telefono, String password, boolean rol,
            boolean cuotaPagada) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.password = password;
        this.rol = rol;
        this.cuotaPagada = cuotaPagada;
        solicitudes = new ArrayList<>();
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public void addSolicitud(Solicitud solicitud){
        solicitudes.add(solicitud);
    }

    public List<Solicitud> getSolicitudes(){
        return solicitudes;
    }
}
