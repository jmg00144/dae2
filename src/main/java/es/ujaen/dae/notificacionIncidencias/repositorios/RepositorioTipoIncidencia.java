package es.ujaen.dae.notificacionIncidencias.repositorios;

import es.ujaen.dae.notificacionIncidencias.entidades.TipoIncidencia;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
@Transactional
public class RepositorioTipoIncidencia {

    @PersistenceContext
    private EntityManager em;

    public TipoIncidencia save(TipoIncidencia tipo) {
        return em.merge(tipo);
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<TipoIncidencia> findById(Integer id) {
        return Optional.ofNullable(em.find(TipoIncidencia.class, id));
    }

    public void delete(TipoIncidencia tipo) {
        TipoIncidencia m = em.contains(tipo) ? tipo : em.merge(tipo);
        em.remove(m);
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public boolean existsByNombre(String nombre) {
        Long count = em.createQuery("select count(t) from TipoIncidencia t where t.nombreTipoIncidencia = :nombre", Long.class)
                .setParameter("nombre", nombre)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public boolean existsById(Integer id) {
        return em.find(TipoIncidencia.class, id) != null;
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<TipoIncidencia> findAll() {
        return em.createQuery("select t from TipoIncidencia t", TipoIncidencia.class)
                .getResultList();
    }
}

