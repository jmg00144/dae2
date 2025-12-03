package es.ujaen.dae.notificacionIncidencias.servicios;

import es.ujaen.dae.notificacionIncidencias.entidades.Incidencia;
import es.ujaen.dae.notificacionIncidencias.entidades.TipoIncidencia;
import es.ujaen.dae.notificacionIncidencias.entidades.Usuario;
import es.ujaen.dae.notificacionIncidencias.excepciones.ClienteRegistrado;
import es.ujaen.dae.notificacionIncidencias.excepciones.IncidenciaNoEncontrada;
import es.ujaen.dae.notificacionIncidencias.excepciones.IncidenciaNoValida;
import es.ujaen.dae.notificacionIncidencias.excepciones.TipoIncidenciaNoValida;
import es.ujaen.dae.notificacionIncidencias.repositorios.RepositorioIncidencia;
import es.ujaen.dae.notificacionIncidencias.repositorios.RepositorioTipoIncidencia;
import es.ujaen.dae.notificacionIncidencias.repositorios.RepositorioUsuario;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;

@Service
public class ServicioIncidencias {

    private final RepositorioUsuario usuarioRepo;
    private final RepositorioIncidencia incidenciaRepo;
    private final RepositorioTipoIncidencia tipoRepo;

    private static final Usuario administrador = new Usuario(
            "Admin", "Admin",
            java.sql.Date.valueOf(LocalDate.of(2000, 1, 1)),
            "Calle Admin", "000000000", "admin@gmail.com", "admin", "admin1234"
    );

    public ServicioIncidencias(RepositorioUsuario usuarioRepo,
                               RepositorioIncidencia incidenciaRepo,
                               RepositorioTipoIncidencia tipoRepo) {
        this.usuarioRepo = usuarioRepo;
        this.incidenciaRepo = incidenciaRepo;
        this.tipoRepo = tipoRepo;

        if (!usuarioRepo.existsByEmail(administrador.getEmail())) {
            usuarioRepo.save(administrador);
        }
    }

    public void registrarUsuario(Usuario usuario) {
        if (usuarioRepo.existsByEmail(usuario.getEmail()))
            throw new ClienteRegistrado();
        usuarioRepo.save(usuario);
    }

    public Optional<Usuario> login(@Email String email, String clave) {
        return usuarioRepo.findByEmail(email)
                .filter(u -> u.getClaveAcceso().equals(clave));
    }

    //Modificación de entidad gestionada, atomicidad en Repositorio
    public void cambiarClaveUsuario(Usuario usuarioActual, String nuevaClave) {
        if (nuevaClave == null || nuevaClave.isBlank())
            throw new ClienteRegistrado();

        Usuario u = usuarioRepo.findByEmail(usuarioActual.getEmail()).orElseThrow(ClienteRegistrado::new);
        u.setClaveAcceso(nuevaClave);
        usuarioRepo.save(u);
    }

    //Modificación de entidad gestionada, atomicidad en Repositorio
    public void actualizarDatosUsuario(Usuario usuarioActual, String nuevoNombre, String nuevosApellidos, Date nuevaFechaNacimiento, String nuevaDireccion, String nuevoTelefono, @Email String nuevoEmail) {
        Usuario u = usuarioRepo.findByEmail(usuarioActual.getEmail()).orElseThrow(ClienteRegistrado::new);
        if (u.equals(administrador))
            throw new ClienteRegistrado();

        u.setNombre(nuevoNombre);
        u.setApellidos(nuevosApellidos);
        u.setFechaNacimiento(nuevaFechaNacimiento);
        u.setDireccion(nuevaDireccion);
        u.setTelefono(nuevoTelefono);
        u.setEmail(nuevoEmail);
        usuarioRepo.save(u);
    }

    //Se asume que no es una única unidad atómica de negocio
    public Incidencia crearIncidencia(Usuario usuario, TipoIncidencia tipo, @NotBlank String descripcion, Incidencia.Localizacion localizacion) {
        // Validar que el usuario existe
        Usuario u = usuarioRepo.findByEmail(usuario.getEmail()).orElseThrow(IncidenciaNoValida::new);

        // Validar que el tipo de incidencia existe
       if (tipo.getId() == 0 || !tipoRepo.existsById(tipo.getId())) {
        throw new TipoIncidenciaNoValida();
     }

    // Proveer una localización por defecto no vacía para satisfacer las constraints de la entidad
    Incidencia incidencia = new Incidencia(0, tipo, java.sql.Date.valueOf(LocalDate.now()), descripcion, localizacion, Incidencia.Estado.PENDIENTE, u);
    return incidenciaRepo.save(incidencia);
    }

