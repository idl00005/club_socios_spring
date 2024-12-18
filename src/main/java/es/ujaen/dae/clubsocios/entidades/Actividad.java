package es.ujaen.dae.clubsocios.entidades;

import es.ujaen.dae.clubsocios.excepciones.PlazasInsuficientes;
import es.ujaen.dae.clubsocios.excepciones.SolicitudExistente;
import es.ujaen.dae.clubsocios.excepciones.SolicitudFueraPlazo;
import es.ujaen.dae.clubsocios.excepciones.SolicitudNoEncontrada;
import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@Entity
public class Actividad {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private long id;
    @Version
    int version;

    @NotEmpty
    private String titulo;

    private String descripcion;

    @PositiveOrZero
    private int precio;

    @Positive
    private int temporada;

    @PositiveOrZero
    private int plazasDisponibles;

    private LocalDate fechaCelebracion;

    private LocalDate fechaIniInscripcion;

    private LocalDate fechaFinInscripcion;

    @OneToMany(mappedBy = "actividad")
    private List<Solicitud> solicitudes;

    public Actividad(String titulo, String descripcion, int precio, int temporada, int plazasDisponibles,
                     LocalDate fechaCelebracion, LocalDate fechaIniInscripcion, LocalDate fechaFinInscripcion) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.precio = precio;
        this.temporada = temporada;
        this.plazasDisponibles = plazasDisponibles;
        this.fechaCelebracion = fechaCelebracion;
        this.fechaIniInscripcion = fechaIniInscripcion;
        this.fechaFinInscripcion = fechaFinInscripcion;
        this.solicitudes = new ArrayList<>();
    }

    public Actividad(long id, String titulo, String descripcion, int precio, int temporada, int plazasDisponibles, LocalDate fechaCelebracion, LocalDate fechaIniInscripcion, LocalDate fechaFinInscripcion) {
        this.id = id;
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.precio = precio;
        this.temporada = temporada;
        this.plazasDisponibles = plazasDisponibles;
        this.fechaCelebracion = fechaCelebracion;
        this.fechaIniInscripcion = fechaIniInscripcion;
        this.fechaFinInscripcion = fechaFinInscripcion;
    }

    public Actividad() {
        // Constructor vacío requerido por JPA
    }

    /**
     * Crea una nueva solicitud para una actividad si el usuario solicitante no tiene ya una solicitud activa.
     * Si el usuario ya tiene una solicitud para esta actividad, lanza una excepción.
     *
     * @param nAcompaniantes Número de acompañantes que se unirán a la solicitud.
     * @param solicitante Usuario que realiza la solicitud.
     * @return La nueva solicitud creada.
     * @throws SolicitudExistente si el usuario ya tiene una solicitud para esta actividad.
     */
    public Solicitud crearSolicitud(int nAcompaniantes, Usuario solicitante){
        LocalDate now = LocalDate.now();
        if (fechaIniInscripcion.isAfter(now) || fechaFinInscripcion.isBefore(now)) {
            throw new SolicitudFueraPlazo();
        } else if (solicitante.solicitudes.stream().anyMatch(solicitud -> solicitud.getActividad().equals(this))){
            throw new SolicitudExistente();
        } else {
            Solicitud newSolicitud = new Solicitud(nAcompaniantes, solicitante, this);
            solicitante.addSolicitud(newSolicitud);
            if (solicitante.isCuotaPagada() && plazasDisponibles > 0) {
                newSolicitud.setPlazasConcedidas(1);
                plazasDisponibles--;
            }
            solicitudes.add(newSolicitud);
            return newSolicitud;
        }
    }

    /**
     * Elimina una solicitud existente del usuario solicitante para esta actividad.
     * Busca la solicitud en la lista de solicitudes del usuario y, si la encuentra, la elimina de ambas listas.
     *
     * @param solicitante Usuario que solicita la eliminación de su solicitud para esta actividad.
     */
    public void eliminarSolicitud(Usuario solicitante) {
        Solicitud solicitud;
        for( int i = 0; i < solicitante.getSolicitudes().size(); i++){
            if(solicitante.getSolicitudes().get(i).getActividad().equals(this)){
                solicitud = solicitante.getSolicitudes().get(i);
                solicitudes.remove(solicitud);
                solicitante.eliminarSolicitud(solicitud);
                break;
            }
        }
    }

    public void aprobarSolicitud( Solicitud solicitud, int cuantasPlazas) {

        // Si las plazas aprobadas son mayores a las plazas disponibles, se lanza excepción
        if (plazasDisponibles < cuantasPlazas) {
            throw new PlazasInsuficientes();
        }

        // Se aprueba la solicitud de la actividad (referencia)
        if(solicitudes.contains(solicitud)){
            int concedidas = cuantasPlazas;
            Solicitud sol = solicitudes.get(solicitudes.indexOf(solicitud));

            // Si el miembro ya estaba automáticamente aceptado, entonces se respeta su plaza
            if (sol.getPlazasConcedidas() == 1) {
                concedidas++;
            }
            solicitudes.get(solicitudes.indexOf(solicitud)).setPlazasConcedidas(concedidas);
        } else {
            throw new SolicitudNoEncontrada();
        }

        // Se actualizan las plazas disponibles de la actividad
        plazasDisponibles -= cuantasPlazas;
    }

    public void revisarSolicitudes(){

        Solicitud solicitud;
        // Primero se asigna a miembros corrientes al pago que se quedaron fuera por no haber plazas en ese momento.
        // Inicialmente, se asigna la única plaza del miembro principal (setPlazasConcedidas(1))
        // Se usa for clásico para que no pueda entrar si se verifica la segunda condición de parada
        for (int i = 0; i < solicitudes.size() && plazasDisponibles > 0; i++) {
            solicitud = solicitudes.get(i);
            if (solicitud.getPlazasConcedidas() == 0 && solicitud.getSolicitante().isCuotaPagada()) {
                solicitud.setPlazasConcedidas(1);
                plazasDisponibles--;
            }
        }

        // Después se asigna a miembros que se quedaron fuera por no tener la cuota pagada.
        // Inicialmente, se asigna la única plaza del miembro principal (setPlazasConcedidas(1))
        // Se usa for clásico para que no pueda entrar si se verifica la segunda condición de parada
        for (int i = 0; i < solicitudes.size() && plazasDisponibles > 0; i++) {
            solicitud = solicitudes.get(i);
            if (solicitud.getPlazasConcedidas() == 0) {
                solicitud.setPlazasConcedidas(1);
                plazasDisponibles--;
            }
        }

        // Si quedan plazas restantes, se asignará en varias rondas una plaza por solicitud, hasta agotar las plazas
        // disponibles.
        boolean quedanSolicitudes = true;

        // Estas solicitudes restantes se asignarán por fecha, por lo que la lista se ordenará por fecha de solicitud
        solicitudes.sort(Comparator.comparing(Solicitud::getFechaSolicitud));

        // Bucle while con una variable centinela que indica que sigue habiendo plazas solicitadas sin asignar
        while (quedanSolicitudes && plazasDisponibles > 0) {
            quedanSolicitudes = false;

            for (int i = 0; i < solicitudes.size() && plazasDisponibles > 0; i++) {
                solicitud = solicitudes.get(i);
                if (solicitud.getPlazasConcedidas() <= solicitud.getNAcompaniantes()) {
                    solicitud.setPlazasConcedidas(solicitud.getPlazasConcedidas() + 1);
                    plazasDisponibles--;

                    // Vuelvo a comprobar si siguen quedando interesados en participar, para que siga haciendo tandas
                    // de comprobación
                    if (solicitud.getPlazasConcedidas() <= solicitud.getNAcompaniantes()) {
                        quedanSolicitudes = true;
                    }
                }
            }
        }
    }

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

    public void setId(long id) {
        this.id = id;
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

    public List<Solicitud> getSolicitudes() {
        return new ArrayList<>(solicitudes);
    }


    public List<Solicitud> getSolicitudesPorUsuario(Usuario usuario) {
        return solicitudes.stream()
                .filter(solicitud -> solicitud.getSolicitante().equals(usuario))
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
