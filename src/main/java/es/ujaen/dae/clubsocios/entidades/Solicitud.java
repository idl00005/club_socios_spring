package es.ujaen.dae.clubsocios.entidades;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

@Component
public class Solicitud {
    private static long idCounter = 0;
    private long id;
    private int nAcompaniantes;
    private final Usuario solicitante;

    @Autowired
    public Solicitud(int nAcompaniantes, Usuario solicitante){
        this.id = generarId();
        this.nAcompaniantes = nAcompaniantes;
        this.solicitante = solicitante;
    }

    private static long generarId(){
        return ++idCounter;
    }

    public void eliminarAcompaniantes(int n){
        if(nAcompaniantes <= n){
            nAcompaniantes = 0;
        } else {
            nAcompaniantes -= n;
        }
    }

    public void aniadirAcompaniantes(int n){
        nAcompaniantes += n;
    }

    public long getId() {
        return id;
    }

    public int getnAcompaniantes() {
        return nAcompaniantes;
    }

    
}
