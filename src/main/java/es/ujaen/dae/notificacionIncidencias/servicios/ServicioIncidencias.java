package es.ujaen.dae.notificacionIncidencias.servicios;
import es.ujaen.dae.notificacionIncidencias.entidades.Incidencia;
import es.ujaen.dae.notificacionIncidencias.entidades.TipoIncidencia;
import es.ujaen.dae.notificacionIncidencias.excepciones.IncidenciaNoEncontrada;
import es.ujaen.dae.notificacionIncidencias.entidades.Usuario;
import es.ujaen.dae.notificacionIncidencias.excepciones.ClienteRegistrado;
import es.ujaen.dae.notificacionIncidencias.excepciones.IncidenciaNoValida;
import es.ujaen.dae.notificacionIncidencias.excepciones.TipoIncidenciaNoValida;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.*;

@Service
public class ServicioIncidencias {
    private final Map<Integer, Incidencia> incidencias = new TreeMap<>();
    private final Map<String, Usuario> usuarios = new TreeMap<>();
    private final Set<TipoIncidencia> tiposIncidencia = new HashSet<>();
    private static int idIncidencia = 1;


     // Usuario administrador por defecto
    private static final Usuario administrador = new Usuario("Admin", "Admin", java.sql.Date.valueOf(LocalDate.of(2000, 1, 1)), "Calle Admin", "000000000", "admin@gmail.com", "admin", "admin1234"); 



    // Registro de usuario
    public void registrarUsuario( Usuario usuario) {
        if (usuarios.containsKey(usuario.getEmail()))
            throw new ClienteRegistrado();
        usuarios.put(usuario.getEmail(), usuario);
    }

    // Login de usuario
    public Optional<Usuario> login(@Email String email, String clave) {
        Usuario usuario = usuarios.get(email);
        return (usuario != null && usuario.getClaveAcceso().equals(clave)) ? Optional.of(usuario) : Optional.empty();
    }

    //Cambiar clave de usuario (tanto para usuarios estándar como para el administrador)
    public void cambiarClaveUsuario(Usuario usuarioActual, String nuevaClave) {
        //Verificar que la nueva clave no esté vacía
        if(nuevaClave.isBlank())
            throw new ClienteRegistrado();
        
        //Si pasa las verificaciones, cambiar la clave
        usuarioActual.setClaveAcceso(nuevaClave);
       
    }

    //Actualizar datos de usuario (solo para usuarios estándar)
    public void actualizarDatosUsuario(Usuario usuarioActual, String nuevoNombre, String nuevosApellidos, Date nuevaFechaNacimiento, String nuevaDireccion, String nuevoTelefono, @Email String nuevoEmail) {
        //Verificar que el usuario esté registrado y que no sea el administrador
        if (!usuarios.containsKey(usuarioActual.getEmail()) || usuarioActual.equals(administrador))
            throw new ClienteRegistrado();
        
        //Si pasa las verificaciones, actualizamos los datos
        //1.Eliminamos la entrada antigua del mapa
        usuarios.remove(usuarioActual.getEmail());
        //2.Actualizamos los datos
        usuarioActual.setNombre(nuevoNombre);
        usuarioActual.setApellidos(nuevosApellidos);
        usuarioActual.setFechaNacimiento(nuevaFechaNacimiento);
        usuarioActual.setDireccion(nuevaDireccion);
        usuarioActual.setTelefono(nuevoTelefono);
        usuarioActual.setEmail(nuevoEmail);
        //3.Añadimos la entrada actualizada al mapa
        usuarios.put(nuevoEmail, usuarioActual);
    }

    // Crear incidencia
    public Incidencia crearIncidencia( Usuario usuario,  TipoIncidencia tipo, @NotBlank String descripcion) {
        if (!usuarios.containsKey(usuario.getEmail()))
            throw new IncidenciaNoValida();
        java.util.Date fechaIncidencia = java.sql.Date.valueOf(LocalDate.now());
        Incidencia incidencia = new Incidencia(idIncidencia++, tipo, fechaIncidencia, descripcion, "", Incidencia.Estado.PENDIENTE, usuario);
        incidencias.put(incidencia.getId(), incidencia);
        return incidencia;
    }

