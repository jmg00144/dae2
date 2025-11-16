package es.ujaen.dae.notificacionIncidencias.entidades;
import java.util.Date;

import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Transient;
import jakarta.persistence.EnumType;

import jakarta.validation.constraints.*;



@Entity
public class Incidencia {

    public enum Estado {
        PENDIENTE,
        EN_EVALUACION,
        RESUELTA
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    int id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "tipoincidencia_id")
    @NotNull
    TipoIncidencia tipoIncidencia;
    
    @NotNull 
    Date fecha;
    
    @NotBlank 
    String descripcion;
    
    @NotBlank 
    String localizacion;
    
    @Enumerated(EnumType.STRING) 
    @NotNull 
    Estado estado; // ENUM
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    Usuario usuario;

    //Constructor vacio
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
