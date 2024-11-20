package es.ujaen.dae.clubsocios.servicios;

import es.ujaen.dae.clubsocios.app.ClubSocios;
import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.PlazasInsuficientes;
import es.ujaen.dae.clubsocios.excepciones.SolicitudFueraPlazo;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import es.ujaen.dae.clubsocios.repositorios.RepositorioActividades;
import jakarta.validation.ConstraintViolationException;
import org.hibernate.LazyInitializationException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Bean;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mail.SimpleMailMessage;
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

	// Fechas válidas para insertar actividades de prueba
	final LocalDate inicioInscripcion = LocalDate.of(2024, 10, 20);
	final LocalDate finInscripcion = LocalDate.of(2024, 12, 29);
	final LocalDate fechaCelebracion = LocalDate.of(2025, 1, 10);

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
		LocalDate finInscripcion2 = LocalDate.of(2024, 12, 20);
		Actividad actividadInvalida2 = new Actividad("actividad1", "descripcion", 13, 2024,
				5, fechaCelebracion, inicioInscripcion2, finInscripcion2);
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
		Actividad actividadActualizada = servicioDirectivos.obtenerActividadPorId(actividadValida.getId()).get();
		assertThat(actividadActualizada.getPlazasDisponibles()).isEqualTo(plazasIniciales - 1);
		servicioSocios.notificarEstadoSolicitud(usuarioValido);
	}
	@Test
	@DirtiesContext
	void testRealizarSolicitudFueraPlazo() {
		// Se prueba a hacer una solicitud para una actividad cuyo plazo de inscripción ha finalizado
		Actividad actividadFueraPlazo = new Actividad("fueraPlazo", "fueraPlazo", 2, 2024, 0, fechaCelebracion, LocalDate.of(2024, 1, 1), LocalDate.of(2024, 1, 2));
		servicioDirectivos.aniadirActividad(actividadFueraPlazo);

		assertThatThrownBy(() -> servicioSocios.realizarSolicitud(usuarioValido, actividadFueraPlazo, 0))
				.isInstanceOf(SolicitudFueraPlazo.class);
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
		Actividad actividadActualizada = servicioDirectivos.obtenerActividadPorId(actividadValida.getId()).get();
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
		Actividad actividadActualizada = servicioDirectivos.obtenerActividadPorId(actividadSinPlazas.getId()).get();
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

		// La actividad procedente del listado de actividades debe venir sin solicitudes por eficiencia
		assertThatThrownBy(() -> act.getSolicitudes()).isInstanceOf(LazyInitializationException.class);

		// Se llama a actividadConSolicitudes(act) para recuperar el objeto con las solicitudes asociadas a él
		Actividad actividadConSolicitudes = servicioDirectivos.actividadConSolicitudes(act);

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

	@Test
	@DirtiesContext
	void testNotificarEstado(){
		Usuario user = new Usuario("u1", "ap1", "u1@mail.com", "661661661", "password", false, true);
		Actividad act = new Actividad("QuincePlazas", "descripcion", 2, 2024, 15, fechaCelebracion, inicioInscripcion, finInscripcion);
		servicioDirectivos.crearNuevoSocio(user);
		servicioDirectivos.aniadirActividad(act);
		//Realizamos la solicitud de una actividad que se quedará en lista de espera
		Solicitud soli = servicioSocios.realizarSolicitud(user,act,3);
		servicioSocios.notificarEstadoSolicitud(user);

		//Actualizamos la solicitud para que así esta se encuentre inscrita
		servicioDirectivos.aprobarSolicitud(soli,2);
		servicioSocios.notificarEstadoSolicitud(user);
	}

	@Test
	@DirtiesContext
	void testNotificarEstadoFinal(){
		Usuario user = new Usuario("u1", "ap1", "u1@mail.com", "661661661", "password", false, true);
		Actividad act = new Actividad("Actividad 1", "descripcion", 2, 2024, 15, fechaCelebracion, inicioInscripcion, LocalDate.now());
		Actividad act2 = new Actividad("Actividad 2", "descripcion", 2, 2024, 10, fechaCelebracion, inicioInscripcion,LocalDate.now());
		servicioDirectivos.crearNuevoSocio(user);
		servicioDirectivos.aniadirActividad(act);
		servicioDirectivos.aniadirActividad(act2);

		//Realizamos varias solicitudes para actividad1, donde algunas estarán en lista de espera y otras inscritas.
		Solicitud soli = servicioSocios.realizarSolicitud(user,act,6);
		Solicitud soli2 = servicioSocios.realizarSolicitud(user,act,5);
		servicioDirectivos.aprobarSolicitud(soli2,4);
		Solicitud soli3 = servicioSocios.realizarSolicitud(user,act,2);

		//Realizamos varias solicitudes para actividad2, donde algunas estarán en lista de espera y otras inscritas.
		Solicitud soli4 = servicioSocios.realizarSolicitud(user,act2,9);
		servicioDirectivos.aprobarSolicitud(soli4,8);
		Solicitud soli5 = servicioSocios.realizarSolicitud(user,act2,9);

		servicioDirectivos.notificarEstadoFinalSolicitudes();

	}

}
