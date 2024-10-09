package es.ujaen.dae.clubsocios.entidades;

import java.util.ArrayList;
import java.util.List;


import jakarta.validation.constraints.*;


public class Usuario {
    private String nombre;
    private String apellidos;
    private String email;

    @NotBlank @PositiveOrZero
    private String telefono;

    @NotBlank
    private String password;

    @NotBlank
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
