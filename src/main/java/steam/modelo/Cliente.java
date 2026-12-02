package steam.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.LocalDate;

/*
 * Qué es y por qué existe:
 * Representa a la persona que compra juegos en la tienda.
 */
@Entity // le dice a JPA que esta clase se guarda en la base de datos
@Table(name = "clientes") // nombre de la tabla
public class Cliente {

    @Id // clave primaria
    @GeneratedValue(strategy = GenerationType.IDENTITY) // la base genera el número
    private Long id;

    @Column(nullable = false, length = 100) // columna obligatoria
    private String nombre;

    @Column(nullable = false, unique = true, length = 150) // no se puede repetir el correo
    private String email;

    @Column(nullable = false, length = 60)
    private String pais;

    @Column(name = "fecha_registro", nullable = false)
    private LocalDate fechaRegistro;

    protected Cliente() {
        // JPA necesita un constructor vacío
    }

    public Cliente(String nombre, String email, String pais, LocalDate fechaRegistro) {
        this.nombre = nombre;
        this.email = email;
        this.pais = pais;
        this.fechaRegistro = fechaRegistro;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getPais() { return pais; }
    public void setPais(String pais) { this.pais = pais; }
    public LocalDate getFechaRegistro() { return fechaRegistro; }
    public void setFechaRegistro(LocalDate fechaRegistro) { this.fechaRegistro = fechaRegistro; }

    // Dos clientes son el mismo si tienen el mismo id
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Cliente otro)) return false;
        return getId() != null && getId().equals(otro.getId());
    }

    // El hash es fijo por clase para que no cambie cuando la base asigna el id
    @Override
    public int hashCode() {
        return Cliente.class.hashCode();
    }

    @Override
    public String toString() {
        return "Cliente{id=" + id + ", nombre='" + nombre + "', email='" + email + "', pais='" + pais + "'}";
    }
}
