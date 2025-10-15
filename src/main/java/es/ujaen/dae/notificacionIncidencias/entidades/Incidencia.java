package es.ujaen.dae.notificacionIncidencias.entidades;
import java.util.Date;





public class Incidencia {

    public enum Estado {
        PENDIENTE,
        EN_EVALUACION,
        RESUELTA
    }

    int idIncidencia;
    TipoIncidencia tipoIncidencia; // ENUM
    Date fechaIncidencia;
    String descripcionIncidencia;
    String localizacionIncidencia;
    Estado estadoIncidencia; // ENUM
    Usuario usuarioIncidencia;

    public Incidencia(){}

    public Incidencia(int idIncidencia, TipoIncidencia tipoIncidencia, Date fechaIncidencia, String descripcionIncidencia, String localizacionIncidencia,Estado EstadoIncidencia, Usuario usuarioIncidencia){
        this.idIncidencia = idIncidencia;
        this.tipoIncidencia = tipoIncidencia;
        this.fechaIncidencia = fechaIncidencia;
        this.descripcionIncidencia = descripcionIncidencia;
        this.localizacionIncidencia = localizacionIncidencia;
        this.estadoIncidencia = EstadoIncidencia;
        this.usuarioIncidencia = usuarioIncidencia;
    }

    // Getters y Setters

    public int getIdIncidencia() {
        return idIncidencia;
    }

    public void setIdIncidencia(int idIncidencia) {
        this.idIncidencia = idIncidencia;
    }

    public TipoIncidencia getTipoIncidencia() {
        return tipoIncidencia;
    }

    public void setTipoIncidencia(TipoIncidencia tipoIncidencia) {
        this.tipoIncidencia = tipoIncidencia;
    }

    public Date getFechaIncidencia() {
        return fechaIncidencia;
    }

    public void setFechaIncidencia(Date fechaIncidencia) {
        this.fechaIncidencia = fechaIncidencia;
    }

    public String getDescripcionIncidencia() {
        return descripcionIncidencia;
    }

    public void setDescripcionIncidencia(String descripcionIncidencia) {
        this.descripcionIncidencia = descripcionIncidencia;
    }

    public String getLocalizacionIncidencia() {
        return localizacionIncidencia;
    }

    public void setLocalizacionIncidencia(String localizacionIncidencia) {
        this.localizacionIncidencia = localizacionIncidencia;
    }

    public Estado getEstadoIncidencia() {
        return estadoIncidencia;
    }

    public void setEstadoIncidencia(Estado estadoIncidencia) {
        this.estadoIncidencia = estadoIncidencia;
    }

    public Usuario getUsuarioIncidencia() {
        return usuarioIncidencia;
    }

    public void setUsuarioIncidencia(Usuario usuarioIncidencia) {
        this.usuarioIncidencia = usuarioIncidencia;
    }
}
