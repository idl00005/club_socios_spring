package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.app.ClubSocios;
import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import jakarta.validation.ConstraintViolationException;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(classes = ClubSocios.class)
@ActiveProfiles("test")
class TestServicios {

	@Autowired
	ServicioDirectivos servicioDirectivos;
	@Autowired
	private JdbcTemplate jdbcTemplate;
	@Autowired
	ServicioSocios servicioSocios;
	LocalDate inicioInscripcion = LocalDate.of(2024, 10, 20);
	LocalDate finInscripcion = LocalDate.of(2024, 10, 29);
	LocalDate fechaCelebracion = LocalDate.of(2025, 1, 10);

	// Usuario válido como atributo para probar en tests. Se cargará en prepararTest
	final Usuario usuarioValido = new Usuario("usuario1", "apellidos1", "usuario1@email.com", "661661661", "usuario1", false, true);

	// Actividad válida como atributo para probar en tests. Se cargará en prepararTest
	final Actividad actividadValida = new Actividad("titulo", "descripcion", 10, 2021, 10, fechaCelebracion, inicioInscripcion, finInscripcion);

	// Usuario inválido como atributo para probar en tests
	final Usuario usuarioInvalido = new Usuario("pepe", "perez", "eMaIlINVALIDO", "6659", "clave", false, true);

	@BeforeEach
	void prepararTest() {
		// Se añade el usuario válido y otro usuario
		servicioDirectivos.crearNuevoSocio(usuarioValido);
		servicioDirectivos.crearNuevoSocio(new Usuario("usuario2", "apellidos2", "usuario2@email.com", "662662662", "usuario2", false, true));

		// Se añade la actividad válida y otra actividad
		servicioDirectivos.aniadirActividad(actividadValida);
		Actividad act = new Actividad("titulo2", "descripcion2", 11, 2024, 18, fechaCelebracion, inicioInscripcion, finInscripcion);
		servicioDirectivos.aniadirActividad(act);

	}
	@Test
	@DirtiesContext
	public void testConnection() {
		// Comprueba si se establece correctamente la conexión con la base de datos
		Integer result = jdbcTemplate.queryForObject("SELECT 1", Integer.class);
		assertThat(result).isEqualTo(1);
	}

	@Test
	@DirtiesContext
	void testLogin() {
		// Usuario existente
		Optional<Usuario> registrado = servicioDirectivos.login("usuario1@email.com", "usuario1");
        assertEquals("usuario1@email.com",registrado.get().getEmail());

		// Usuario inexistente
		registrado = servicioDirectivos.login("inexistente@email.com", "noexiste");
		assertTrue(registrado.isEmpty());
	}

	@Test
	@DirtiesContext
	void testAniadirUsuarioInvalido() {
		// Usuario con email inválido
		assertThatThrownBy(() -> servicioDirectivos.crearNuevoSocio(usuarioInvalido)).isInstanceOf(ConstraintViolationException.class);
	}

	@Test
	@DirtiesContext
	void testAniadirUsuarioExistente() {
		// Usuario ya registrado (añadido en el primer método prepararTest())
		Usuario usuarioExistente = new Usuario("usuario1", "apellidos1", "usuario1@email.com", "661661661", "usuario1", false, true);
		assertThatThrownBy(() -> servicioDirectivos.crearNuevoSocio(usuarioExistente)).isInstanceOf(UsuarioYaRegistrado.class);
	}


	@Test
	@DirtiesContext
	void testAniadirActividadInvalida() {
		// Violamos la restricción de que la fecha de inicio de inscripción debe ser anterior a la de fin de inscripción.
		// Al no ser comprobado por Bean Validation, el método debe lanzar una excepción personalizada.
		LocalDate inicioInscripcion2 = LocalDate.of(2025, 10, 20);
		finInscripcion = LocalDate.of(2024, 12, 20);
		Actividad actividadInvalida2 = new Actividad("actividad1", "descripcion", 13, 2024,
				5, fechaCelebracion, inicioInscripcion2, finInscripcion);
		assertThatThrownBy(() -> servicioDirectivos.aniadirActividad(actividadInvalida2)).isInstanceOf(ActividadInvalida.class);
	}

	@Test
	@DirtiesContext
	void testRealizarSolicitudInvalida() {
		// Comprueba un usuario valido, actividad valida pero número de acompañantes invalidos
		assertThatThrownBy(() -> servicioSocios.realizarSolicitud(usuarioValido, actividadValida,-1)).isInstanceOf(ConstraintViolationException.class);
	}


