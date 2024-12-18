package es.ujaen.dae.clubsocios.rest;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.*;
import es.ujaen.dae.clubsocios.rest.dto.*;
import es.ujaen.dae.clubsocios.seguridad.ServicioCredencialesUsuario;
import es.ujaen.dae.clubsocios.servicios.ServicioDirectivos;
import es.ujaen.dae.clubsocios.servicios.ServicioSocios;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/club")
public class ControladorActividades {

    @Autowired
    ServicioDirectivos servicioDirectivos;

    @Autowired
    ServicioSocios servicioSocios;

    @Autowired
    Mapeador mapeador;

    @Autowired
    ServicioCredencialesUsuario servicioCredencialesUsuario;

    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    @ExceptionHandler({ConstraintViolationException.class, ActividadInvalida.class})
    public void mapeadoExcepcionConstraintViolationException() {}


    @PostMapping("/usuarios")
    public ResponseEntity<Void> nuevoSocio(@RequestBody DUsuario dUsuario) {
        try {
            servicioDirectivos.crearNuevoSocio(mapeador.entidadNueva(dUsuario));
        } catch (UsuarioYaRegistrado ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/usuarios/{email}")
    public ResponseEntity<DUsuario> obtenerSocio(@PathVariable String email) {
        Optional<Usuario> usuario = servicioDirectivos.buscarUsuario(email);
        if (usuario.isEmpty()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        } else {
            return ResponseEntity.ok(mapeador.dto(usuario.get()));
        }
    }

    @GetMapping("/usuarios/{email}/solicitudes")
    public ResponseEntity<List<DSolicitud>> obtenerSolicitudesDeUsuario(@PathVariable String email) {
        Optional<Usuario> usuario = servicioDirectivos.buscarUsuario(email);
        if (usuario.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } else {
            List<Solicitud> solicitudes = usuario.get().getSolicitudes();
            return ResponseEntity.ok(solicitudes.stream().map(solicitud -> mapeador.dto(solicitud)).toList());
        }
    }


    @PostMapping("/actividades")
    public ResponseEntity<DActividad> nuevaActividad(@RequestBody DActividad dActividad) {
        // En caso de también fallar la comprobación manual (adicional a Bean Validation)
        // el exceptionHandler de esta clase responderá ante la excepción personalizada ActividadInvalida
        // devolviendo el mismo http status que con ConstraintViolation
        Actividad actividadCreada = servicioDirectivos.aniadirActividad(mapeador.entidadNueva(dActividad));
        // Se devuelve la actividad creada para disponer de su id
        return ResponseEntity.status(HttpStatus.CREATED).body(mapeador.dto(actividadCreada));
    }

    @GetMapping("/actividades/{id}")
    public ResponseEntity<DActividad> obtenerActividad(@PathVariable long id) {
        Optional<Actividad> actividad = servicioDirectivos.obtenerActividadPorId(id);
        if (actividad.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } else {
            return ResponseEntity.ok(mapeador.dto(actividad.get()));
        }
    }

    @GetMapping("/actividades/{id}/solicitudes")
    public ResponseEntity<List<DSolicitud>> obtenerSolicitudesDeActividad(@PathVariable long id, Principal usuarioAutenticado) {
        Optional<Actividad> actividad = servicioDirectivos.obtenerActividadPorId(id);
        if (actividad.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } else {
            List<Solicitud> resultado;
            boolean esDirectivo = servicioCredencialesUsuario.loadUserByUsername(usuarioAutenticado.getName())
                    .getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_DIRECCION"));

            if (esDirectivo) {
                // Si el usuario autenticado es directivo, se devuelven todas las solicitudes de la actividad
                // Se recogen desde el objeto Actividad, que tiene la relación completa
                resultado = actividad.get().getSolicitudes();
            } else {
                resultado = servicioSocios.obtenerSolicitudDeActividad(usuarioAutenticado.getName(), actividad.get().getId());
            }
            return ResponseEntity.ok(
                    resultado.stream().map(solicitud -> mapeador.dto(solicitud)).toList()
            );
        }
    }

    // El directivo usará este endpoint para asignar automáticamente las solicitudes de una actividad
    // Es un PUT sin cuerpo, sólo con la llamada
    @PutMapping("/actividades/{id}/solicitudes")
    public ResponseEntity<Void> revisarSolicitudes(@PathVariable long id) {
        Optional<Actividad> actividad = servicioDirectivos.obtenerActividadPorId(id);
        if (actividad.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } else {
            servicioDirectivos.revisarSolicitudes(actividad.get());
            return ResponseEntity.status(HttpStatus.OK).build();
        }
    }




    @GetMapping("/actividades")
    public ResponseEntity<List<DActividad>> obtenerActividadPorTemporada(@RequestParam(required = false) Integer temporada) {
        // Valor por defecto si no se especifica, es la temporada actual
        int temp = (temporada != null) ? temporada : LocalDate.now().getYear();
        List<Actividad> actividades = servicioSocios.obtenerActividadesTemporada(temp);
        return ResponseEntity.ok(actividades.stream().map(actividad -> mapeador.dto(actividad)).toList());
    }




    @PostMapping("/solicitudes")
    public ResponseEntity<DSolicitud> nuevaSolicitud(@RequestBody DSolicitud dSolicitud) {
        DSolicitud dSolicitudCreada;
        try {
            // Se devuelve en el cuerpo la solicitud creada para que se pueda saber su id
            Solicitud solicitud = servicioSocios.realizarSolicitud(dSolicitud.emailUsuario(), dSolicitud.idActividad(), dSolicitud.nAcompaniantes());
            dSolicitudCreada = mapeador.dto(solicitud);
        } catch (ActividadInvalida ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (SolicitudFueraPlazo ex) {
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY).build();
        } catch (SolicitudExistente ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.CREATED).body(dSolicitudCreada);
    }


    // Método para modificar los acompañantes o las plazas concedidas, según quién esté autenticado
    // (Socio modifica acompañantes, Directivo modifica plazas concedidas)
    @PutMapping("/solicitudes/{id}")
    public ResponseEntity<Void> modificarSolicitud(@PathVariable long id, @RequestBody DDetallesSolicitud dDetallesSolicitud, Principal usuarioAutenticado) {
        try {
            boolean esDirectivo = servicioCredencialesUsuario.loadUserByUsername(usuarioAutenticado.getName())
                    .getAuthorities().stream().anyMatch(a->a.getAuthority().equals("ROLE_DIRECCION"));

            if (esDirectivo) {
                // Si el usuario autenticado es directivo, sólo se modificará las plazas concedidas. El otro campo se ignora
                servicioDirectivos.aprobarSolicitud(id, dDetallesSolicitud.plazasConcedidas());
            } else {
                // Si es socio, sólo se modificará el número de acompañantes. El otro campo se ignora.
                servicioSocios.modificarAcompaniantesSolicitud(id, dDetallesSolicitud.nAcompaniantes());
            }

        } catch (SolicitudNoEncontrada ex) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (PlazasInsuficientes ex) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
        return ResponseEntity.status(HttpStatus.OK).build();
    }

}
