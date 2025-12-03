package es.ujaen.dae.notificacionIncidencias.servicios;

import es.ujaen.dae.notificacionIncidencias.entidades.Incidencia;
import es.ujaen.dae.notificacionIncidencias.entidades.Incidencia.Localizacion;
import es.ujaen.dae.notificacionIncidencias.entidades.Incidencia.Estado;
import es.ujaen.dae.notificacionIncidencias.entidades.TipoIncidencia;
import es.ujaen.dae.notificacionIncidencias.entidades.Usuario;
import es.ujaen.dae.notificacionIncidencias.excepciones.ClienteRegistrado;
import es.ujaen.dae.notificacionIncidencias.excepciones.IncidenciaNoValida;
import es.ujaen.dae.notificacionIncidencias.excepciones.TipoIncidenciaNoValida;
import es.ujaen.dae.notificacionIncidencias.repositorios.RepositorioIncidencia;
import es.ujaen.dae.notificacionIncidencias.repositorios.RepositorioTipoIncidencia;
import es.ujaen.dae.notificacionIncidencias.repositorios.RepositorioUsuario;
import jakarta.validation.ConstraintViolationException;

import java.sql.Date;
import java.time.LocalDate;

import java.util.Optional;
import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;


@SpringBootTest(classes = es.ujaen.dae.notificacionIncidencias.app.NotificacionIncidencias.class)
@ActiveProfiles("test")
public class TestServicioIncidencias {

    @Autowired
    ServicioIncidencias servicio;

    @Autowired
    RepositorioUsuario usuarioRepo;

    @Autowired
    RepositorioTipoIncidencia tipoRepo;

    @Autowired
    RepositorioIncidencia incidenciaRepo;
    
    // El objeto administrador se obtiene en el setup, simulando el usuario inicial de la aplicación.
    private Usuario administrador;

    @BeforeEach
    void setup() {
        // Asumo que el servicio crea un administrador con estas credenciales al inicio.
        administrador = servicio.login("admin@gmail.com", "admin1234").orElse(null);
        assertThat(administrador).as("El administrador debe estar pre-cargado por el servicio.").isNotNull();
    }

    /**
     * Comprueba el registro de un nuevo usuario con datos válidos.
     * Es crucial que este test se ejecute de forma aislada para garantizar el commit.
     */
    @Test
    @DirtiesContext
    void testRegistrarUsuario_CasoValido() {
        // Caso válido: Registro de un usuario correcto
        String emailUsuarioValido = "pjaen@gmail.com";
        var usuarioValido = new Usuario("Pedro", "Jaén", Date.valueOf(LocalDate.of(1985, 5, 10)),
                "Av. de la Universidad", "611301114", emailUsuarioValido, "pjaen", "miClAvE");
        
        servicio.registrarUsuario(usuarioValido);

        // Aserción: Verificamos el estado de la BBDD buscando el usuario
        Optional<Usuario> usuarioPersistido = usuarioRepo.findByEmail(emailUsuarioValido);
        assertThat(usuarioPersistido).isPresent()
                .as("El usuario válido debe haber sido guardado correctamente.");
    }
    
    /**
     * Comprueba el registro de un usuario con datos inválidos que violan las constraints (ej: email mal formado).
     */
    @Test
    @DirtiesContext
    void testRegistrarUsuario_ConstraintViolation() {
        // Caso inválido: Email mal formado (pggmail.com no tiene @)
        var usuarioConDatosInvalidos = new Usuario("Pedro", "García", Date.valueOf(LocalDate.of(1990, 1, 1)),
                "Calle Falsa 123", "611301114", "pggmail.com", "pgarcia", "miClAvE");
        assertThatThrownBy(() -> servicio.registrarUsuario(usuarioConDatosInvalidos))
                .isInstanceOf(org.springframework.transaction.TransactionSystemException.class)
                .hasRootCauseInstanceOf(ConstraintViolationException.class);
    }

