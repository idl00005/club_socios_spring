package es.ujaen.dae.clubsocios.entidades;

import es.ujaen.dae.clubsocios.app.ClubSocios;
import es.ujaen.dae.clubsocios.servicios.ServicioDirectivos;
import es.ujaen.dae.clubsocios.servicios.ServicioSocios;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = ClubSocios.class)

public class TestSolicitud {
    @Autowired
    ServicioSocios servicioSocios;
    @Autowired
    ServicioDirectivos servicioDirectivos;
    LocalDate inicioInscripcion = LocalDate.of(2024, 10, 20);
    LocalDate finInscripcion = LocalDate.of(2024, 10, 29);
    LocalDate fechaCelebracion = LocalDate.of(2025, 1, 10);
    private Solicitud solicitud;
    @BeforeEach
    public void setUp() {
        Usuario solicitante = new Usuario("nombre", "apellidos", "mail@prueba.es", "600000000", "password", true, true);
        servicioDirectivos.crearNuevoSocio(solicitante);
        Actividad actividad = new Actividad("titulo", "descripcion", 10, 2021, 10, fechaCelebracion, inicioInscripcion, finInscripcion);
        servicioDirectivos.aniadirActividad(actividad);
        servicioSocios.realizarSolicitud(solicitante,actividad,2);

        solicitud = servicioSocios.visualizarSolicitudes(solicitante).get(0);

    }
    @Test
    public void idValido() {
        assertTrue(solicitud.getId() >= 1 && solicitud.getId() <= Integer.MAX_VALUE, "Solicitud id no esta en un rango valido");
    }



    @Test
    public void nAcompaniantesValido() {
        assertEquals(2, solicitud.getNAcompaniantes(), "Solicitud nAcompaniantes no tiene el valor esperado");
    }

    @Test
    public void solicitanteValido() {
        Usuario usuario = solicitud.getSolicitante();
        assertNotNull(usuario, "El usuario de la solicitud no debe ser nulo");
    }

    @Test
    @DirtiesContext
    public void modificarAcompaniantesValido() {

        servicioSocios.modificarAcompaniantesSolicitud(solicitud,3);
        assertEquals(3, solicitud.getNAcompaniantes(), "Solicitud nAcompaniantes no tiene el valor esperado");
        servicioSocios.modificarAcompaniantesSolicitud(solicitud,-50);
        assertEquals(0, solicitud.getNAcompaniantes(), "Solicitud nAcompaniantes no tiene el valor esperado");
    }
}
