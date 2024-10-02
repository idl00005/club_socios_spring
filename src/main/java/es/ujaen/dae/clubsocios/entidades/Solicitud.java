package es.ujaen.dae.clubsocios.entidades;

public class Solicitud {
    private static long id;
    private int nAcompaniantes;

    public Solicitud(int nAcompaniantes){
        this.id = generarId();
        this.nAcompaniantes = nAcompaniantes;
    }

    private static long generarId(){
        return ++id;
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

    public static long getId() {
        return id;
    }

    public int getnAcompaniantes() {
        return nAcompaniantes;
    }

    
}