    /**
     * Comprueba que se lanza ClienteRegistrado al intentar registrar un usuario con un email ya existente.
     */
    @Test
    @DirtiesContext
    void testRegistrarUsuario_CasoRepetidoLanzaClienteRegistrado() {
        // Preparación: Registro exitoso del primer usuario
        String emailUsuarioExistente = "existente@gmail.com";
        var usuarioOriginal = new Usuario("Pedro", "Jaén", Date.valueOf(LocalDate.of(1985, 5, 10)),
                "Av. de la Universidad", "611301114", emailUsuarioExistente, "pjaen", "miClAvE");
        
        servicio.registrarUsuario(usuarioOriginal);
        // Verificación para asegurar que el usuario fue commiteado antes del siguiente paso.
        assertThat(usuarioRepo.findByEmail(emailUsuarioExistente)).isPresent(); 

        // Intento de registro con email ya existente
        var usuarioRepetido = new Usuario("Juan", "Pérez", Date.valueOf(LocalDate.of(1985, 5, 10)),
                "Av. Nueva", "699999999", emailUsuarioExistente, "juanpe", "otraClave");
        
        // Aserción: Debe lanzar ClienteRegistrado
        assertThatThrownBy(() -> servicio.registrarUsuario(usuarioRepetido))
                .isInstanceOf(ClienteRegistrado.class)
                .as("Debe lanzar ClienteRegistrado al intentar usar un email ya registrado, y no una excepción de BBDD.");
    }

    /**
     * Comprueba la funcionalidad de login.
     */
    @Test
    @DirtiesContext
    void testLoginUsuario() {
        String email = "juan.perez@test.com";
        String claveCorrecta = "password123";
        var usuarioARegistrar = new Usuario("Juan", "Pérez", Date.valueOf(LocalDate.of(1995, 1, 1)),
                "Calle Test", "611111111", email, "jperez", claveCorrecta);

        servicio.registrarUsuario(usuarioARegistrar);

        // 1. Login fallido: email incorrecto
        assertThat(servicio.login("otro@email.com", claveCorrecta))
                .isEmpty()
                .as("El login debe fallar con un email incorrecto.");

        // 2. Login fallido: clave incorrecta
        assertThat(servicio.login(email, "claveErronea"))
                .isEmpty()
                .as("El login debe fallar con una clave incorrecta.");

        // 3. Login exitoso
        Optional<Usuario> usuarioLogueado = servicio.login(email, claveCorrecta);
        assertThat(usuarioLogueado)
                .isPresent()
                .as("El login debe ser exitoso con credenciales correctas.");
        assertThat(usuarioLogueado.get().getEmail())
                .isEqualTo(email)
                .as("El email del usuario logueado debe coincidir.");
    }
    
    /**
     * Comprueba la creación y listado de tipos de incidencia.
     */
    @Test
    @DirtiesContext
    void testCrearYListarTipoIncidencia() {
        // 1. Preparación de un usuario normal
        String emailNormal = "normal@user.com";
        var usuarioNormal = new Usuario("Normal", "User", Date.valueOf(LocalDate.of(1990, 1, 1)),
                "Calle Normal", "600000000", emailNormal, "normal", "pass");
        servicio.registrarUsuario(usuarioNormal);
        Usuario usuarioNormalManaged = usuarioRepo.findByEmail(emailNormal).get();
        
        var tipoFalloRed = new TipoIncidencia(0, "Fallo de red", "Problemas de conectividad en el campus");
        
        // 2. Intento de creación por un usuario normal (debe fallar con TipoIncidenciaNoValida)
        assertThatThrownBy(() -> servicio.crearTipoIncidencia(tipoFalloRed, usuarioNormalManaged))
                .isInstanceOf(TipoIncidenciaNoValida.class)
                .as("Solo el administrador puede crear tipos de incidencia.");
                
        // 3. Creación por el administrador
        servicio.crearTipoIncidencia(tipoFalloRed, administrador);
        
        // Aserción: Verificamos el estado de la BBDD
        Set<TipoIncidencia> tiposListados = servicio.listarTiposIncidencia(administrador);
        assertThat(tiposListados).hasSize(1);
        assertThat(tiposListados).anyMatch(t -> t.getNombre().equals("Fallo de red"));

        // 4. Intento de creación repetida (debe fallar con TipoIncidenciaNoValida)
        var tipoRepetido = new TipoIncidencia(0, "Fallo de red", "Descripcion distinta");
        assertThatThrownBy(() -> servicio.crearTipoIncidencia(tipoRepetido, administrador))
                .isInstanceOf(TipoIncidenciaNoValida.class)
                .as("No se puede crear un tipo de incidencia con el mismo nombre.");
    }
    
