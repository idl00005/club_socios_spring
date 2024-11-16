package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.app.ClubSocios;
import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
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
	Usuario usuario;
	Actividad actividad;
	Usuario usuarioInvalido;

	@BeforeEach
	void prepararTest() {
		usuario = new Usuario("usuario1", "apellidos1", "usuario1@email.com", "661661661", "usuario1", false, true);
		servicioDirectivos.crearNuevoSocio(usuario);
		servicioDirectivos.crearNuevoSocio(new Usuario("usuario2", "apellidos2", "usuario2@email.com", "662662662", "usuario2", false, true));

		usuarioInvalido = new Usuario("pepe", "perez", "eMaIlINVALIDO", "6659", "clave", false, true);
		actividad = new Actividad("titulo", "descripcion", 10, 2021, 10, fechaCelebracion, inicioInscripcion, finInscripcion);
		servicioDirectivos.aniadirActividad(actividad);

	}
	@Test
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
		Usuario usuarioInvalido = new Usuario("pepe", "perez", "eMaIlINVALIDO", "6659", "clave", false, true);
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
		Optional<Usuario> logeado = servicioDirectivos.login(usuario.getEmail(),usuario.getPassword());
		Actividad actividadValida = servicioSocios.obtenerActividades().stream()
				.filter(a -> a.getId()==actividad.getId())
				.findFirst()
				.get();
		// Comprueba un usuario valido, actividad valida pero número de acompañantes invalidos
		assertThatThrownBy(() -> servicioSocios.realizarSolicitud(logeado.get(),actividadValida,-1)).isInstanceOf(ConstraintViolationException.class);
	}

	@Test
	@DirtiesContext
	void testObtenerSolicitudes() {
		Optional<Usuario> logeado = servicioDirectivos.login(usuario.getEmail(),usuario.getPassword());
		Actividad actividadValida = servicioSocios.obtenerActividades().stream()
				.filter(a -> a.getId()==actividad.getId())
				.findFirst()
				.get();
		assertEquals(0, servicioSocios.obtenerSolicitudes(usuario).size());
		servicioSocios.realizarSolicitud(logeado.get(),actividadValida,0);
		assertEquals(1, servicioSocios.obtenerSolicitudes(usuario).size());
	}

	@Test
	@DirtiesContext
	void testModificarAcompaniantesSolicitud() {
		Optional<Usuario> registrado = servicioDirectivos.login("usuario1@email.com", "usuario1");
		servicioSocios.realizarSolicitud(registrado.get(),actividad,3);

		Solicitud solicitud = servicioSocios.obtenerSolicitudes(registrado.get()).get(0);
		assertThatThrownBy( () -> servicioSocios.modificarAcompaniantesSolicitud(solicitud,-5)).isInstanceOf(ConstraintViolationException.class);
		assertEquals(3,solicitud.getNAcompaniantes());
		servicioSocios.modificarAcompaniantesSolicitud(solicitud,1);
		// Recuperamos la solicitud con el valor actualizado
		Optional<Solicitud> solicitudRecuperada= servicioSocios.obtenerSolicitudes(registrado.get()).stream()
				.filter(s -> s.getId() == solicitud.getId())
				.findFirst();
		assertEquals(1,solicitudRecuperada.get().getNAcompaniantes());
	}


}
