package es.ujaen.dae.clubsocios.repositorios;

import es.ujaen.dae.clubsocios.entidades.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Transactional
@Repository
public class RepositorioUsuarios {
    @PersistenceContext
    EntityManager em;
    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<Usuario> buscar(String email) {
        return Optional.ofNullable(em.find(Usuario.class, email));
    }

    public void guardarUsuario(Usuario usuario) {
        em.persist(usuario);
    }

    public Usuario actualizar(Usuario usuario) {
        return em.merge(usuario);
    }

}

