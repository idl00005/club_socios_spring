package es.ujaen.dae.clubsocios.rest;
import es.ujaen.dae.clubsocios.rest.dto.*;
import jakarta.annotation.PostConstruct;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.*;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalDateTime;


import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(classes = es.ujaen.dae.clubsocios.app.ClubSocios.class, webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles(profiles = {"test"})
public class TestControlador {
    @LocalServerPort
    int localPort;

    TestRestTemplate restTemplate;

    final String ADMIN_MAIL = "admin@club.es";
    final String ADMIN_PASS = "admin";

    @PostConstruct
    void crearRestTemplateBuilder() {
        var restTemplateBuilder = new RestTemplateBuilder()
                .rootUri("http://localhost:" + localPort + "/club");

        restTemplate = new TestRestTemplate(restTemplateBuilder);
    }


    @Test
    @DirtiesContext
    public void testSeguridadAutenticacion() {

        DUsuario usuario = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        DUsuario usuario2 = new DUsuario("usu2", "usu2", "test2@test.test", "616616616", "password", false, true);

        // Al directivo se le debe permitir crear usuarios
        ResponseEntity<Void> respuesta = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);


        // Si un usuario normal (el que se ha añadido) intenta crear un usuario, debe dar FORBIDDEN
        respuesta = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .postForEntity("/usuarios", usuario2, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);


        // Un directivo puede crear más usuarios directivos los cuales podrán hacer operaciones normales de directivo
        // Es admin al tener el flag booleano "rol" a true
        DUsuario admin2 = new DUsuario("admin2", "admin2", "admin2@club.es", "611611611", "admin2", true, true);
        respuesta = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", admin2, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // A ese nuevo admin se le debe poder permitir hacer operaciones de dirección
        respuesta = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario2, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    @DirtiesContext
    public void testAniadirUsuarioInvalido() {
        // Usuario inválido
        DUsuario usuario = new DUsuario("usu1", "usu1", "correo_invalido", "65665665", "password", false, true);
        ResponseEntity<Void> respuesta = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }


    @Test
    @DirtiesContext
    public void testAniadirUsuarioExistente() {
        // Este usuario sí se registra
        DUsuario usuario = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        ResponseEntity<Void> respuesta = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Al intentar registrar el mismo usuario debe dar error
        respuesta = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }


    @Test
    @DirtiesContext
    public void testObtenerSocio() {
        DUsuario usuario = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        ResponseEntity<Void> respuesta = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<DUsuario> respuestaUsuario = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .getForEntity("/usuarios/{email}", DUsuario.class, usuario.email());
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuestaUsuario.getBody().email()).isEqualTo(usuario.email());
    }


    @Test
    @DirtiesContext
    void testAniadirActividadInvalida() {
        // Violamos la restricción de que la fecha de inicio de inscripción debe ser anterior a la de fin de inscripción.
        LocalDate fechaCelebracion = LocalDate.of(2025, 1, 10);
        LocalDate inicioInscripcion = LocalDate.of(2025, 10, 20);
        LocalDate finInscripcion = LocalDate.of(2024, 12, 20);
        DActividad actividadInvalida = new DActividad(0, "actividad1", "descripcion", 13, 2024,
                5, fechaCelebracion, inicioInscripcion, finInscripcion);

        ResponseEntity<Void> respuesta = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividadInvalida, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    @DirtiesContext
    void testModificarAcompaniantesSolicitud() {
        // Regitramos un usuario
        DUsuario usuario = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        ResponseEntity<Void> respuesta = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuesta.getStatusCode()).isEqualTo(HttpStatus.CREATED);


        // Creamos una actividad
        LocalDate fechaCelebracion = LocalDate.of(2025, 1, 10);
        LocalDate inicioInscripcion = LocalDate.of(2024, 10, 20);
        LocalDate finInscripcion = LocalDate.of(2024, 12, 20);
        DActividad actividad = new DActividad(0, "actividad1", "descripcion", 13, 2024,
                5, fechaCelebracion, inicioInscripcion, finInscripcion);
        ResponseEntity<DActividad> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, DActividad.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Al crear una actividad, se devuelve objeto que contiene su id para agilizar proximas consultas
        DActividad actividadCreada = respuestaActividad.getBody();


        //Creamos una solicitud válida y comprobamos que se crea correctamente
        DSolicitud solicitudValida = new DSolicitud(0, 1, inicioInscripcion.atStartOfDay(), 0,usuario.email(), actividadCreada.id());
        ResponseEntity<DSolicitud> respuestaSolicitud = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .postForEntity("/solicitudes",solicitudValida, DSolicitud.class);
        assertThat(respuestaSolicitud.getStatusCode()).isEqualTo(HttpStatus.CREATED);


        // Modificamos el número de acompañantes de la solicitud
        DDetallesSolicitud nuevosAcompaniantes = new DDetallesSolicitud(3, 0);

        ResponseEntity<DSolicitud> respuestaModificacion = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .exchange("/solicitudes/{id}", HttpMethod.PUT, new HttpEntity<>(nuevosAcompaniantes), DSolicitud.class, respuestaSolicitud.getBody().id());
        assertThat(respuestaModificacion.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Otenemos la solicitud modificada y comprobamos que el número de acompañantes es el correcto (con el objetivo de comprobar este método)
        ResponseEntity<DSolicitud[]> solicitudesObtenidasUsuario = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .getForEntity("/usuarios/{email}/solicitudes", DSolicitud[].class, usuario.email());
        assertThat(solicitudesObtenidasUsuario.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(solicitudesObtenidasUsuario.getBody()[0].nAcompaniantes()).isEqualTo(3);
    }

    @Test
    @DirtiesContext
    void testRealizarSolicitudInvalida() {
        // Regitramos un usuario
        DUsuario usuario = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        ResponseEntity<Void> respuestaUsuario = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Creamos una actividad
        LocalDate fechaCelebracion = LocalDate.of(2025, 1, 10);
        LocalDate inicioInscripcion = LocalDate.of(2024, 10, 20);
        LocalDate finInscripcion = LocalDate.of(2024, 12, 20);
        DActividad actividad = new DActividad(0, "actividad1", "descripcion", 13, 2024,
                5, fechaCelebracion, inicioInscripcion, finInscripcion);
        ResponseEntity<DActividad> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, DActividad.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Al crear una actividad, se devuelve objeto que contiene su id para agilizar proximas consultas
        DActividad actividadCreada = respuestaActividad.getBody();

        // Creamos una solicitud invalida con numero de acompañantes negativo y comprobamos que falla
        DSolicitud solicitudInvalida = new DSolicitud(1, -1, LocalDateTime.now(), 0,usuario.email(), actividadCreada.id());
        ResponseEntity<Void> respuestaSolicitudInvalida = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .postForEntity("/solicitudes",solicitudInvalida, Void.class);
        assertThat(respuestaSolicitudInvalida.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    @DirtiesContext
    void testRealizarSolicitudFueraDePlazo() {
        // Regitramos un usuario
        DUsuario usuario = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        ResponseEntity<Void> respuestaUsuario = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Creamos una actividad
        LocalDate fechaCelebracion = LocalDate.of(2026, 1, 10);
        LocalDate inicioInscripcion = LocalDate.of(2025, 10, 20);
        LocalDate finInscripcion = LocalDate.of(2025, 12, 20);
        DActividad actividad = new DActividad(0, "actividad1", "descripcion", 13, 2024,
                5, fechaCelebracion, inicioInscripcion, finInscripcion);
        ResponseEntity<DActividad> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, DActividad.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Al crear una actividad, se devuelve objeto que contiene su id para agilizar proximas consultas
        DActividad actividadCreada = respuestaActividad.getBody();

        // Se prueba a hacer una solicitud para una actividad fuera de plazo
        DSolicitud solicitudInvalida2 = new DSolicitud(1, 1, LocalDateTime.now(), 0,usuario.email(), actividadCreada.id());
        ResponseEntity<Void> respuestaSolicitudInvalida2 = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .postForEntity("/solicitudes",solicitudInvalida2, Void.class);
        assertThat(respuestaSolicitudInvalida2.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    @DirtiesContext
    void testObtenerActividades() {
        // Regitramos un usuario
        DUsuario usuario = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        ResponseEntity<Void> respuestaUsuario = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Creamos una actividad
        LocalDate fechaCelebracion = LocalDate.of(2026, 1, 10);
        LocalDate inicioInscripcion = LocalDate.of(2025, 10, 20);
        LocalDate finInscripcion = LocalDate.of(2025, 12, 20);
        DActividad actividad = new DActividad(0, "actividad1", "descripcion", 13, 2024,
                5, fechaCelebracion, inicioInscripcion, finInscripcion);
        ResponseEntity<DActividad> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, DActividad.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<DActividad[]> actividades = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .getForEntity("/actividades", DActividad[].class, 2024);
        assertThat(actividades.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(actividades.getBody()).hasSize(1);
    }

    @Test
    @DirtiesContext
    void testAprobarSolicitud() {
        DUsuario usuario = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        ResponseEntity<Void> respuestaUsuario = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Creamos una actividad
        LocalDate fechaCelebracion = LocalDate.of(2026, 1, 10);
        LocalDate inicioInscripcion = LocalDate.of(2024, 10, 20);
        LocalDate finInscripcion = LocalDate.of(2025, 12, 20);
        DActividad actividad = new DActividad(0, "actividad1", "descripcion", 13, 2024,
                10, fechaCelebracion, inicioInscripcion, finInscripcion);
        ResponseEntity<DActividad> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, DActividad.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Al crear una actividad, se devuelve objeto que contiene su id para agilizar proximas consultas
        DActividad actividadCreada = respuestaActividad.getBody();

        //Creamos una solicitud válida y comprobamos que se crea correctamente
        DSolicitud solicitudValida = new DSolicitud(0, 20, inicioInscripcion.atStartOfDay(), 0,usuario.email(), actividadCreada.id());
        ResponseEntity<DSolicitud> respuestaSolicitud = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .postForEntity("/solicitudes",solicitudValida, DSolicitud.class);
        assertThat(respuestaSolicitud.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // El administrador aprueba su solicitud
        DDetallesSolicitud plazasConcedidas = new DDetallesSolicitud(0,9);
        ResponseEntity<Void> respuestaAprobarSolicitud = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .exchange("/solicitudes/{id}", HttpMethod.PUT, new HttpEntity<>(plazasConcedidas), Void.class, respuestaSolicitud.getBody().id());
        assertThat(respuestaAprobarSolicitud.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Al no quedar plazas disponibles, se obtiene un conflicto al intentar aprobar la solicitud
        ResponseEntity<Void> respuestaAprobarSolicitudSinPlazas = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .exchange("/solicitudes/{id}", HttpMethod.PUT, new HttpEntity<>(plazasConcedidas), Void.class, respuestaSolicitud.getBody().id());
        assertThat(respuestaAprobarSolicitudSinPlazas.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);

        // Obtenemos la solicitud
        ResponseEntity<DSolicitud[]> solicitudesObtenidasUsuario = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .getForEntity("/usuarios/{email}/solicitudes", DSolicitud[].class, usuario.email());
        assertThat(solicitudesObtenidasUsuario.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Comprobamos que se han asignado las plazas correctamente
        assertThat(solicitudesObtenidasUsuario.getBody()[0].plazasConcedidas()).isEqualTo(10);
    }


    @Test
    @DirtiesContext
    void testObtenerSolicitudes() {
        // Creamos varios usuarios
        DUsuario usuario1 = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        ResponseEntity<Void> respuestaUsuario = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario1, Void.class);
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        DUsuario usuario2= new DUsuario("usu2", "usu2", "test2@test.test", "661678923", "password", false, true);
        ResponseEntity<Void> respuestaUsuario2 = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario2, Void.class);
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        DUsuario usuario3 = new DUsuario("usu3", "usu3", "test3@test.test", "657382433", "password", false, true);
        ResponseEntity<Void> respuestaUsuario3 = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario3, Void.class);
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Creamos una actividad
        LocalDate fechaCelebracion = LocalDate.of(2026, 1, 10);
        LocalDate inicioInscripcion = LocalDate.of(2024, 10, 20);
        LocalDate finInscripcion = LocalDate.of(2025, 12, 20);
        DActividad actividad = new DActividad(0, "actividad1", "descripcion", 13, 2024,
                10, fechaCelebracion, inicioInscripcion, finInscripcion);
        ResponseEntity<DActividad> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, DActividad.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);


        // Al crear una actividad, se devuelve objeto que contiene su id para agilizar proximas consultas
        DActividad actividadCreada = respuestaActividad.getBody();


        //Creamos varias solicitud válidas:
        // Solicitud 1 asociada a usuario 1
        DSolicitud solicitudValida = new DSolicitud(0, 2, inicioInscripcion.atStartOfDay(), 0,usuario1.email(), actividadCreada.id());
        ResponseEntity<DSolicitud> respuestaSolicitud1 = restTemplate.withBasicAuth(usuario1.email(), usuario1.password())
                .postForEntity("/solicitudes",solicitudValida, DSolicitud.class);
        assertThat(respuestaSolicitud1.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Solicitud 2 asociada a usuario 2
        solicitudValida = new DSolicitud(0, 3, inicioInscripcion.atStartOfDay(), 0,usuario2.email(), actividadCreada.id());
        ResponseEntity<DSolicitud> respuestaSolicitud2 = restTemplate.withBasicAuth(usuario2.email(), usuario2.password())
                .postForEntity("/solicitudes",solicitudValida, DSolicitud.class);
        assertThat(respuestaSolicitud2.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Solicitud 3 asociada a usuario 3
        solicitudValida = new DSolicitud(0, 1, inicioInscripcion.atStartOfDay(), 0,usuario3.email(), actividadCreada.id());
        ResponseEntity<DSolicitud> respuestaSolicitud = restTemplate.withBasicAuth(usuario3.email(), usuario3.password())
                .postForEntity("/solicitudes",solicitudValida, DSolicitud.class);
        assertThat(respuestaSolicitud.getStatusCode()).isEqualTo(HttpStatus.CREATED);


        // Cuando un admin llama al endpoint de /actividad/{id}/solicitudes, debe devolver todas las solicitudes registradas
        // para esa actividad
        ResponseEntity<DSolicitud[]> respuestaSolicitudes = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .getForEntity("/actividades/{id}/solicitudes", DSolicitud[].class, actividadCreada.id());
        assertThat(respuestaSolicitudes.getStatusCode()).isEqualTo(HttpStatus.OK);
        //Por lo tanto, debe devolver las 3 solicitudes de los distintos usuarios
        assertThat(respuestaSolicitudes.getBody().length).isEqualTo(3);


        // Cuando un socio llama al endpoint de /actividad/{id}/solicitudes, debe devolver sólo su solicitud registrada
        // para esa actividad
        respuestaSolicitudes = restTemplate.withBasicAuth(usuario1.email(), usuario1.password())
                .getForEntity("/actividades/{id}/solicitudes", DSolicitud[].class, actividadCreada.id());
        assertThat(respuestaSolicitudes.getStatusCode()).isEqualTo(HttpStatus.OK);
        //Por lo tanto, debe devolver su única solicitud en esa actividad
        assertThat(respuestaSolicitudes.getBody().length).isEqualTo(1);

    }

    @Test
    @DirtiesContext
    void testRevisarSolicitudes() {
        DUsuario usuario = new DUsuario("usu1", "usu1", "test@test.test", "656656656", "password", false, true);
        ResponseEntity<Void> respuestaUsuario = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/usuarios", usuario, Void.class);
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Creamos una actividad
        LocalDate fechaCelebracion = LocalDate.of(2026, 1, 10);
        LocalDate inicioInscripcion = LocalDate.of(2024, 10, 20);
        LocalDate finInscripcion = LocalDate.of(2025, 12, 20);
        DActividad actividad = new DActividad(0, "actividad1", "descripcion", 13, 2024,
                10, fechaCelebracion, inicioInscripcion, finInscripcion);
        ResponseEntity<DActividad> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, DActividad.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Al crear una actividad, se devuelve objeto que contiene su id para agilizar proximas consultas
        DActividad actividadCreada = respuestaActividad.getBody();

        //Creamos una solicitud válida y comprobamos que se crea correctamente
        DSolicitud solicitudValida = new DSolicitud(0, 20, inicioInscripcion.atStartOfDay(), 0,usuario.email(), actividadCreada.id());
        ResponseEntity<DSolicitud> respuestaSolicitud = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .postForEntity("/solicitudes",solicitudValida, DSolicitud.class);
        assertThat(respuestaSolicitud.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<Void> respuestaRevisarSolicitudes = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .exchange("/actividades/{id}/solicitudes", HttpMethod.PUT, null, Void.class, actividadCreada.id());
        assertThat(respuestaRevisarSolicitudes.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Obtenemos la solicitud
        ResponseEntity<DSolicitud[]> solicitudesObtenidasUsuario = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .getForEntity("/usuarios/{email}/solicitudes", DSolicitud[].class, usuario.email());
        assertThat(solicitudesObtenidasUsuario.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Comprobamos que se han asignado las plazas correctamente
        assertThat(solicitudesObtenidasUsuario.getBody()[0].plazasConcedidas()).isEqualTo(10);
    }
}
