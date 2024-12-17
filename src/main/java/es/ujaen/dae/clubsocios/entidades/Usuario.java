package es.ujaen.dae.clubsocios.entidades;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;


import jakarta.persistence.*;
import jakarta.validation.constraints.*;


@Entity
public class Usuario {
    //Nombre del usuario
    @NotBlank
    private String nombre;

    //Apellidos del usuario
    @NotBlank
    private String apellidos;

    //Email del usuario
    @Email
    @Id
    private String email;

    //Teléfono del usuario
    @Pattern(regexp = "^(\\+34|0034|34)?[6789]\\d{8}$")
    private String telefono;

    //Contraseña del usuario
    @NotBlank
    private String password;

    //Rol del usuario
    private boolean rol;

    //Cuota pagada del usuario
    private boolean cuotaPagada;

    //Lista de las solicitudes del usuario
    @OneToMany(mappedBy = "solicitante", fetch = FetchType.LAZY)
    List<Solicitud> solicitudes;


    /**
     * @param nombre
     * @param apellidos
     * @param email
     * @param telefono
     * @param password
     * @param rol
     * @param cuotaPagada
     * @brief Constructor parametrizado de usuario
     */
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

    public Usuario() {
    }

    public String getEmail() {
        return email;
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

    /**
     *
     * @param solicitud
     * @brief Añade solicitud del usuario a la lista de solicitudes
     */

    public void addSolicitud(Solicitud solicitud){
        if(solicitud != null){
            solicitudes.add(solicitud);
        }
    }

    public List<Solicitud> getSolicitudes(){
        return solicitudes;
    }


    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombre) {
        this.nombre = nombre;
    }

    public String getApellidos() {
        return apellidos;
    }

    public void setApellidos(String apellidos) {
        this.apellidos = apellidos;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getTelefono() {
        return telefono;
    }

    public void setTelefono(String telefono) {
        this.telefono = telefono;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public void setRol(boolean rol) {
        this.rol = rol;
    }

    public void setCuotaPagada(boolean cuotaPagada) {
        this.cuotaPagada = cuotaPagada;
    }

    public void eliminarSolicitud(Solicitud solicitud){
        solicitudes.remove(solicitud);
    }


    /**
     *
     * @param o
     * @brief Operador que comprueba que un objeto es igual a otro
     * @return
     */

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