    // Actualizar incidencia
    public void actualizarIncidencia(Incidencia incidencia, String nuevaDescripcion, String nuevaLocalizacion, Usuario usuarioActual) {
        //verificar que la incidencia exista
       if (incidencia == null)
            throw new IncidenciaNoEncontrada();

        //Verificar que el usuario sea el creador de la incidencia y que esta este en estado PENDIENTE, o que el usuario sea el administrador
        if (!((incidencia.getUsuario().equals(usuarioActual) && incidencia.getEstado() == Incidencia.Estado.PENDIENTE)|| usuarioActual.equals(administrador) ))
            throw new IncidenciaNoValida();

        //Si pasa todas las verificaciones, actualizamos la incidencia    
        incidencia.setDescripcion(nuevaDescripcion);
        incidencia.setLocalizacion(nuevaLocalizacion);
    }

    // Cambiar estado de incidencia
    public void cambiarEstadoIncidencia(Incidencia incidencia, Incidencia.Estado nuevoEstado, Usuario usuarioActual) {
        //verificar que la incidencia exista
        if (incidencia == null)
            throw new IncidenciaNoEncontrada();
            
        //Verificar que el usuario sea el administrador
        if(!usuarioActual.equals(administrador))
            throw new IncidenciaNoValida();
    
        //Si pasa todas las verificaciones, cambiamos el estado    
        incidencia.setEstado(nuevoEstado);
    }

    // Eliminar incidencia
    public void eliminarIncidencia(Incidencia incidencia, Usuario usuarioActual) {
        //Si la incidencia no existe
        if (incidencia == null) 
            throw new IncidenciaNoEncontrada();
    

         // Verificar que el usuario sea el creador y que esta en estado PENDIENTE, o que el usuario sea el administrador
        if (!((incidencia.getUsuario().equals(usuarioActual) && incidencia.getEstado() == Incidencia.Estado.PENDIENTE)|| usuarioActual.equals(administrador) ))
            throw new IncidenciaNoValida();

        // Si pasa todas las verificaciones, eliminar
        incidencias.remove(incidencia.getId());
    }


    //Añadir tipos de incidencia
    public void crearTipoIncidencia(TipoIncidencia nuevoTipo, Usuario usuarioActual){
        // Verificar que el usuario sea administrador y que no exista ya el tipo
        if (!usuarioActual.equals(administrador) || tiposIncidencia.contains(nuevoTipo))
            throw new TipoIncidenciaNoValida();
    
        // Si pasa las verificaciones, añadir el tipo
        tiposIncidencia.add(nuevoTipo);
    }

    //Eliminar tipos de incidencia
    public void eliminarTipoIncidencia(TipoIncidencia tipoAEliminar, Usuario usuarioActual) {
        // Verificar si el tipo está siendo usado en alguna incidencia
        boolean tipoEnUso = incidencias.values().stream().anyMatch(incidencia -> incidencia.getTipoIncidencia().equals(tipoAEliminar));

        // Verificar que el usuario sea administrador y que el tipo no esté en uso
        if (!usuarioActual.equals(administrador) || tipoEnUso) 
            throw new TipoIncidenciaNoValida();

        // Si pasa las verificaciones, eliminar el tipo
        tiposIncidencia.remove(tipoAEliminar);
    }

    //Listar tipos de incidencia (solo para el administrador)
    public Set<TipoIncidencia> listarTiposIncidencia(Usuario usuarioActual) {
        // Verificar que el usuario sea administrador
        if (!usuarioActual.equals(administrador))
            throw new TipoIncidenciaNoValida();

        // Si pasa la verificación, devolver los tipos en un conjunto inmodificable
        return Collections.unmodifiableSet(tiposIncidencia);
    }

    // Buscar incidencias por usuario
    public List<Incidencia> buscarPorUsuario( Usuario usuario) {
        return incidencias.values().stream()
                .filter(i -> i.getUsuario().equals(usuario))
                .toList();
    }

    // Buscar incidencias por tipo
    public List<Incidencia> buscarPorTipo( TipoIncidencia tipo) {
        return incidencias.values().stream()
                .filter(i -> i.getTipoIncidencia().equals(tipo))
                .toList();
    }
    
}