    /**
     * Comprueba la eliminación de un tipo de incidencia.
     */
    @Test
    @DirtiesContext
    void testEliminarTipoIncidencia_ConYSinIncidencias() {
        // 1. Preparación: Crear tipos y usuarios
        Localizacion loc = new Localizacion(33.2, -7.5);
        var tipoLimpieza = new TipoIncidencia(0, "Limpieza", "Necesidad de limpieza");
        servicio.crearTipoIncidencia(tipoLimpieza, administrador);
        TipoIncidencia tipoLimpiezaManaged = servicio.listarTiposIncidencia(administrador).iterator().next(); // Obtenemos el objeto managed con ID

        String emailUsuario = "user_incidencia@test.com";
        var usuarioIncidencia = new Usuario("User", "One", Date.valueOf(LocalDate.of(1991, 2, 2)),
                "Calle Dos", "600000001", emailUsuario, "user1", "pass2");
        servicio.registrarUsuario(usuarioIncidencia);
        Usuario usuarioIncidenciaManaged = usuarioRepo.findByEmail(emailUsuario).get();

        // 2. Intento de eliminación por un usuario normal (debe fallar con TipoIncidenciaNoValida)
        assertThatThrownBy(() -> servicio.eliminarTipoIncidencia(tipoLimpiezaManaged, usuarioIncidenciaManaged))
                .isInstanceOf(TipoIncidenciaNoValida.class)
                .as("Solo el administrador puede eliminar tipos.");

        // 3. Intento de eliminación cuando existen incidencias asociadas (debe fallar con TipoIncidenciaNoValida)
        Incidencia incidenciaAsociada = servicio.crearIncidencia(usuarioIncidenciaManaged, tipoLimpiezaManaged, "Incidencia de limpieza de prueba", loc);

        assertThatThrownBy(() -> servicio.eliminarTipoIncidencia(tipoLimpiezaManaged, administrador))
                .isInstanceOf(TipoIncidenciaNoValida.class)
                .as("No se puede eliminar un tipo si tiene incidencias asociadas.");

        // 4. Eliminación exitosa: Borramos primero la incidencia y luego el tipo
        servicio.eliminarIncidencia(incidenciaAsociada, administrador); // El administrador puede eliminar la incidencia
        servicio.eliminarTipoIncidencia(tipoLimpiezaManaged, administrador);
        
        // Aserción: Verificamos el estado de la BBDD
        Set<TipoIncidencia> tiposRestantes = servicio.listarTiposIncidencia(administrador);
        assertThat(tiposRestantes).isEmpty();
    }

