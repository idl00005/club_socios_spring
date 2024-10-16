package es.ujaen.dae.clubsocios.entidades;

import jakarta.validation.constraints.*;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Component
@Validated
public class Actividad {

    private static long idCounter = 0;
    @PositiveOrZero
    private long id;

    @NotEmpty
    private String titulo;

    private String descripcion;
    @PositiveOrZero
    private int precio;
    @Positive
    private int temporada;

    @PositiveOrZero
    private int plazasDisponibles;

    @Future
    private LocalDate fechaCelebracion;

    @FutureOrPresent
    private LocalDate fechaIniInscripcion;

    @Future
    private LocalDate fechaFinInscripcion;
    private Map<Long,Solicitud> solicitudes;

    public Actividad(String titulo, String descripcion, int precio, int temporada, int plazasDisponibles,
            LocalDate fechaCelebracion, LocalDate fechaIniInscripcion, LocalDate fechaFinInscripcion) {
        this.id = ++idCounter;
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

    public Solicitud crearSolicitud(int nAcompaniantes, Usuario solicitante){
        Solicitud newSolicitud = new Solicitud(nAcompaniantes, solicitante, this);
        solicitudes.put(newSolicitud.getId(),newSolicitud);
        return newSolicitud;
    }

    public void aniadirSolicitud(int numAcompaniantes, Usuario solicitante){
        Solicitud solicitud = new Solicitud(numAcompaniantes, solicitante, this);
        solicitudes.put(solicitud.getId(), solicitud);
    }

    public void aniadirSolicitud(Solicitud solicitud){
        solicitudes.put(solicitud.getId(), solicitud);
    }

    public void eliminarSolicitud(long idSolicitud) {
        solicitudes.remove(idSolicitud);
    }

    /**
     * Comprobamos manualmente lo que Spring no puede validar mediante anotaciones.
     * Una reserva termina de ser válida si la fecha de inicio de inscripción es anterior a la de fin,
     * y también si la fecha de celebración es después del fin del plazo de inscripción.
     * @return true si la actividad es válida, false si no lo es
     */
    public boolean esValida() {
        return fechaIniInscripcion.isBefore(fechaFinInscripcion) && fechaCelebracion.isAfter(fechaFinInscripcion);
    }

    public long getId() {
        return id;
    }

    public String getTitulo() {
        return titulo;
    }

    public void setTitulo(String titulo) {
        this.titulo = titulo;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public int getPrecio() {
        return precio;
    }

    public void setPrecio(int precio) {
        this.precio = precio;
    }

    public int getTemporada() {
        return temporada;
    }

    public void setTemporada(int temporada) {
        this.temporada = temporada;
    }

    public int getPlazasDisponibles() {
        return plazasDisponibles;
    }

    public void setPlazasDisponibles(int plazasDisponibles) {
        this.plazasDisponibles = plazasDisponibles;
    }

    public LocalDate getFechaCelebracion() {
        return fechaCelebracion;
    }

    public void setFechaCelebracion(LocalDate fechaCelebracion) {
        this.fechaCelebracion = fechaCelebracion;
    }

    public LocalDate getFechaIniInscripcion() {
        return fechaIniInscripcion;
    }

    public void setFechaIniInscripcion(LocalDate fechaIniInscripcion) {
        this.fechaIniInscripcion = fechaIniInscripcion;
    }

    public LocalDate getFechaFinInscripcion() {
        return fechaFinInscripcion;
    }

    public void setFechaFinInscripcion(LocalDate fechaFinInscripcion) {
        this.fechaFinInscripcion = fechaFinInscripcion;
    }

    public ArrayList<Solicitud> getSolicitudes() {
        return solicitudes.values().stream().collect(ArrayList::new, ArrayList::add, ArrayList::addAll);
    }

    public List<Solicitud> getSolicitudesPorUsuario(Usuario usuario) {
        return solicitudes.values().stream()
                .filter(solicitud->
                        solicitud.getSolicitante().equals(usuario)
                )
                .collect(Collectors.toList());
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Actividad actividad = (Actividad) o;
        return id == actividad.id;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
