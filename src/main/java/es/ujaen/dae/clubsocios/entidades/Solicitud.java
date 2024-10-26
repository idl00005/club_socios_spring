package es.ujaen.dae.clubsocios.entidades;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.OneToOne;
import jakarta.validation.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.beans.factory.annotation.Autowired;
import jakarta.persistence.Id;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 *
 * @author Ignacio Delgado Lobelle
 */
@Entity
public class Solicitud {
    // ID de la solicitud
    private static long idCounter = 0;
    @Id
    @GeneratedValue(strategy= GenerationType.IDENTITY)
    private long id;
    // Número de acompañantes
    @PositiveOrZero
    private int nAcompaniantes;

    private LocalDateTime fechaSolicitud;

    //Número de plazas que la dirección concede en caso de ser aprobada
    @PositiveOrZero
    private int plazasConcedidas;

    // Usuario que realiza la solicitud
    @NotNull
    @Valid
    @OneToOne
    private Usuario solicitante;
    // Actividad a la que se solicita asistir
    @NotNull
    @Valid
    @OneToOne
    private Actividad actividad;
    public Solicitud() {
        // Constructor vacío requerido por JPA
    }

    public Solicitud(int nAcompaniantes, @Valid Usuario solicitante, @Valid Actividad actividad){
        this.actividad = actividad;
        this.nAcompaniantes = nAcompaniantes;
        this.solicitante = solicitante;
        this.plazasConcedidas = 0;
        this.fechaSolicitud = LocalDateTime.now();
    }

    /**
     * @brief Genera un nuevo identificador único.
     * @return El nuevo identificador único generado como un valor de tipo long.
     */
    private static long generarId(){
        return ++idCounter;
    }

    /**
     * @brief Modifica el número de acompañantes.
     * @param n El número de acompañantes a agregar (puede ser negativo).
     */
    public void modificarAcompaniantes(int n){
        if(nAcompaniantes + n < 0){
            nAcompaniantes = 0;
        } else{
            nAcompaniantes += n;
        }
    }

    public long getId() {
        return id;
    }

    public int getNAcompaniantes() {
        return nAcompaniantes;
    }

    public Usuario getSolicitante() {
        return solicitante;
    }

    public Actividad getActividad() {
        return actividad;
    }

    public int getPlazasConcedidas() {
        return plazasConcedidas;
    }

    public void setPlazasConcedidas(int plazasConcedidas) {
        this.plazasConcedidas = plazasConcedidas;
    }

    public LocalDateTime getFechaSolicitud() {
        return fechaSolicitud;
    }
}
