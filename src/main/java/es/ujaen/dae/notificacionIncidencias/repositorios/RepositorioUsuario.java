package es.ujaen.dae.notificacionIncidencias.repositorios;

import es.ujaen.dae.notificacionIncidencias.entidades.Usuario;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Repository
@Transactional
public class RepositorioUsuario {

    @PersistenceContext
    private EntityManager em;

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<Usuario> findByEmail(String email) {
        try {
            Usuario u = em.createQuery("select u from Usuario u where u.email = :email", Usuario.class)
                    .setParameter("email", email)
                    .getSingleResult();
            return Optional.ofNullable(u);
        } catch (NoResultException e) {
            return Optional.empty();
        }
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public boolean existsByEmail(String email) {
        Long count = em.createQuery("select count(u) from Usuario u where u.email = :email", Long.class)
                .setParameter("email", email)
                .getSingleResult();
        return count != null && count > 0;
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public Optional<Usuario> findById(String id) {
        return Optional.ofNullable(em.find(Usuario.class, id));
    }

    @Transactional(propagation = Propagation.SUPPORTS, readOnly = true)
    public boolean existsById(String id) {
        return em.find(Usuario.class, id) != null;
    }

    public Usuario save(Usuario usuario) {
        return em.merge(usuario);
    }

    public void delete(Usuario usuario) {
        Usuario m = em.contains(usuario) ? usuario : em.merge(usuario);
        em.remove(m);
    }
}
