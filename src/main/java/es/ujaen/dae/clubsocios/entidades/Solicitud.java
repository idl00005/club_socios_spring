package es.ujaen.dae.clubsocios.entidades;

import jakarta.validation.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

@Component
@Validated
public class Solicitud {
    private static long idCounter = 0;

    private final long id;
    @PositiveOrZero
    private int nAcompaniantes;
    @NotNull
    @Valid
    private final Usuario solicitante;

    @NotNull
    @Valid
    private final Actividad actividad;

    @Autowired
    public Solicitud(int nAcompaniantes, @Valid Usuario solicitante, @Valid Actividad actividad){
        this.actividad = actividad;
        this.id = generarId();
        this.nAcompaniantes = nAcompaniantes;
        this.solicitante = solicitante;
    }

    private static long generarId(){
        return ++idCounter;
    }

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
}
