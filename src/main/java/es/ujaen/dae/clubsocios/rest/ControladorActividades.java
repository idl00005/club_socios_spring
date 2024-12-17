package es.ujaen.dae.clubsocios.rest;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Usuario;
import es.ujaen.dae.clubsocios.excepciones.ActividadInvalida;
import es.ujaen.dae.clubsocios.excepciones.UsuarioYaRegistrado;
import es.ujaen.dae.clubsocios.rest.dto.DActividad;
import es.ujaen.dae.clubsocios.rest.dto.DUsuario;
import es.ujaen.dae.clubsocios.rest.dto.Mapeador;
import es.ujaen.dae.clubsocios.servicios.ServicioDirectivos;
import es.ujaen.dae.clubsocios.servicios.ServicioSocios;
import jakarta.validation.ConstraintViolationException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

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


    @PostMapping("/actividades")
    public ResponseEntity<Void> nuevaActividad(@RequestBody DActividad dActividad) {
        // En caso de también fallar la comprobación manual (adicional a Bean Validation)
        // el exceptionHandler de esta clase responderá ante la excepción personalizada ActividadInvalida
        // devolviendo el mismo http status que con ConstraintViolation
        servicioDirectivos.aniadirActividad(mapeador.entidadNueva(dActividad));
        return ResponseEntity.status(HttpStatus.CREATED).build();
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


    @GetMapping("/actividades")
    public ResponseEntity<List<DActividad>> obtenerActividadPorTemporada(@RequestParam(defaultValue = "2024") int temporada) {
        List<Actividad> actividades = servicioSocios.obtenerActividadesTemporada(temporada);
        return ResponseEntity.ok(actividades.stream().map(actividad -> mapeador.dto(actividad)).toList());
    }

}