    /**
     * Comprueba la actualización de una incidencia y las restricciones de estado/usuario.
     */
    @Test
    @DirtiesContext
    void testActualizarIncidencia_RestriccionesDeEstado() {
        // Preparación
        Localizacion loc = new Localizacion(33.2, -7.5);

        String email = "update@test.com";
        var usuarioCreador = new Usuario("Creador", "Test", Date.valueOf(LocalDate.of(1999, 4, 4)),
                "Av. Test", "600000003", email, "update", "pass4");
        servicio.registrarUsuario(usuarioCreador);
        Usuario usuarioCreadorManaged = usuarioRepo.findByEmail(email).get();

        var tipo = new TipoIncidencia(0, "Luz fundida", "Bombilla rota");
        servicio.crearTipoIncidencia(tipo, administrador);
        TipoIncidencia tipoManaged = servicio.listarTiposIncidencia(administrador).iterator().next();

        // Crear la incidencia mediante el servicio (el servicio ahora provee una localización por defecto no vacía)
        Incidencia incidenciaOriginal = servicio.crearIncidencia(usuarioCreadorManaged, tipoManaged, "La bombilla parpadea", loc);
        int incidenciaId = incidenciaOriginal.getId();

        String nuevaDesc = "La bombilla está totalmente apagada ahora.";
        
        // 1. Actualización por el USUARIO CREADOR (Estado: PENDIENTE) -> Éxito
        servicio.actualizarIncidencia(incidenciaOriginal, nuevaDesc, loc, usuarioCreadorManaged);
        
        // Aserción: Consultamos el repo para verificar la persistencia
        Incidencia incidenciaActualizada1 = incidenciaRepo.findById(incidenciaId).get();
        assertThat(incidenciaActualizada1.getDescripcion()).isEqualTo(nuevaDesc);

        // 2. El ADMINISTRADOR cambia el estado a EN_EVALUACION (estado no-PENDIENTE)
        servicio.cambiarEstadoIncidencia(incidenciaOriginal, Incidencia.Estado.EN_EVALUACION, administrador);

        // 3. Intento de actualización por el USUARIO CREADOR (Estado: EN_EVALUACION) -> Falla
        assertThatThrownBy(() -> servicio.actualizarIncidencia(incidenciaOriginal, "Intento de cambio", loc, usuarioCreadorManaged))
                .isInstanceOf(IncidenciaNoValida.class)
                .as("El usuario normal NO debe poder modificar incidencias que no están PENDIENTES.");
        
        // 4. Intento de actualización por el ADMINISTRADOR (Estado: EN_EVALUACION) -> Éxito
        String descAdmin = "El electricista va de camino.";
        servicio.actualizarIncidencia(incidenciaOriginal, descAdmin, loc, administrador);
        
        // Aserción: Consultamos el repo para verificar la persistencia
        Incidencia incidenciaActualizada2 = incidenciaRepo.findById(incidenciaId).get();
        assertThat(incidenciaActualizada2.getDescripcion()).isEqualTo(descAdmin);
    }

    /**
     * Comprueba el cambio de estado de una incidencia (solo por Administrador).
     */
    @Test
    @DirtiesContext
    void testCambiarEstadoIncidencia_RestriccionDePermiso() {
        // Preparación
        Localizacion loc = new Localizacion(33.2, -7.5);
        String email = "estado@test.com";
        var usuarioNormal = new Usuario("Estado", "Test", Date.valueOf(LocalDate.of(1990, 1, 1)),
                "Av. Test", "600000004", email, "estado", "pass5");
        servicio.registrarUsuario(usuarioNormal);
        Usuario usuarioNormalManaged = usuarioRepo.findByEmail(email).get();

        var tipo = new TipoIncidencia(0, "Ruido", "Molestias por ruido");
        servicio.crearTipoIncidencia(tipo, administrador);
        TipoIncidencia tipoManaged = servicio.listarTiposIncidencia(administrador).iterator().next();

        // Crear la incidencia mediante el servicio (el servicio provee una localización por defecto no vacía)
        Incidencia incidenciaOriginal = servicio.crearIncidencia(usuarioNormalManaged, tipoManaged, "Ruido constante", loc);
        int incidenciaId = incidenciaOriginal.getId();

        // 1. Intento de cambio de estado por el usuario creador (debe fallar con IncidenciaNoValida)
        assertThatThrownBy(() -> servicio.cambiarEstadoIncidencia(incidenciaOriginal, Estado.RESUELTA, usuarioNormalManaged))
                .isInstanceOf(IncidenciaNoValida.class)
                .as("Solo el administrador puede cambiar el estado de una incidencia.");

        // 2. Cambio de estado exitoso por el Administrador a PENDIENTE
        servicio.cambiarEstadoIncidencia(incidenciaOriginal, Estado.PENDIENTE, administrador);
        
        // Aserción
        Incidencia incidenciaActualizada1 = incidenciaRepo.findById(incidenciaId).get();
        assertThat(incidenciaActualizada1.getEstado()).isEqualTo(Estado.PENDIENTE);

        // 3. Cambio de estado exitoso por el Administrador a RESUELTA
        servicio.cambiarEstadoIncidencia(incidenciaOriginal, Estado.RESUELTA, administrador);
        
        // Aserción
        Incidencia incidenciaActualizada2 = incidenciaRepo.findById(incidenciaId).get();
        assertThat(incidenciaActualizada2.getEstado()).isEqualTo(Estado.RESUELTA);
    }
    
