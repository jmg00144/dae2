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

@Repository
@Transactional
public class RepositorioIncidencia {

    @PersistenceContext
    private EntityManager em;

    // Guardar o actualizar incidencia
    public Incidencia save(Incidencia incidencia) {
        return em.merge(incidencia);
    }

    // Buscar por ID
    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<Incidencia> findById(Integer id) {
        return Optional.ofNullable(em.find(Incidencia.class, id));
    }

    // Eliminar incidencia
    public void delete(Incidencia incidencia) {
        Incidencia m = em.contains(incidencia) ? incidencia : em.merge(incidencia);
        em.remove(m);
    }

    // Buscar incidencias por usuario
    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Incidencia> findByUsuario(Usuario usuario) {
        return em.createQuery("select i from Incidencia i where i.usuario = :usuario", Incidencia.class)
                .setParameter("usuario", usuario)
                .getResultList();
    }

    // Buscar incidencias por tipo
    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Incidencia> findByTipoIncidencia(TipoIncidencia tipo) {
        return em.createQuery("select i from Incidencia i where i.tipoIncidencia = :tipo", Incidencia.class)
                .setParameter("tipo", tipo)
                .getResultList();
    }

    // Comprobar si existen incidencias de un tipo
    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public boolean existsByTipoIncidencia(TipoIncidencia tipo) {
        Long count = em.createQuery("select count(i) from Incidencia i where i.tipoIncidencia = :tipo", Long.class)
                .setParameter("tipo", tipo)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Incidencia> findByEstado(Incidencia.Estado estado) {
        return em.createQuery("SELECT i FROM Incidencia i WHERE i.estado = :estado", Incidencia.class)
                 .setParameter("estado", estado)
                 .getResultList();
    }


    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public List<Incidencia> findByTipoIncidenciaAndEstado(TipoIncidencia tipo, Incidencia.Estado estado) {
        return em.createQuery("SELECT i FROM Incidencia i WHERE i.tipoIncidencia = :tipo AND i.estado = :estado", Incidencia.class)
                .setParameter("tipo", tipo)
                .setParameter("estado", estado)
                .getResultList();
    }
}
