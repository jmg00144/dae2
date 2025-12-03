package es.ujaen.dae.notificacionIncidencias.entidades;
import java.util.Date;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import java.util.Objects;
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

    @Embeddable
    public static class Localizacion {
        @NotNull
        @Column(nullable = false)
        private Double latitud;

        @NotNull
        @Column(nullable = false)
        private Double longitud;

        // Constructor vacío requerido por JPA
        public Localizacion() {}

        public Localizacion(Double latitud, Double longitud) {
            this.latitud = latitud;
            this.longitud = longitud;
        }

        // Getters y Setters
        public Double getLatitud() {
            return latitud;
        }

        public void setLatitud(Double latitud) {
            this.latitud = latitud;
        }

        public Double getLongitud() {
            return longitud;
        }

        public void setLongitud(Double longitud) {
            this.longitud = longitud;
        }

        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (o == null || getClass() != o.getClass()) return false;
            Localizacion that = (Localizacion) o;
            return Objects.equals(latitud, that.latitud) && Objects.equals(longitud, that.longitud);
        }

        @Override
        public int hashCode() {
            return Objects.hash(latitud, longitud);
        }
    }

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
 
    @NotNull
    Localizacion localizacion;
    
    @Enumerated(EnumType.STRING) 
    @NotNull 
    Estado estado; // ENUM
    
    @ManyToOne(optional = false)
    @JoinColumn(name = "usuario_id")
    Usuario usuario;

    //Constructor vacio
    public Incidencia(){}

    public Incidencia(int id, TipoIncidencia tipoIncidencia, Date fecha, String descripcion, Localizacion localizacion,Estado estado, Usuario usuario){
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

    public Localizacion getLocalizacion() {
        return localizacion;
    }

    public void setLocalizacion(Localizacion localizacion) {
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
