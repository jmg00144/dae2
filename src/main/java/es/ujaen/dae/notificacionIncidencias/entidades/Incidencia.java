package es.ujaen.dae.notificacionIncidencias.entidades;
import java.util.Date;
import jakarta.validation.constraints.*;




public class Incidencia {

    public enum Estado {
        PENDIENTE,
        EN_EVALUACION,
        RESUELTA
    }

    int id;
    @NotNull TipoIncidencia tipoIncidencia; // ENUM
    @NotNull Date fecha;
    @NotBlank String descripcion;
    @NotBlank String localizacion;
    @NotNull Estado estado; // ENUM
    @NotNull Usuario usuario;

    public Incidencia(){}

    public Incidencia(int id, TipoIncidencia tipoIncidencia, Date fecha, String descripcion, String localizacion,Estado estado, Usuario usuario){
        this.id = id;
        this.tipoIncidencia = tipoIncidencia;
        this.fecha = fecha;
        this.descripcion = descripcion;
        this.localizacion = localizacion;
        this.estado = estado;
        this.usuario = usuario;
    }

    // Getters y Setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public TipoIncidencia getTipoIncidencia() {
        return tipoIncidencia;
    }

    public void setTipoIncidencia(TipoIncidencia tipoIncidencia) {
        this.tipoIncidencia = tipoIncidencia;
    }

    public Date getFecha() {
        return fecha;
    }

    public void setFecha(Date fecha) {
        this.fecha = fecha;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public void setDescripcion(String descripcion) {
        this.descripcion = descripcion;
    }

    public String getLocalizacion() {
        return localizacion;
    }

    public void setLocalizacion(String localizacion) {
        this.localizacion = localizacion;
    }

    public Estado getEstado() {
        return estado;
    }

    public void setEstado(Estado estado) {
        this.estado = estado;
    }

    public Usuario getUsuario() {
        return usuario;
    }

    public void setUsuario(Usuario usuario) {
        this.usuario = usuario;
    }
}
