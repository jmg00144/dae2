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

    // Usuario administrador por defecto (se persiste si no existe)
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

        // Asegurar existencia del administrador en la BD
        if (!usuarioRepo.existsByEmail(administrador.getEmail())) {
            usuarioRepo.save(administrador);
        }
    }

    // Registro de usuario
    public void registrarUsuario(Usuario usuario) {
        if (usuarioRepo.existsByEmail(usuario.getEmail()))
            throw new ClienteRegistrado();
        usuarioRepo.save(usuario);
    }

    // Login de usuario
    public Optional<Usuario> login(@Email String email, String clave) {
        return usuarioRepo.findByEmail(email)
                .filter(u -> u.getClaveAcceso().equals(clave));
    }

    // Cambiar clave de usuario
    @Transactional
    public void cambiarClaveUsuario(Usuario usuarioActual, String nuevaClave) {
        if (nuevaClave == null || nuevaClave.isBlank())
            throw new ClienteRegistrado();

        Usuario u = usuarioRepo.findByEmail(usuarioActual.getEmail()).orElseThrow(ClienteRegistrado::new);
        u.setClaveAcceso(nuevaClave);
        usuarioRepo.save(u); // opcional si la transacción gestiona la entidad
    }

    // Actualizar datos de usuario (solo usuarios estándar)
    @Transactional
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

    // Crear incidencia
    @Transactional
    public Incidencia crearIncidencia(Usuario usuario, TipoIncidencia tipo, @NotBlank String descripcion) {
        Usuario u = usuarioRepo.findByEmail(usuario.getEmail()).orElseThrow(IncidenciaNoValida::new);
        // Si el tipo no está persistido y no hay cascade, guardarlo primero
        if (tipo.getId() == null || !tipoRepo.existsById(tipo.getId())) {
            tipo = tipoRepo.save(tipo);
        }
        Incidencia incidencia = new Incidencia(null, tipo, java.sql.Date.valueOf(LocalDate.now()), descripcion, "", Incidencia.Estado.PENDIENTE, u);
        return incidenciaRepo.save(incidencia);
    }

    // Actualizar incidencia
    @Transactional
    public void actualizarIncidencia(Incidencia incidencia, String nuevaDescripcion, String nuevaLocalizacion, Usuario usuarioActual) {
        if (incidencia == null)
            throw new IncidenciaNoEncontrada();

        Incidencia managed = incidenciaRepo.findById(incidencia.getId()).orElseThrow(IncidenciaNoEncontrada::new);
        if (!((managed.getUsuario().equals(usuarioActual) && managed.getEstado() == Incidencia.Estado.PENDIENTE) || usuarioActual.equals(administrador)))
            throw new IncidenciaNoValida();

        managed.setDescripcion(nuevaDescripcion);
        managed.setLocalizacion(nuevaLocalizacion);
        incidenciaRepo.save(managed);
    }

    // Cambiar estado de incidencia
    @Transactional
    public void cambiarEstadoIncidencia(Incidencia incidencia, Incidencia.Estado nuevoEstado, Usuario usuarioActual) {
        if (incidencia == null)
            throw new IncidenciaNoEncontrada();

        if (!usuarioActual.equals(administrador))
            throw new IncidenciaNoValida();

        Incidencia managed = incidenciaRepo.findById(incidencia.getId()).orElseThrow(IncidenciaNoEncontrada::new);
        managed.setEstado(nuevoEstado);
        incidenciaRepo.save(managed);
    }

    // Eliminar incidencia
    @Transactional
    public void eliminarIncidencia(Incidencia incidencia, Usuario usuarioActual) {
        if (incidencia == null)
            throw new IncidenciaNoEncontrada();

        Incidencia managed = incidenciaRepo.findById(incidencia.getId()).orElseThrow(IncidenciaNoEncontrada::new);
        if (!((managed.getUsuario().equals(usuarioActual) && managed.getEstado() == Incidencia.Estado.PENDIENTE) || usuarioActual.equals(administrador)))
            throw new IncidenciaNoValida();

        incidenciaRepo.delete(managed);
    }

    // Añadir tipo de incidencia
    public void crearTipoIncidencia(TipoIncidencia nuevoTipo, Usuario usuarioActual) {
        if (!usuarioActual.equals(administrador) || tipoRepo.existsByNombre(nuevoTipo.getNombre()))
            throw new TipoIncidenciaNoValida();

        tipoRepo.save(nuevoTipo);
    }

    // Eliminar tipo de incidencia
    public void eliminarTipoIncidencia(TipoIncidencia tipoAEliminar, Usuario usuarioActual) {
        if (!usuarioActual.equals(administrador))
            throw new TipoIncidenciaNoValida();

        if (incidenciaRepo.existsByTipoIncidencia(tipoAEliminar))
            throw new TipoIncidenciaNoValida();

        tipoRepo.delete(tipoAEliminar);
    }

    // Listar tipos de incidencia (solo administrador)
    public Set<TipoIncidencia> listarTiposIncidencia(Usuario usuarioActual) {
        if (!usuarioActual.equals(administrador))
            throw new TipoIncidenciaNoValida();

        return Collections.unmodifiableSet(new HashSet<>(tipoRepo.findAll()));
    }

    // Buscar incidencias por usuario
    public List<Incidencia> buscarPorUsuario(Usuario usuario) {
        // Para asegurar relaciones cargadas, podríamos hacer una operación transaccional si hace falta
        return incidenciaRepo.findByUsuario(usuario);
    }

    // Buscar incidencias por tipo
    public List<Incidencia> buscarPorTipo(TipoIncidencia tipo) {
        return incidenciaRepo.findByTipoIncidencia(tipo);
    }
}
