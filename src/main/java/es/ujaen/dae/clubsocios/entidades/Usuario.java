package es.ujaen.dae.clubsocios.entidades;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


import jakarta.validation.constraints.*;


public class Usuario {
    @NotBlank
    private String nombre;

    @NotBlank
    private String apellidos;

    @NotBlank
    private String email;

    @NotBlank @PositiveOrZero
    private String telefono;

    @NotBlank
    private String password;

    @NotBlank
    private boolean rol;

    @NotBlank
    private boolean cuotaPagada;
    List<Solicitud> solicitudes;
    List<Actividad>ActividadesInscritas;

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

    public String getNombre(){
        return nombre;
    }

    public String getApellidos(){
        return apellidos;
    }

    public String getTelefono(){
        return telefono;
    }

    public boolean isRol() {
        return rol;
    }

    public boolean isCuotaPagada() {
        return cuotaPagada;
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

    public List<Actividad>getActividadesInscritas(){
        return ActividadesInscritas;
    }

    public void addActividadInscrita(Actividad act){
        ActividadesInscritas.add(act);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Usuario usuario = (Usuario) o;
        return email.equals(usuario.email);
    }

    @Override
    public int hashCode() {
        return Objects.hash(email);
    }
}
