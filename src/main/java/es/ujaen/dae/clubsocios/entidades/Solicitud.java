package es.ujaen.dae.clubsocios.entidades;

import es.ujaen.dae.clubsocios.excepciones.PlazasInsuficientes;
import es.ujaen.dae.clubsocios.repositorios.RepositorioActividades;
import es.ujaen.dae.clubsocios.repositorios.RepositorioUsuarios;
import es.ujaen.dae.clubsocios.servicios.ServicioSocios;
import jakarta.persistence.*;
import jakarta.validation.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDateTime;
import java.util.Objects;

/**
 *
 * @author Ignacio Delgado Lobelle
 */
@Entity
public class Solicitud {
    // ID de la solicitud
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
    @ManyToOne
    private Usuario solicitante;
    // Actividad a la que se solicita asistir
    @NotNull
    @Valid
    @ManyToOne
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

    public Solicitud(long id, int nAcompaniantes, LocalDateTime fechaSolicitud, int plazasConcedidas, Usuario solicitante, Actividad actividad) {
        this.id = id;
        this.nAcompaniantes = nAcompaniantes;
        this.fechaSolicitud = fechaSolicitud;
        this.plazasConcedidas = plazasConcedidas;
        this.solicitante = solicitante;
        this.actividad = actividad;
    }

    public void modnAcompaniantes(int nAcompaniantes) {
        this.nAcompaniantes = nAcompaniantes;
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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Solicitud solicitud = (Solicitud) o;
        return id == solicitud.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
