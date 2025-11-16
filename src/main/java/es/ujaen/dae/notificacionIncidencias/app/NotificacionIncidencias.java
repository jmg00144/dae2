package es.ujaen.dae.notificacionIncidencias.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.domain.EntityScan;

/*
 * @author Maria Lucia Gomez Gutierrez
 */
@SpringBootApplication(scanBasePackages = {
        "es.ujaen.dae.notificacionIncidencias.servicios",
        "es.ujaen.dae.notificacionIncidencias.repositorios"
})
@EntityScan(basePackages = "es.ujaen.dae.notificacionIncidencias.entidades")
public class NotificacionIncidencias {

    public static void main(String[] args) {
        SpringApplication.run(NotificacionIncidencias.class);
    }
}