    /**
     * Comprueba la eliminación de una incidencia y las restricciones de estado/usuario.
     */
    @Test
    @DirtiesContext
    void testEliminarIncidencia_RestriccionesDeEstado() {
        // Preparación
        Localizacion loc = new Localizacion(33.2, -7.5);
        String email = "delete@test.com";
        var usuarioCreador = new Usuario("Delete", "Tester", Date.valueOf(LocalDate.of(2000, 5, 5)),
                "Av. Test", "600000005", email, "delete", "pass6");
        servicio.registrarUsuario(usuarioCreador);
        Usuario usuarioCreadorManaged = usuarioRepo.findByEmail(email).get();

        var tipo = new TipoIncidencia(0, "Grafitis", "Pintadas en la pared");
        servicio.crearTipoIncidencia(tipo, administrador);
        TipoIncidencia tipoManaged = servicio.listarTiposIncidencia(administrador).iterator().next();

        Incidencia incidenciaPendiente = servicio.crearIncidencia(usuarioCreadorManaged, tipoManaged, "Incidencia PENDIENTE", loc);
        Incidencia incidenciaNoEliminable = servicio.crearIncidencia(usuarioCreadorManaged, tipoManaged, "Incidencia EN_EVALUACION", loc);
        
        // Cambiar el estado de incidenciaNoEliminable a EN_EVALUACION para que el usuario creador no pueda eliminarla
        servicio.cambiarEstadoIncidencia(incidenciaNoEliminable, Incidencia.Estado.EN_EVALUACION, administrador);
        
        // 1. Intento de eliminación por el USUARIO CREADOR cuando el estado NO es PENDIENTE (debe fallar con IncidenciaNoValida)
        assertThatThrownBy(() -> servicio.eliminarIncidencia(incidenciaNoEliminable, usuarioCreadorManaged))
                .isInstanceOf(IncidenciaNoValida.class)
                .as("El usuario normal NO debe poder eliminar incidencias que no están PENDIENTES.");

        // 2. Eliminación exitosa por el USUARIO CREADOR (Estado: PENDIENTE)
        int idIncidenciaPendiente = incidenciaPendiente.getId();
        servicio.eliminarIncidencia(incidenciaPendiente, usuarioCreadorManaged);
        
        // Aserción: Comprobamos que ha sido eliminada
        assertThat(incidenciaRepo.findById(idIncidenciaPendiente)).isEmpty();
        
        // 3. Eliminación exitosa por el ADMINISTRADOR independientemente del estado (EN_EVALUACION en este caso)
        int idIncidenciaNoEliminable = incidenciaNoEliminable.getId();
        servicio.eliminarIncidencia(incidenciaNoEliminable, administrador);
        
        // Aserción: Comprobamos que ha sido eliminada
        assertThat(incidenciaRepo.findById(idIncidenciaNoEliminable)).isEmpty();
    }
}