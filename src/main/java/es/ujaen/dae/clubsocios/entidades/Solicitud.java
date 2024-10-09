package es.ujaen.dae.clubsocios.entidades;

import es.ujaen.dae.clubsocios.excepciones.NAcompaniantesIncorrecto;
import es.ujaen.dae.clubsocios.excepciones.SolicitudInvalida;
import jakarta.validation.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;
import org.springframework.validation.annotation.Validated;

import java.util.Set;

@Component
@Validated
public class Solicitud {
    private static Validator validator;
    static {
        ValidatorFactory factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }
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
    public Solicitud(int nAcompaniantes, Usuario solicitante, Actividad actividad){
        this.actividad = actividad;
        this.id = generarId();
        this.nAcompaniantes = nAcompaniantes;
        this.solicitante = solicitante;

        Set<ConstraintViolation<Solicitud>> violations = validator.validate(this);
        if (!violations.isEmpty()) {
            throw new SolicitudInvalida();
        }
    }

    private static long generarId(){
        return ++idCounter;
    }

    public void eliminarAcompaniantes( int n){
        Set<ConstraintViolation<Solicitud>> violations = validator.validateValue(Solicitud.class, "nAcompaniantes", n);
        if (!violations.isEmpty()) {
            throw new NAcompaniantesIncorrecto();
        }

        if(nAcompaniantes <= n){
            nAcompaniantes = 0;
        } else {
            nAcompaniantes -= n;
        }
    }

    public void aniadirAcompaniantes( int n){
        Set<ConstraintViolation<Solicitud>> violations = validator.validateValue(Solicitud.class, "nAcompaniantes", n);
        if (!violations.isEmpty()) {
            throw new NAcompaniantesIncorrecto();
        }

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

    public Actividad getActividad() {
        return actividad;
    }
}
