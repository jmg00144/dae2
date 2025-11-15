package es.ujaen.dae.notificacionIncidencias.repositorios;

import es.ujaen.dae.notificacionIncidencias.entidades.Incidencia;
import es.ujaen.dae.notificacionIncidencias.entidades.TipoIncidencia;
import es.ujaen.dae.notificacionIncidencias.entidades.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Transactional
@Repository
public class RepositorioIncidencia {
    @PersistenceContext
    private EntityManager em;

    public Incidencia save(Incidencia incidencia) {
        return em.merge(incidencia);
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<Incidencia> findById(Integer id) {
        return Optional.ofNullable(em.find(Incidencia.class, id));
    }

    public void delete(Incidencia incidencia) {
        Incidencia m = em.contains(incidencia) ? incidencia : em.merge(incidencia);
        em.remove(m);
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Incidencia> findByUsuario(Usuario usuario) {
        return em.createQuery("select i from Incidencia i where i.usuario = :usuario", Incidencia.class)
                .setParameter("usuario", usuario)
                .getResultList();
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Incidencia> findByTipoIncidencia(TipoIncidencia tipo) {
        return em.createQuery("select i from Incidencia i where i.tipoIncidencia = :tipo", Incidencia.class)
                .setParameter("tipo", tipo)
                .getResultList();
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public boolean existsByTipoIncidencia(TipoIncidencia tipo) {
        Long count = em.createQuery("select count(i) from Incidencia i where i.tipoIncidencia = :tipo", Long.class)
                .setParameter("tipo", tipo)
                .getSingleResult();
        return count != null && count > 0;
    }
}
