package es.ujaen.dae.clubsocios.repositorios;

import es.ujaen.dae.clubsocios.entidades.Actividad;
import es.ujaen.dae.clubsocios.entidades.Solicitud;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Transactional
@Repository
public class RepositorioActividades {
    @PersistenceContext
    EntityManager em;


    public void guardarActividad(Actividad actividad) {
        em.persist(actividad);
    }

    public void eliminarActividad(Actividad actividad) {
        em.remove(actividad);
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<Actividad> buscarActividadPorId(long id) {
        return Optional.ofNullable(em.find(Actividad.class, id));
    }

    public Actividad actualizarActividad(Actividad actividad) {
        return em.merge(actividad);
    }

    public Solicitud actualizarSolicitud(Solicitud solicitud) {
        return em.merge(solicitud);
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Long> obtenerIdsDeActividadesConFinDeInscripcion(LocalDate fechaFinInscripcion) {
        return em.createQuery(
                        "select a.id from Actividad a where a.fechaFinInscripcion = :fechaFinInscripcion", Long.class)
                .setParameter("fechaFinInscripcion", fechaFinInscripcion)
                .getResultList();
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Solicitud> obtenerSolicitudesDeUsuarioId(String usuarioId) {
        return em.createQuery("SELECT s FROM Solicitud s WHERE s.solicitante.id = :usuarioId", Solicitud.class)
                .setParameter("usuarioId", usuarioId)
                .getResultList();
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Solicitud> obtenerSolicitudDeUsuarioPorActividad(String idUsuario, long idActividad) {
        return em.createQuery("SELECT s FROM Solicitud s WHERE s.solicitante.id = :idUsuario AND s.actividad.id = :idActividad", Solicitud.class)
                .setParameter("idUsuario", idUsuario)
                .setParameter("idActividad", idActividad)
                .getResultList();
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<Solicitud> obtenerSolicitudPorId(long idSolicitud) {
        return Optional.ofNullable(
                em.find(Solicitud.class, idSolicitud)
        );
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Actividad> obtenerActividadesTemporada( int temporada){
        return em.createQuery("SELECT a FROM Actividad a WHERE a.temporada = :temporada",Actividad.class)
                .setParameter("temporada", temporada)
                .getResultList();
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = false)
    public Optional<Actividad> obtenerActividadPorId(long idActividad){
        return Optional.ofNullable(
                em.find(Actividad.class, idActividad)
        );
    }


    public void guardarSolicitud(Solicitud solicitud) {
        em.persist(solicitud);
    }

    public void eliminarSolicitud(Solicitud solicitud) {
        em.remove(solicitud);
    }

}
