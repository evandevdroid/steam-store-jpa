package steam.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

/*
 * Qué es y por qué existe:
 * Clasifica los videojuegos (Acción, RPG, etc.) sin repetir el texto en cada juego.
 */
@Entity
@Table(name = "generos")
public class Genero {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 50)
    private String nombre;

    protected Genero() {
    }

    public Genero(String nombre) {
        this.nombre = nombre;
    }

    public Long getId() { return id; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Genero otro)) return false;
        return getId() != null && getId().equals(otro.getId());
    }

    @Override
    public int hashCode() {
        return Genero.class.hashCode();
    }

    @Override
    public String toString() {
        return "Genero{id=" + id + ", nombre='" + nombre + "'}";
    }
}
