package es.ujaen.dae.notificacionIncidencias.repositorios;

import es.ujaen.dae.notificacionIncidencias.entidades.TipoIncidencia;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
@Repository
public class RepositorioTipoIncidencia {
    @PersistenceContext
    private EntityManager em;

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public boolean existsByNombre(String nombre) {
        Long count = em.createQuery("select count(t) from TipoIncidencia t where t.nombre = :nombre", Long.class)
                .setParameter("nombre", nombre)
                .getSingleResult();
        return count != null && count > 0;
    }

    public TipoIncidencia save(TipoIncidencia tipo) {
        return em.merge(tipo);
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<TipoIncidencia> findById(Long id) {
        return Optional.ofNullable(em.find(TipoIncidencia.class, id));
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public boolean existsById(Long id) {
        return em.find(TipoIncidencia.class, id) != null;
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<TipoIncidencia> findAll() {
        return em.createQuery("select t from TipoIncidencia t", TipoIncidencia.class).getResultList();
    }

    public void delete(TipoIncidencia tipo) {
        TipoIncidencia m = em.contains(tipo) ? tipo : em.merge(tipo);
        em.remove(m);
    }
}

