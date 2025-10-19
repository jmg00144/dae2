package es.ujaen.dae.notificacionIncidencias.servicios;
import es.ujaen.dae.notificacionIncidencias.entidades.Incidencia;
import es.ujaen.dae.notificacionIncidencias.entidades.TipoIncidencia;
import es.ujaen.dae.notificacionIncidencias.excepciones.IncidenciaNoEncontrada;
import es.ujaen.dae.notificacionIncidencias.entidades.Usuario;
import es.ujaen.dae.notificacionIncidencias.excepciones.ClienteRegistrado;
import es.ujaen.dae.notificacionIncidencias.excepciones.IncidenciaNoValida;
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
    private static int idIncidencia = 1;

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
    public void eliminarIncidencia(int id) {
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

}
