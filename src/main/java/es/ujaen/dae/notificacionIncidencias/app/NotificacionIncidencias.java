package es.ujaen.dae.notificacionIncidencias.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/*
 * @author Maria Lucia Gomez Gutierrez
 */
@SpringBootApplication(scanBasePackages="es.ujaen.dae.notificacionIncidencias.servicios")
public class NotificacionIncidencias {
public static void main(String[] args) {
        SpringApplication.run(NotificacionIncidencias.class);
    }

    
} 
