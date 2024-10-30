package es.ujaen.dae.clubsocios.entidades;

import es.ujaen.dae.clubsocios.app.ClubSocios;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = ClubSocios.class)
public class TestSolicitud {
    private Solicitud solicitud;
    @BeforeEach
    public void setUp() {
        Usuario solicitante = new Usuario("nombre", "apellidos", "email", "telefono", "password", true, true);
        Actividad actividad = new Actividad("titulo", "descripcion", 10, 2021, 10, null, null, null);
        actividad.aniadirSolicitud(new Solicitud(2, solicitante, actividad));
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
    public void modificarAcompaniantesValido() {
        solicitud.modificarAcompaniantes(1);
        assertEquals(3, solicitud.getNAcompaniantes(), "Solicitud nAcompaniantes no tiene el valor esperado");
        solicitud.modificarAcompaniantes(-50);
        assertEquals(0, solicitud.getNAcompaniantes(), "Solicitud nAcompaniantes no tiene el valor esperado");
    }
}
