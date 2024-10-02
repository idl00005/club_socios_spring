package es.ujaen.dae.clubsocios.entidades;

public class Usuario {
    private String nombre;
    private String apellidos;
    private String email;
    private String telefono;
    private String password;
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

    


}
