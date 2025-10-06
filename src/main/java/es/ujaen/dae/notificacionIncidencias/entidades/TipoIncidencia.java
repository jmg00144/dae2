package es.ujaen.dae.notificacionIncidencias.entidades;

public class TipoIncidencia {
    int idTipoIncidencia;
    String nombreTipoIncidencia;
    String descripcionTipoIncidencia;

    public TipoIncidencia(){}

    public TipoIncidencia(int idTipoIncidencia, String nombreTipoIncidencia, String descripcionTipoIncidencia){
        this.idTipoIncidencia = idTipoIncidencia;
        this.nombreTipoIncidencia = nombreTipoIncidencia;
        this.descripcionTipoIncidencia = descripcionTipoIncidencia;
    }

    // Getters y Setters

    public int getIdTipoIncidencia() {
        return idTipoIncidencia;
    }

    public void setIdTipoIncidencia(int idTipoIncidencia) {
        this.idTipoIncidencia = idTipoIncidencia;
    }

    public String getNombreTipoIncidencia() {
        return nombreTipoIncidencia;
    }

    public void setNombreTipoIncidencia(String nombreTipoIncidencia) {
        this.nombreTipoIncidencia = nombreTipoIncidencia;
    }

    public String getDescripcionTipoIncidencia() {
        return descripcionTipoIncidencia;
    }

    public void setDescripcionTipoIncidencia(String descripcionTipoIncidencia) {
        this.descripcionTipoIncidencia = descripcionTipoIncidencia;
    }
}
