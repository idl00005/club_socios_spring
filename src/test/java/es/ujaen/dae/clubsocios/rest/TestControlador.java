package es.ujaen.dae.clubsocios.rest;
import es.ujaen.dae.clubsocios.rest.dto.DActividad;
import es.ujaen.dae.clubsocios.rest.dto.DNAcompaniantes;
import es.ujaen.dae.clubsocios.rest.dto.DSolicitud;
import es.ujaen.dae.clubsocios.rest.dto.DUsuario;
import jakarta.annotation.PostConstruct;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.boot.web.client.RestTemplateBuilder;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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

        ResponseEntity<DUsuario> respuestaUsuario = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .getForEntity("/usuarios/{email}", DUsuario.class, usuario.email());
        assertThat(respuestaUsuario.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuestaUsuario.getBody().email()).isEqualTo(usuario.email());

        // Creamos una actividad

        LocalDate fechaCelebracion = LocalDate.of(2025, 1, 10);
        LocalDate inicioInscripcion = LocalDate.of(2024, 10, 20);
        LocalDate finInscripcion = LocalDate.of(2024, 12, 20);
        DActividad actividad = new DActividad(0, "actividad1", "descripcion", 13, 2024,
                5, fechaCelebracion, inicioInscripcion, finInscripcion);
        ResponseEntity<Void> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, Void.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<DActividad> actividadObtenida = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .getForEntity("/actividades/{id}", DActividad.class, 1);
        assertThat(actividadObtenida.getStatusCode()).isEqualTo(HttpStatus.OK);

        //Creamos una solicitud válida y comprobamos que se crea correctamente
        DSolicitud solicitudValida = new DSolicitud(0, 1, inicioInscripcion.atStartOfDay(), 0,usuario, actividadObtenida.getBody());
        ResponseEntity<Void> respuestaSolicitud = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .postForEntity("/solicitudes",solicitudValida, Void.class);
        assertThat(respuestaSolicitud.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<DUsuario> respuestaUsuario2 = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .getForEntity("/usuarios/{email}", DUsuario.class, usuario.email());
        assertThat(respuestaUsuario2.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(respuestaUsuario2.getBody().email()).isEqualTo(usuario.email());

        // Modificamos el número de acompañantes de la solicitud
        DNAcompaniantes nuevosAcompaniantes = new DNAcompaniantes(3);

        ResponseEntity<Void> respuestaPatch = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .exchange("/solicitudes/{id}/num_acompaniantes", HttpMethod.PUT, new HttpEntity<>(nuevosAcompaniantes),
                        Void.class, 1);
        assertThat(respuestaPatch.getStatusCode()).isEqualTo(HttpStatus.OK);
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
        ResponseEntity<Void> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, Void.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<DActividad> actividadObtenida = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .getForEntity("/actividades/{id}", DActividad.class, 1);
        assertThat(actividadObtenida.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Creamos una solicitud invalida con numero de acompañantes negativo y comprobamos que falla
        DSolicitud solicitudInvalida = new DSolicitud(1, -1, LocalDateTime.now(), 0,usuario, actividadObtenida.getBody());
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
        ResponseEntity<Void> respuestaActividad = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .postForEntity("/actividades", actividad, Void.class);
        assertThat(respuestaActividad.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        ResponseEntity<DActividad> actividadObtenida = restTemplate.withBasicAuth(ADMIN_MAIL, ADMIN_PASS)
                .getForEntity("/actividades/{id}", DActividad.class, 1);
        assertThat(actividadObtenida.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Se prueba a hacer una solicitud para una actividad cuyo plazo de inscripción ha finalizado
        DSolicitud solicitudInvalida2 = new DSolicitud(1, 1, LocalDateTime.now(), 0,usuario, actividadObtenida.getBody());
        ResponseEntity<Void> respuestaSolicitudInvalida2 = restTemplate.withBasicAuth(usuario.email(), usuario.password())
                .postForEntity("/solicitudes",solicitudInvalida2, Void.class);
        assertThat(respuestaSolicitudInvalida2.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    /*



    @Test
    @DirtiesContext
    void testModificarAcompaniantesSolicitud() {
        servicioSocios.realizarSolicitud(usuarioValido, actividadValida,3);

        Solicitud solicitud = servicioSocios.obtenerSolicitudes(usuarioValido).get(0);
        assertThatThrownBy( () -> servicioSocios.modificarAcompaniantesSolicitud(solicitud,-5)).isInstanceOf(ConstraintViolationException.class);
        assertEquals(3,solicitud.getNAcompaniantes());
        servicioSocios.modificarAcompaniantesSolicitud(solicitud,1);

        // Recuperamos la solicitud con el valor actualizado
        Optional<Solicitud> solicitudRecuperada= servicioSocios.obtenerSolicitudes(usuarioValido).stream()
                .filter(s -> s.getId() == solicitud.getId())
                .findFirst();
        assertEquals(1,solicitudRecuperada.get().getNAcompaniantes());
    }


    @Test
    @DirtiesContext
    void testObtenerActividades() {
        // Las actividades se encuentran cargadas (método prepararTest())
        List<Actividad> actividades = servicioSocios.obtenerActividadesTemporada(2024);

        assertThat(actividades).hasSize(2);
        assertThat(actividades.get(0).getId()).isEqualTo(1);
        assertThat(actividades.get(1).getId()).isEqualTo(2);
    }


    @Test
    @DirtiesContext
    void testObtenerActividadConSolicitudes() {
        // Las actividades se encuentran cargadas (método prepararTest())
        Actividad actividad = servicioSocios.obtenerActividadesTemporada(2024).get(0);

        // Se le añade una solicitud
        servicioSocios.realizarSolicitud(usuarioValido, actividad,0);
        final Actividad act = servicioSocios.obtenerActividadesTemporada(2024).get(0);

        // La actividad procedente del listado de actividades debe venir sin solicitudes por eficiencia
        assertThatThrownBy(() -> act.getSolicitudes()).isInstanceOf(LazyInitializationException.class);

        // Se llama a actividadConSolicitudes(act) para recuperar el objeto con las solicitudes asociadas a él
        Actividad actividadConSolicitudes = servicioDirectivos.obtenerActividadPorId(act.getId()).get();

        // Debe contener la solicitud que le hemos asociado anteriormente
        assertThat(actividadConSolicitudes.getSolicitudes()).hasSize(1);
        assertThat(actividadConSolicitudes.getSolicitudes().get(0).getSolicitante().getEmail().equals(usuarioValido.getEmail())).isTrue();
    }

    @Test
    @DirtiesContext
    void testObtenerActividadPorId() {
        servicioSocios.realizarSolicitud(usuarioValido, actividadValida, 2);
        Actividad actividad = servicioDirectivos.obtenerActividadPorId(actividadValida.getId()).get();

        // Se debe devolver la actividad
        assertThat(actividad.getId()).isEqualTo(1);

        // La actividad debe venir con la relación de solicitudes cargada
        assertThat(actividad.getSolicitudes().size()).isEqualTo(1);
    }


    @Test
    @DirtiesContext
    void testAprobarSolicitud() {
        int plazasIniciales = actividadValida.getPlazasDisponibles();

        // A tener el cuenta: quedan plazas libres y el socio tiene cuota pagada => Se le asigna automáticamente una plaza
        Solicitud solicitud = servicioSocios.realizarSolicitud(usuarioValido, actividadValida, 3);
        // Se aprueban 2 plazas adicionales
        servicioDirectivos.aprobarSolicitud(solicitud, 2);

        Actividad actividadActualizada =
                servicioDirectivos.obtenerActividadPorId(actividadValida.getId()).get();
        Solicitud solicitudActualizada = actividadActualizada.getSolicitudes().get(0);

        // Plazas iniciales menos las concedidas (2) menos la concedida automáticamente (1)
        assertThat(actividadActualizada.getPlazasDisponibles()).isEqualTo(plazasIniciales - 2 - 1);

        // La solicitud debe tener 3 plazas aprobadas: la automática y las 2 adicionales
        assertThat(solicitudActualizada.getPlazasConcedidas()).isEqualTo(3);
    }


    @Test
    @DirtiesContext
    void testAprobarSolicitudSinPlazas() {
        Actividad actividadSinPlazas = new Actividad("sinplazas", "sinplazas", 2, 2024, 0, fechaCelebracion, inicioInscripcion, finInscripcion);
        servicioDirectivos.aniadirActividad(actividadSinPlazas);

        Solicitud solicitud = servicioSocios.realizarSolicitud(usuarioValido, actividadSinPlazas, 2);

        // Se intenta aprobar solicitud
        assertThatThrownBy(() -> servicioDirectivos.aprobarSolicitud(solicitud, 2))
                .isInstanceOf(PlazasInsuficientes.class);

        Actividad actividadActualizada =
                servicioDirectivos.obtenerActividadPorId(actividadSinPlazas.getId()).get();
        Solicitud solicitudActualizada = actividadActualizada.getSolicitudes().get(0);

        // Las plazas disponibles deben seguir a 0
        assertThat(actividadActualizada.getPlazasDisponibles()).isEqualTo(0);

        // La solicitud debe seguir teniendo 0 plazas concedidas
        assertThat(solicitudActualizada.getPlazasConcedidas()).isEqualTo(0);
    }

    @Test
    @DirtiesContext
    void testRevisarSolicitudes() {
        Usuario u1CuotaPagada = new Usuario("u1", "ap1", "u1@mail.com", "661661661", "password", false, true);
        Usuario u2CuotaPagada = new Usuario("u2", "ap2", "u2@mail.com", "662662662", "password", false, true);
        Usuario u3CuotaPagada = new Usuario("u3", "ap3", "u3@mail.com", "663663663", "password", false, true);
        Usuario u4CuotaNoPagada = new Usuario("u4", "ap4", "u4@mail.com", "664664664", "password", false, false);
        Usuario u5CuotaNoPagada = new Usuario("u5", "ap5", "u5@mail.com", "665665665", "password", false, false);
        servicioDirectivos.crearNuevoSocio(u1CuotaPagada); servicioDirectivos.crearNuevoSocio(u2CuotaPagada);
        servicioDirectivos.crearNuevoSocio(u3CuotaPagada); servicioDirectivos.crearNuevoSocio(u4CuotaNoPagada);
        servicioDirectivos.crearNuevoSocio(u5CuotaNoPagada);


        Actividad actividad = new Actividad("QuincePlazas", "descripcion", 2, 2024, 15, fechaCelebracion, inicioInscripcion, finInscripcion);
        servicioDirectivos.aniadirActividad(actividad);


        Solicitud s1, s2, s3, s4, s5;														// Rondas		Total
        s1 = servicioSocios.realizarSolicitud(u1CuotaPagada, actividad, 1); 	// A 1				2
        s2 = servicioSocios.realizarSolicitud(u2CuotaPagada, actividad, 5); 	// A 1 1 1			4
        s3 = servicioSocios.realizarSolicitud(u3CuotaPagada, actividad, 2); 	// A 1 1			3
        s4 = servicioSocios.realizarSolicitud(u4CuotaNoPagada, actividad, 6); // 1 1 1			3
        s5 = servicioSocios.realizarSolicitud(u5CuotaNoPagada, actividad, 3); // 1 1 1			3


        // Primero se asigna a miembros corrientes al pago que se quedaron fuera por no haber plazas en ese momento.
        // Después se asigna a miembros que se quedaron fuera por no tener la cuota pagada.
        // Si quedan plazas restantes, se ordenan las solicitudes por fecha. Se asignará en varias rondas
        // una plaza por solicitud, hasta agotar las plaza disponibles.
        servicioDirectivos.revisarSolicitudes(actividad);

        Actividad actividadActualizada = servicioDirectivos.obtenerActividadPorId(actividad.getId()).get();
        List<Solicitud> solicitudesActualizadas = actividadActualizada.getSolicitudes();

        // No deben quedar plazas libres tras realizar las solicitudes
        assertThat(actividadActualizada.getPlazasDisponibles()).isEqualTo(0);

        assertThat(solicitudesActualizadas.get(0).getPlazasConcedidas()).isEqualTo(2); // s1 debe tener 2 concedidas
        assertThat(solicitudesActualizadas.get(1).getPlazasConcedidas()).isEqualTo(4); // s2 debe tener 4 concedidas
        assertThat(solicitudesActualizadas.get(2).getPlazasConcedidas()).isEqualTo(3); // s3 debe tener 3 concedidas
        assertThat(solicitudesActualizadas.get(3).getPlazasConcedidas()).isEqualTo(3); // s4 debe tener 3 concedidas
        assertThat(solicitudesActualizadas.get(4).getPlazasConcedidas()).isEqualTo(3); // s5 debe tener 3 concedidas

    }

    @Test
    @DirtiesContext
    void testRevisarSolicitudesAutomaticamente() {
        Usuario u1CuotaPagada = new Usuario("u1", "ap1", "u1@mail.com", "661661661", "password", false, true);
        Usuario u2CuotaPagada = new Usuario("u2", "ap2", "u2@mail.com", "662662662", "password", false, true);
        Usuario u3CuotaPagada = new Usuario("u3", "ap3", "u3@mail.com", "663663663", "password", false, true);
        Usuario u4CuotaNoPagada = new Usuario("u4", "ap4", "u4@mail.com", "664664664", "password", false, false);
        Usuario u5CuotaNoPagada = new Usuario("u5", "ap5", "u5@mail.com", "665665665", "password", false, false);
        servicioDirectivos.crearNuevoSocio(u1CuotaPagada); servicioDirectivos.crearNuevoSocio(u2CuotaPagada);
        servicioDirectivos.crearNuevoSocio(u3CuotaPagada); servicioDirectivos.crearNuevoSocio(u4CuotaNoPagada);
        servicioDirectivos.crearNuevoSocio(u5CuotaNoPagada);

        // Creamos una actividad que tenga como fecha de fin de inscripción el día anterior
        Actividad actividad = new Actividad("QuincePlazas", "descripcion", 2, 2024, 15, fechaCelebracion, inicioInscripcion, finInscripcion);
        servicioDirectivos.aniadirActividad(actividad);


        Solicitud s1, s2, s3, s4, s5;														// Rondas		Total
        s1 = servicioSocios.realizarSolicitud(u1CuotaPagada, actividad, 1); 	// A 1				2
        s2 = servicioSocios.realizarSolicitud(u2CuotaPagada, actividad, 5); 	// A 1 1 1			4
        s3 = servicioSocios.realizarSolicitud(u3CuotaPagada, actividad, 2); 	// A 1 1			3
        s4 = servicioSocios.realizarSolicitud(u4CuotaNoPagada, actividad, 6); // 1 1 1			3
        s5 = servicioSocios.realizarSolicitud(u5CuotaNoPagada, actividad, 3); // 1 1 1			3



        // Para la prueba modificaremos el dia de fin de incripción de la actividad a ayer
        Optional<Actividad> actividadActualizada = servicioDirectivos.obtenerActividadPorId(actividad.getId());
        servicioDirectivos.modFechaFinInscripcionActividad(actividadActualizada.get(), LocalDate.now().minusDays(1));

        // Primero se asigna a miembros corrientes al pago que se quedaron fuera por no haber plazas en ese momento.
        // Después se asigna a miembros que se quedaron fuera por no tener la cuota pagada.
        // Si quedan plazas restantes, se ordenan las solicitudes por fecha. Se asignará en varias rondas
        // una plaza por solicitud, hasta agotar las plaza disponibles.
        servicioDirectivos.asignarPlazasAutomaticamente();

        actividadActualizada = servicioDirectivos.obtenerActividadPorId(actividad.getId());
        List<Solicitud> solicitudesActualizadas = actividadActualizada.get().getSolicitudes();

        // No deben quedar plazas libres tras realizar las solicitudes
        assertThat(actividadActualizada.get().getPlazasDisponibles()).isEqualTo(0);

        assertThat(solicitudesActualizadas.get(0).getPlazasConcedidas()).isEqualTo(2); // s1 debe tener 2 concedidas
        assertThat(solicitudesActualizadas.get(1).getPlazasConcedidas()).isEqualTo(4); // s2 debe tener 4 concedidas
        assertThat(solicitudesActualizadas.get(2).getPlazasConcedidas()).isEqualTo(3); // s3 debe tener 3 concedidas
        assertThat(solicitudesActualizadas.get(3).getPlazasConcedidas()).isEqualTo(3); // s4 debe tener 3 concedidas
        assertThat(solicitudesActualizadas.get(4).getPlazasConcedidas()).isEqualTo(3); // s5 debe tener 3 concedidas
    }

*/
}
