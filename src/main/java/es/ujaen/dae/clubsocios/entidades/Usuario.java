package es.ujaen.dae.clubsocios.entidades;


import jakarta.persistence.Entity;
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

    private boolean cuotaPagada;
    
    public Usuario(String nombre, String apellidos, String email, String telefono, String password, boolean rol,
            boolean cuotaPagada) {
        this.nombre = nombre;
        this.apellidos = apellidos;
        this.email = email;
        this.telefono = telefono;
        this.password = password;
        this.rol = rol;
        this.cuotaPagada = cuotaPagada;
    }

    public String nombre(){
        return nombre;
    }

    public String apellidos(){
        return apellidos;
    }

    public String email(){
        return email;
    }

    public String telefono(){
        return telefono;
    }

    public String password(){
        return password;
    }

    public boolean rol(){
        return rol;
    }

    public boolean cuotaPagada(){
        return cuotaPagada;
    }
    


}
