package es.ujaen.dae.notificacionIncidencias.servicios;
import es.ujaen.dae.notificacionIncidencias.entidades.Incidencia;
import es.ujaen.dae.notificacionIncidencias.entidades.TipoIncidencia;
import es.ujaen.dae.notificacionIncidencias.excepciones.IncidenciaNoEncontrada;
import es.ujaen.dae.notificacionIncidencias.entidades.Usuario;
import es.ujaen.dae.notificacionIncidencias.excepciones.ClienteRegistrado;
import es.ujaen.dae.notificacionIncidencias.excepciones.IncidenciaNoValida;
import es.ujaen.dae.notificacionIncidencias.excepciones.TipoIncidenciaNoValida;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;

import java.time.LocalDate;
import java.util.*;

@Service
@Validated
public class ServicioIncidencias {
    private final Map<Integer, Incidencia> incidencias = new TreeMap<>();
    private final Map<String, Usuario> usuarios = new TreeMap<>();
    private Set<TipoIncidencia> tiposIncidencia = new HashSet<>();
    private static int idIncidencia = 1;

    // Usuario administrador por defecto
    private static final Usuario administrador = new Usuario("Admin", "Admin", java.sql.Date.valueOf(LocalDate.of(2000, 1, 1)), "Calle Admin", "000000000", "admin@gmail.com", "admin", "admin1234"); 

    // Registro de usuario
    public void registrarUsuario(@Valid Usuario usuario) {
        if (usuarios.containsKey(usuario.getEmail()))
            throw new ClienteRegistrado();
        usuarios.put(usuario.getEmail(), usuario);
    }

    // Login de usuario
    public Optional<Usuario> login(@Email String email, String clave) {
        Usuario usuario = usuarios.get(email);
        return (usuario != null && usuario.getClaveAcceso().equals(clave)) ? Optional.of(usuario) : Optional.empty();
    }


    //Cambiar clave de usuario (solo para usuario administrador)
    public void cambiarClaveUsuario(@Email String email, String nuevaClave) {
        Usuario usuario = usuarios.get(email);
        if (usuario == null)
            throw new ClienteRegistrado();
        if (usuario.getLogin()== "admin") {
            usuario.setClaveAcceso(nuevaClave);
        }
        else {
            throw new ClienteRegistrado();
        }
    }

    // Crear incidencia
    public Incidencia crearIncidencia(@Valid Usuario usuario, @Valid TipoIncidencia tipo, @NotBlank String descripcion, @FutureOrPresent LocalDate fechaLimite) {
        if (!usuarios.containsKey(usuario.getEmail()))
            throw new IncidenciaNoValida();
        java.util.Date fechaIncidencia = java.sql.Date.valueOf(LocalDate.now());
        Incidencia incidencia = new Incidencia(idIncidencia++, tipo, fechaIncidencia, descripcion, "", Incidencia.Estado.PENDIENTE, usuario);
        incidencias.put(incidencia.getIdIncidencia(), incidencia);
        return incidencia;
    }

    // Actualizar incidencia
    public void actualizarIncidencia(int id, String nuevaDescripcion, String nuevaLocalizacion) {
        Incidencia incidencia = incidencias.get(id);
        if (incidencia == null)
            throw new IncidenciaNoEncontrada();
        incidencia.setDescripcionIncidencia(nuevaDescripcion);
        incidencia.setLocalizacionIncidencia(nuevaLocalizacion);
    }

    // Cambiar estado de incidencia
    public void cambiarEstadoIncidencia(int id, Incidencia.Estado nuevoEstado) {
        Incidencia incidencia = incidencias.get(id);
        if (incidencia == null)
            throw new IncidenciaNoEncontrada();
        incidencia.setEstadoIncidencia(nuevoEstado);
    }

    // Eliminar incidencia
    public void eliminarIncidencia(int id, Usuario usuarioActual) {
    // Buscar la incidencia
    Incidencia incidencia = incidencias.get(id);

    if (incidencia == null) { //Si la incidencia no existe
        throw new IncidenciaNoEncontrada();
    }

    // Verificar que el usuario sea el creador y que esta en estado PENDIENTE, o que el usuario sea el administrador
    if (!((incidencia.getUsuarioIncidencia().equals(usuarioActual)&& incidencia.getEstadoIncidencia() == Incidencia.Estado.PENDIENTE)|| usuarioActual.equals(administrador) )) {
    throw new IncidenciaNoValida();
    }


    // Si pasa todas las verificaciones, eliminar
    incidencias.remove(id);
    }

    // Buscar por usuario
    public List<Incidencia> buscarPorUsuario(@Valid Usuario usuario) {
        return incidencias.values().stream()
                .filter(i -> i.getUsuarioIncidencia().equals(usuario))
                .toList();
    }

    // Buscar por tipo
    public List<Incidencia> buscarPorTipo(@Valid TipoIncidencia tipo) {
        return incidencias.values().stream()
                .filter(i -> i.getTipoIncidencia().equals(tipo))
                .toList();
    }

    // Buscar por estado
    public List<Incidencia> buscarPorEstado(Incidencia.Estado estado) {
        return incidencias.values().stream()
                .filter(i -> i.getEstadoIncidencia() == estado)
                .toList();
    }

    //Añadir tipos de incidencia
    public void crearTipoIncidencia(TipoIncidencia nuevoTipo, Usuario usuarioActual){
    // Verificar que el usuario sea administrador y que no exista ya el tipo
    if (!usuarioActual.equals(administrador) || tiposIncidencia.contains(nuevoTipo)) {
        throw new TipoIncidenciaNoValida();
    }

    // Añadir el nuevo tipo
    tiposIncidencia.add(nuevoTipo);
    }

    //Eliminar tipos de incidencia
    public void eliminarTipoIncidencia(TipoIncidencia tipoAEliminar, Usuario usuarioActual) {
     // Verificar si el tipo está siendo usado en alguna incidencia
    boolean tipoEnUso = incidencias.values().stream()
            .anyMatch(incidencia -> incidencia.getTipoIncidencia().equals(tipoAEliminar));

    // Verificar que el usuario sea administrador y que el tipo no esté en uso
    if (tipoEnUso || !usuarioActual.equals(administrador))
    {
        throw new TipoIncidenciaNoValida();
    }

    // Eliminar el tipo
    tiposIncidencia.remove(tipoAEliminar);
}

}
