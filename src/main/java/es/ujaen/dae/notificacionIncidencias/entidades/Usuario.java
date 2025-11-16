package es.ujaen.dae.notificacionIncidencias.entidades;
import java.util.List;
import java.util.Date;
import java.util.Objects;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.validation.constraints.*;


@Entity
public class Usuario {
    //Clave primaria
    @Id
    @Email @NotBlank 
    String email;
    
    @NotBlank 
    String nombre;
    
    @NotBlank 
    String apellidos;
    
    @NotNull 
    Date fechaNacimiento;
    
    @NotBlank 
    String direccion;
    
    @NotBlank 
    String telefono;

    @NotBlank 
    String login;
    
    @NotBlank 
    String claveAcceso;

    @OneToMany(mappedBy = "usuario")
    private List<Incidencia> incidencias;
  //Constructor vacio
  public Usuario(){}


  //Constructor con parametros
  public Usuario(String nombre, String apellidos, Date fechaNacimiento, String direccion, String telefono, String email, String login, String claveAcceso){
    this.nombre=nombre;
    this.apellidos=apellidos;
    this.fechaNacimiento=fechaNacimiento;
    this.direccion=direccion;
    this.telefono=telefono;
    this.email=email;
    this.login=login;
    this.claveAcceso=claveAcceso;
  }

  //Getters y Setters
  public String getNombre() {
    return nombre;
  }

  public void setNombre(String nombre) {
    this.nombre = nombre;
  }

  public String getApellidos() {
    return apellidos;
  }

  public void setApellidos(String apellidos) {
    this.apellidos = apellidos;
  }

  public Date getFechaNacimiento() {
    return fechaNacimiento;
  }

  public void setFechaNacimiento(Date fechaNacimiento) {
    this.fechaNacimiento = fechaNacimiento;
  }

  public String getDireccion() {
    return direccion;
  }

  public void setDireccion(String direccion) {
    this.direccion = direccion;
  }

  public String getTelefono() {
    return telefono;
  }

  public void setTelefono(String telefono) {
    this.telefono = telefono;
  }

  public String getEmail() {
    return email;
  }

  public void setEmail(String email) {
    this.email = email;
  }

  public String getLogin() {
    return login;
  }

  public void setLogin(String login) {
    this.login = login;
  }

  public String getClaveAcceso() {
    return claveAcceso;
  }

  public void setClaveAcceso(String claveAcceso) {
    this.claveAcceso = claveAcceso;
  }

  @Override
  public boolean equals(Object o) {
    if (this == o) return true;
    if (!(o instanceof Usuario)) return false;
    Usuario that = (Usuario) o;
    return Objects.equals(this.email, that.email);
  }
  
  @Override
  public int hashCode() {
    return Objects.hash(email);
  }

}
