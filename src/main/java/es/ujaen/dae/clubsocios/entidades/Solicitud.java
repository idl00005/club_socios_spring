package es.ujaen.dae.clubsocios.entidades;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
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

    @Autowired
    public Solicitud(@PositiveOrZero int nAcompaniantes, @NotNull @Valid Usuario solicitante){
        this.id = generarId();
        this.nAcompaniantes = nAcompaniantes;
        this.solicitante = solicitante;
    }

    private static long generarId(){
        return ++idCounter;
    }

    public void eliminarAcompaniantes(@Positive int n){
        if(nAcompaniantes <= n){
            nAcompaniantes = 0;
        } else {
            nAcompaniantes -= n;
        }
    }

    public void aniadirAcompaniantes(@Positive int n){
        nAcompaniantes += n;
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

}