	@Test
	@DirtiesContext
	void testRealizarSolicitud() {
		int plazasIniciales = actividadValida.getPlazasDisponibles();

		Solicitud solicitudRealizada = servicioSocios.realizarSolicitud(usuarioValido, actividadValida, 2);

		// Al tener el socio la cuota pagada y la actividad plazas disponibles, la solicitud debe tener una plaza asignada para él
		assertThat(solicitudRealizada.getPlazasConcedidas()).isEqualTo(1);

		// Se comprueba que de esa forma la actividad tiene una plaza menos que antes de realizar la solicitud
		Actividad actividadActualizada = servicioSocios.obtenerActividadPorId(actividadValida.getId()).get();
		assertThat(actividadActualizada.getPlazasDisponibles()).isEqualTo(plazasIniciales - 1);
	}

	@Test
	@DirtiesContext
	void testRealizarSolicitudSinCuotaPagada() {
		// Comprueba un usuario valido, actividad valida pero número de acompañantes invalidos
		int plazasIniciales = actividadValida.getPlazasDisponibles();

		// Se prueba a hacer una solicitud para un socio sin la cuota pagada
		Usuario socioSinCuotaPagada = new Usuario("socio99", "apellidos", "email@moroso.com", "623123123", "password", false, false);
		servicioDirectivos.crearNuevoSocio(socioSinCuotaPagada);

		Solicitud solicitudRealizada = servicioSocios.realizarSolicitud(socioSinCuotaPagada, actividadValida, 3);

		// Al no tener el socio la cuota pagada, aún habiendo plazas disponibles, la solicitud no debe tener asignada plaza para él
		assertThat(solicitudRealizada.getPlazasConcedidas()).isEqualTo(0);

		// La actividad debe tener el mismo número de plazas disponibles
		Actividad actividadActualizada = servicioSocios.obtenerActividadPorId(actividadValida.getId()).get();
		assertThat(actividadActualizada.getPlazasDisponibles()).isEqualTo(plazasIniciales);
	}

	@Test
	@DirtiesContext
	void testRealizarSolicitudSinPlazasDisponibles() {
		Actividad actividadSinPlazas = new Actividad("sinplazas", "sinplazas", 2, 2024, 0, fechaCelebracion, inicioInscripcion, finInscripcion);
		servicioDirectivos.aniadirActividad(actividadSinPlazas);

		Solicitud solicitudRealizada = servicioSocios.realizarSolicitud(usuarioValido, actividadSinPlazas, 2);

		// El socio tiene la cuota pagada pero la actividad no tiene plazas disponibles -> La solicitud no debe tener plaza concedida
		assertThat(solicitudRealizada.getPlazasConcedidas()).isEqualTo(0);

		// Se comprueba que de esa forma la actividad sigue teniendo 0 plazas disponibles
		Actividad actividadActualizada = servicioSocios.obtenerActividadPorId(actividadSinPlazas.getId()).get();
		assertThat(actividadActualizada.getPlazasDisponibles()).isEqualTo(0);
	}

	@Test
	@DirtiesContext
	void testObtenerSolicitudes() {
		assertEquals(0, servicioSocios.obtenerSolicitudes(usuarioValido).size());
		servicioSocios.realizarSolicitud(usuarioValido, actividadValida,0);
		assertEquals(1, servicioSocios.obtenerSolicitudes(usuarioValido).size());
	}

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
		List<Actividad> actividades = servicioSocios.obtenerActividades();

		assertThat(actividades).hasSize(2);
		assertThat(actividades.get(0).getId()).isEqualTo(1);
		assertThat(actividades.get(1).getId()).isEqualTo(2);
	}


	@Test
	@DirtiesContext
	void testObtenerActividadConSolicitudes() {
		// Las actividades se encuentran cargadas (método prepararTest())
		Actividad actividad = servicioSocios.obtenerActividades().get(0);

		// Se le añade una solicitud
		servicioSocios.realizarSolicitud(usuarioValido, actividad,0);
		final Actividad act = servicioSocios.obtenerActividades().get(0);

		// La actividad se debe devolver sin solicitudes por eficiencia
		assertThatThrownBy(() -> act.getSolicitudes()).isInstanceOf(LazyInitializationException.class);

		// Se llama a actividadConSolicitudes(act) para recuperar el objeto con las solicitudes asociadas a él
		Actividad actividadConSolicitudes = servicioDirectivos.actividadConSolicitudes(act);

		// Debe contener la solicitud que le hemos asociado anteriormente
		assertThat(actividadConSolicitudes.getSolicitudes()).hasSize(1);
		assertThat(actividadConSolicitudes.getSolicitudes().get(0).getSolicitante().getEmail().equals(usuarioValido.getEmail())).isTrue();
	}



}
