package es.ujaen.dae.clubsocios.entidades;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import static org.junit.jupiter.api.Assertions.*;


@SpringBootTest(classes = es.ujaen.dae.clubsocios.app.clubSocios.class)
public class TestUsuario {
    private Usuario usuario;
    @BeforeEach
    public void setUp() {
        Usuario solicitante = new Usuario("nombre", "apellidos", "email", "telefono", "password", true, true);
        Actividad actividad = new Actividad("titulo", "descripcion", 10, 2021, 10, null, null, null);
    }

    public void RolValido(){
        assertTrue(usuario.isRol(), "Usuario rol no tiene el valor esperado");
    }

}
