package es.ujaen.dae.notificacionIncidencias.entidades;
import java.util.Objects;

import jakarta.validation.constraints.*;

public class TipoIncidencia {
    @NotNull int id;
    @NotNull String nombre;
    @NotNull String descripcion;

    public TipoIncidencia(){}

    public TipoIncidencia(int idTipoIncidencia, String nombreTipoIncidencia, String descripcionTipoIncidencia){
        this.id = idTipoIncidencia;
        this.nombre = nombreTipoIncidencia;
        this.descripcion = descripcionTipoIncidencia;
    }

    // Getters y Setters

    public int getId() {
        return id;
    }

    public void setId(int idTipoIncidencia) {
        this.id = idTipoIncidencia;
    }

    public String getNombre() {
        return nombre;
    }

    public void setNombre(String nombreTipoIncidencia) {
        this.nombre = nombreTipoIncidencia;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcionTipoIncidencia) {
        this.descripcion = descripcionTipoIncidencia;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TipoIncidencia)) return false;
        TipoIncidencia that = (TipoIncidencia) o;
        return Objects.equals(nombre, that.nombre);
    }

    @Override
    public int hashCode() {
        return Objects.hash(nombre);
    }

}
