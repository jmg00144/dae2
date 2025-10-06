package es.ujaen.dae.notificacionIncidencias.entidades;
import java.util.Date;

public class Administrador extends Usuario {
    String clavePredefinida = "admin";

    public Administrador() {
        super();
    }

    public Administrador(String nombre, String apellidos, Date fechaNacimiento, String direccion, String telefono, String email, String login, String claveAcceso, String clavePredefinida) {
        this.clavePredefinida = clavePredefinida;
    }

    public String getClavePredefinida() {
        return clavePredefinida;
    }

    public void setClavePredefinida(String clavePredefinida) {
        this.clavePredefinida = clavePredefinida;
    }
}
