package es.ujaen.dae.notificacionIncidencias.entidades;
import java.util.Objects;

import jakarta.validation.constraints.*;

public class TipoIncidencia {
    @NotNull int idTipoIncidencia;
    @NotNull String nombreTipoIncidencia;
    @NotNull String descripcionTipoIncidencia;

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

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TipoIncidencia)) return false;
        TipoIncidencia that = (TipoIncidencia) o;
        return Objects.equals(nombreTipoIncidencia, that.nombreTipoIncidencia);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombreTipoIncidencia);
    }

}