    //Modificación de entidad gestionada, atomicidad en Repositorio
    public void actualizarIncidencia(Incidencia incidencia, String nuevaDescripcion, Incidencia.Localizacion nuevaLocalizacion, Usuario usuarioActual) {
        if (incidencia == null)
            throw new IncidenciaNoEncontrada();

        Incidencia managed = incidenciaRepo.findById(incidencia.getId()).orElseThrow(IncidenciaNoEncontrada::new);

        if (!((managed.getUsuario().equals(usuarioActual) && managed.getEstado() == Incidencia.Estado.PENDIENTE)
                || usuarioActual.equals(administrador)))
            throw new IncidenciaNoValida();

        managed.setDescripcion(nuevaDescripcion);
        managed.setLocalizacion(nuevaLocalizacion);
        incidenciaRepo.save(managed);
    }

    //Modificación de entidad gestionada, atomicidad en Repositorio
    public void cambiarEstadoIncidencia(Incidencia incidencia, Incidencia.Estado nuevoEstado, Usuario usuarioActual) {
        if (incidencia == null)
            throw new IncidenciaNoEncontrada();

        if (!usuarioActual.equals(administrador))
            throw new IncidenciaNoValida();

        Incidencia managed = incidenciaRepo.findById(incidencia.getId()).orElseThrow(IncidenciaNoEncontrada::new);
        managed.setEstado(nuevoEstado);
        incidenciaRepo.save(managed);
    }

    //Lógica de negocio + delete. El delete es atómico en Repositorio
    public void eliminarIncidencia(Incidencia incidencia, Usuario usuarioActual) {
        if (incidencia == null)
            throw new IncidenciaNoEncontrada();

        Incidencia managed = incidenciaRepo.findById(incidencia.getId()).orElseThrow(IncidenciaNoEncontrada::new);

        if (!((managed.getUsuario().equals(usuarioActual) && managed.getEstado() == Incidencia.Estado.PENDIENTE)
                || usuarioActual.equals(administrador)))
            throw new IncidenciaNoValida();

        incidenciaRepo.delete(managed);
    }

    //Lógica de negocio + save. El save es atómico en Repositorio
    public void crearTipoIncidencia(TipoIncidencia nuevoTipo, Usuario usuarioActual) {
        if (!usuarioActual.equals(administrador) || tipoRepo.existsByNombre(nuevoTipo.getNombre()))
            throw new TipoIncidenciaNoValida();

        tipoRepo.save(nuevoTipo);
    }

    //Lógica de negocio + delete. El delete es atómico en Repositorio
    public void eliminarTipoIncidencia(TipoIncidencia tipoAEliminar, Usuario usuarioActual) {
        if (!usuarioActual.equals(administrador))
            throw new TipoIncidenciaNoValida();

        if (incidenciaRepo.existsByTipoIncidencia(tipoAEliminar))
            throw new TipoIncidenciaNoValida();

        tipoRepo.delete(tipoAEliminar);
    }

    //Simple lectura
    public Set<TipoIncidencia> listarTiposIncidencia(Usuario usuarioActual) {
        if (!usuarioActual.equals(administrador))
            throw new TipoIncidenciaNoValida();

        return Collections.unmodifiableSet(new HashSet<>(tipoRepo.findAll()));
    }

    // MANTENIDO @Transactional(readOnly = true): IMPRESCINDIBLE para Carga Perezosa (Lazy Loading).
    // Necesario para que los tests o la capa cliente puedan acceder a las relaciones de Incidencia.
    @Transactional(readOnly = true)
    public List<Incidencia> buscarPorUsuario(Usuario usuario) {
        return incidenciaRepo.findByUsuario(usuario);
    }

    // MANTENIDO @Transactional(readOnly = true): IMPRESCINDIBLE para Carga Perezosa (Lazy Loading).
    @Transactional(readOnly = true)
    public List<Incidencia> buscarPorTipo(TipoIncidencia tipo) {
        return incidenciaRepo.findByTipoIncidencia(tipo);
    }

    // MANTENIDO @Transactional(readOnly = true): IMPRESCINDIBLE para Carga Perezosa (Lazy Loading).
    @Transactional(readOnly = true)
    public List<Incidencia> buscarPorEstado(Incidencia.Estado estado) {
        return incidenciaRepo.findByEstado(estado);
    }

    // MANTENIDO @Transactional(readOnly = true): IMPRESCINDIBLE para Carga Perezosa (Lazy Loading).
    @Transactional(readOnly = true)
    public List<Incidencia> buscarPorTipoYEstado(TipoIncidencia tipo, Incidencia.Estado estado) {
        return incidenciaRepo.findByTipoIncidenciaAndEstado(tipo, estado);
    }
}
