package es.ujaen.dae.notificacionIncidencias.servicios;

import es.ujaen.dae.notificacionIncidencias.entidades.*;
import es.ujaen.dae.notificacionIncidencias.excepciones.*;
import jakarta.validation.ConstraintViolationException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.DirtiesContext;
import java.time.LocalDate;
import java.sql.Date;
import static org.assertj.core.api.Assertions.*;

@SpringBootTest(classes = es.ujaen.dae.notificacionIncidencias.app.NotificacionIncidencias.class)
public class TestServicioIncidencias {
    @Autowired ServicioIncidencias servicio;

    private Usuario u(String email){return new Usuario("Lucía","García",Date.valueOf("1998-05-20"),"Calle Luna 5","600123456",email,"lucia","clave123");}
    private TipoIncidencia t(String nombre){return new TipoIncidencia(1,nombre,"Descripción "+nombre);}
    private Usuario admin(){return new Usuario("Admin","Admin",Date.valueOf("2000-01-01"),"Calle Admin","000000000","admin@gmail.com","admin","admin1234");}

    @Test 
    @DirtiesContext
    void registroYLogin() {
        var invalido=new Usuario("Ana","Lopez",Date.valueOf("1999-01-01"),"Calle Falsa","123","anaemail.com","ana","clave");
        assertThatThrownBy(()->servicio.registrarUsuario(invalido)).isInstanceOf(ConstraintViolationException.class);
        var u=u("ana@gmail.com"); servicio.registrarUsuario(u);
        assertThatThrownBy(()->servicio.registrarUsuario(u)).isInstanceOf(ClienteRegistrado.class);
        assertThat(servicio.login("noexiste@gmail.com","clave123")).isEmpty();
        assertThat(servicio.login("ana@gmail.com","incorrecta")).isEmpty();
        assertThat(servicio.login("ana@gmail.com","clave123")).isPresent();
    }

    @Test 
    @DirtiesContext
    void crearActualizarBuscarIncidencia() {
        var u=u("user1@gmail.com"); servicio.registrarUsuario(u);
        var tipo=t("Eléctrica");
        var inc=servicio.crearIncidencia(u,tipo,"Fallo en alumbrado",LocalDate.now().plusDays(3));
        assertThat(inc.getEstadoIncidencia()).isEqualTo(Incidencia.Estado.PENDIENTE);
        servicio.actualizarIncidencia(inc.getIdIncidencia(),"Fallo eléctrico general","Calle Mayor 10");
        var lista=servicio.buscarPorUsuario(u);
        assertThat(lista).hasSize(1); assertThat(lista.get(0).getLocalizacionIncidencia()).isEqualTo("Calle Mayor 10");
        assertThat(servicio.buscarPorTipo(tipo)).contains(inc);
        assertThat(servicio.buscarPorEstado(Incidencia.Estado.PENDIENTE)).contains(inc);
    }

    @Test 
    @DirtiesContext
    void crearIncidenciaUsuarioNoRegistrado() {
        var tipo=t("Agua"); var noReg=u("x@gmail.com");
        assertThatThrownBy(()->servicio.crearIncidencia(noReg,tipo,"Incidencia sin usuario",LocalDate.now().plusDays(1)))
                .isInstanceOf(IncidenciaNoValida.class);
    }

    @Test 
    @DirtiesContext
    void actualizarInexistente() {
        assertThatThrownBy(()->servicio.actualizarIncidencia(999,"desc","loc")).isInstanceOf(IncidenciaNoEncontrada.class);
    }

    @Test 
    @DirtiesContext
    void cambiarEstadoYEliminar() {
        var u=u("user2@gmail.com"); servicio.registrarUsuario(u);
        var tipo=t("Agua");
        var inc=servicio.crearIncidencia(u,tipo,"Rotura tubería",LocalDate.now().plusDays(2));
        servicio.cambiarEstadoIncidencia(inc.getIdIncidencia(),Incidencia.Estado.EN_EVALUACION);
        assertThat(servicio.buscarPorEstado(Incidencia.Estado.EN_EVALUACION)).contains(inc);
        assertThatThrownBy(()->servicio.eliminarIncidencia(inc.getIdIncidencia(),u)).isInstanceOf(IncidenciaNoValida.class);
        var inc2=servicio.crearIncidencia(u,tipo,"Fuga pequeña",LocalDate.now().plusDays(2));
        servicio.eliminarIncidencia(inc2.getIdIncidencia(),u);
        assertThat(servicio.buscarPorUsuario(u)).hasSize(1);
        assertThatThrownBy(()->servicio.eliminarIncidencia(999,u)).isInstanceOf(IncidenciaNoEncontrada.class);
    }

    @Test 
    @DirtiesContext
    void eliminarIncidenciaDeOtroUsuario() {
        var a=u("a@gmail.com");
        var b =u("b@gmail.com");
        servicio.registrarUsuario(a); servicio.registrarUsuario(b);
        var tipo=t("Basura");
        var inc=servicio.crearIncidencia(a,tipo,"Contenedor roto",LocalDate.now().plusDays(3));
        assertThatThrownBy(()->servicio.eliminarIncidencia(inc.getIdIncidencia(),b)).isInstanceOf(IncidenciaNoValida.class);
    }

    @Test 
    @DirtiesContext
    void tiposPorAdminYRestricciones() {
        var ad=admin(); 
        servicio.registrarUsuario(ad);
        var tipo=t("Luminaria");
        servicio.crearTipoIncidencia(tipo,ad);
        assertThatThrownBy(()->servicio.crearTipoIncidencia(tipo,ad)).isInstanceOf(TipoIncidenciaNoValida.class);
        servicio.eliminarTipoIncidencia(tipo,ad);
    }

    @Test 
    @DirtiesContext
    void crearTipoNoAdminFalla() {
        var u=u("user@gmail.com"); servicio.registrarUsuario(u);
        var tipo=t("Vandalismo");
        assertThatThrownBy(()->servicio.crearTipoIncidencia(tipo,u)).isInstanceOf(TipoIncidenciaNoValida.class);
    }

    @Test @DirtiesContext
    void eliminarTipoNoAdminFalla() {
        var u=u("normal@gmail.com"); servicio.registrarUsuario(u);
        var tipo=t("Iluminación");
        assertThatThrownBy(()->servicio.eliminarTipoIncidencia(tipo,u)).isInstanceOf(TipoIncidenciaNoValida.class);
    }

    @Test 
    @DirtiesContext
    void eliminarTipoEnUsoFalla() {
        var ad=admin(); 
        var u=u("user3@gmail.com");
        servicio.registrarUsuario(ad); servicio.registrarUsuario(u);
        var tipo=t("Basuras");
        servicio.crearTipoIncidencia(tipo,ad);
        servicio.crearIncidencia(u,tipo,"Contenedor roto",LocalDate.now().plusDays(2));
        assertThatThrownBy(()->servicio.eliminarTipoIncidencia(tipo,ad)).isInstanceOf(TipoIncidenciaNoValida.class);
    }

    @Test 
    @DirtiesContext
    void cambioClaveAdminYUsuario() {
        var ad=admin(); servicio.registrarUsuario(ad);
        servicio.cambiarClaveUsuario("admin@gmail.com","nueva");
        assertThat(servicio.login("admin@gmail.com","nueva")).isPresent();
        var u=u("normal@gmail.com"); servicio.registrarUsuario(u);
        assertThatThrownBy(()->servicio.cambiarClaveUsuario("normal@gmail.com","otra")).isInstanceOf(ClienteRegistrado.class);
    }
}
