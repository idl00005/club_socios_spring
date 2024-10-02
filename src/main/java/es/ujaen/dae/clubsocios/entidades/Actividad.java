package es.ujaen.dae.clubsocios.entidades;

import java.security.KeyStore.Entry;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

public class Actividad {
    private long id;
    private String titulo;
    private String descripcion;
    private int precio;
    private int temporada;
    private int plazasDisponibles;
    private LocalDate fechaCelebracion;
    private LocalDate fechaIniInscripcion;
    private LocalDate fechaFinInscripcion;
    private Map<Integer,Solicitud> solicitudes;

    public Actividad(long id, String titulo, String descripcion, int precio, int temporada, int plazasDisponibles,
            LocalDate fechaCelebracion, LocalDate fechaIniInscripcion, LocalDate fechaFinInscripcion) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.precio = precio;
        this.temporada = temporada;
        this.plazasDisponibles = plazasDisponibles;
        this.fechaCelebracion = fechaCelebracion;
        this.fechaIniInscripcion = fechaIniInscripcion;
        this.fechaFinInscripcion = fechaFinInscripcion;
        this.solicitudes = new HashMap<>();
    }

    public void crearSolicitud(int nAcompaniantes){
        Solicitud newSolicitud = new Solicitud(nAcompaniantes);
        //solicitudes.put(newSolicitud.getId(),newSolicitud);
    }
}
