package es.ujaen.dae.clubsocios.entidades;

import es.ujaen.dae.clubsocios.excepciones.NAcompaniantesIncorrecto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TestSolicitud {
    private Solicitud solicitud;
    @BeforeEach
    public void setUp() {
        Usuario solicitante = new Usuario("nombre", "apellidos", "email", "telefono", "password", true, true);
        Actividad actividad = new Actividad(1, "titulo", "descripcion", 10, 2021, 10, null, null, null);
        actividad.crearSolicitud(2, solicitante);
        solicitud = actividad.getSolicitudes().get(0);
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
    public void eliminarAcompaniantesValido() {
        solicitud.eliminarAcompaniantes(1);
        assertEquals(1, solicitud.getNAcompaniantes(), "Solicitud nAcompaniantes no tiene el valor esperado");
        solicitud.eliminarAcompaniantes(3);
        assertEquals(0, solicitud.getNAcompaniantes(), "Solicitud nAcompaniantes no tiene el valor esperado");
        assertThrows(NAcompaniantesIncorrecto.class, () -> {
            solicitud.eliminarAcompaniantes(-1);
        }, "No debería ser posible eliminar un número negativo de acompañantes");
    }

    @Test
    public void aniadirAcompaniantesValido() {
        solicitud.aniadirAcompaniantes(1);
        assertEquals(3, solicitud.getNAcompaniantes(), "Solicitud nAcompaniantes no tiene el valor esperado");
        assertThrows(NAcompaniantesIncorrecto.class, () -> {
            solicitud.aniadirAcompaniantes(-1);
        }, "No debería ser posible añadir un número negativo de acompañantes");
    }
}
