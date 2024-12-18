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
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = ClubSocios.class)
@ActiveProfiles("test")
public class TestSolicitud {

    @Autowired
    ServicioSocios servicioSocios;

    @Autowired
    ServicioDirectivos servicioDirectivos;

    private Solicitud solicitud;
    private Usuario solicitante;
    private Actividad actividad;

    @BeforeEach
    public void setUp() {
        solicitante = new Usuario("nombre", "apellidos", "mail@prueba.es", "600000000", "password", true, true);
        servicioDirectivos.crearNuevoSocio(solicitante);

        // Crear y añadir una actividad
        actividad = new Actividad("titulo", "descripcion", 10, 2021, 10, LocalDate.of(2025, 1, 10),
                LocalDate.of(2024, 10, 20), LocalDate.of(2024, 12, 29));
        servicioDirectivos.aniadirActividad(actividad);

        // Realizar una solicitud con 2 acompañantes
        servicioSocios.realizarSolicitud(solicitante.getEmail(), actividad.getId(), 2);
        solicitud = servicioSocios.obtenerSolicitudes(solicitante).get(0);
    }

    @Test
    @DirtiesContext
    public void idValido() {
        Optional<Usuario> userLogin = servicioDirectivos.login("mail@prueba.es", "password");
        Solicitud solicitud = servicioSocios.obtenerSolicitudes(userLogin.get()).get(0);
        assertTrue(solicitud.getId() >= 1 && solicitud.getId() <= Integer.MAX_VALUE, "Solicitud id no está en un rango válido");
    }

    @Test
    @DirtiesContext
    public void solicitanteValido() {
        Optional<Usuario> userLogin = servicioDirectivos.login("mail@prueba.es", "password");
        Solicitud solicitud = servicioSocios.obtenerSolicitudes(userLogin.get()).get(0);
        assertNotNull(solicitud.getSolicitante(), "El usuario de la solicitud no debe ser nulo");
    }

    @Test
    @DirtiesContext
    public void nAcompaniantesValido() {
        Optional<Usuario> userLogin = servicioDirectivos.login("mail@prueba.es", "password");
        Solicitud solicitud = servicioSocios.obtenerSolicitudes(userLogin.get()).get(0);
        assertEquals(2, solicitud.getNAcompaniantes(), "Solicitud nAcompaniantes no tiene el valor esperado");
    }

    @Test
    @DirtiesContext
    public void modificarAcompaniantesValido() {
        Optional<Usuario> userLogin = servicioDirectivos.login("mail@prueba.es", "password");
        Solicitud soli = servicioSocios.obtenerSolicitudes(userLogin.get()).get(0);

        // Modificar los acompañantes a 3
        servicioSocios.modificarAcompaniantesSolicitud(soli.getId(), 3);
        assertEquals(3, servicioSocios.obtenerSolicitudes(userLogin.get()).get(0).getNAcompaniantes(),
                "Solicitud nAcompaniantes no tiene el valor esperado");

        // Intentar modificar con un valor negativo
        assertThatThrownBy(() -> servicioSocios.modificarAcompaniantesSolicitud(soli.getId(), -50)).isInstanceOf(ConstraintViolationException.class);

        // Comprobar que el número de acompañantes sigue siendo 3
        assertEquals(3, servicioSocios.obtenerSolicitudes(userLogin.get()).get(0).getNAcompaniantes(),
                "Solicitud nAcompaniantes no tiene el valor esperado después de un intento de valor negativo");
    }
}
