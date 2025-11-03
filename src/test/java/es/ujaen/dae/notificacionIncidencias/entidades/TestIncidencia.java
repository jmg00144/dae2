package es.ujaen.dae.notificacionIncidencias.entidades;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;
import java.util.Date;
import java.time.LocalDate;

class TestIncidencia {

    @Test
    void testCreacionDeIncidenciaConUsuarioYTipo() {
        // Crear usuario
        Usuario usuario = new Usuario("Juan", "Pérez", new Date(), "Calle X", "600123123", "juan@test.com", "juan", "1234");

        // Crear tipo de incidencia
        TipoIncidencia tipo = new TipoIncidencia(1, "Red", "Sin conexión");

        // Crear incidencia
        Incidencia incidencia = new Incidencia(1, tipo, java.sql.Date.valueOf(LocalDate.of(2000, 1, 1)), "No hay internet", "Oficina 3", Incidencia.Estado.PENDIENTE, usuario);

        // Comprobar que los objetos están correctamente asignados
        assertThat(incidencia.getUsuarioIncidencia()).isEqualTo(usuario);
        assertThat(incidencia.getTipoIncidencia()).isEqualTo(tipo);
        assertThat(incidencia.getEstadoIncidencia()).isEqualTo(Incidencia.Estado.PENDIENTE);
        assertThat(incidencia.getDescripcionIncidencia()).isEqualTo("No hay internet");
        assertThat(incidencia.getLocalizacionIncidencia()).isEqualTo("Oficina 3");
    }
}
