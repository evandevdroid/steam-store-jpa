package steam.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * Qué es y por qué existe:
 * Es el producto que se vende en la tienda. Sobre esta entidad se hace el CRUD.
 */
@Entity
@Table(name = "videojuegos")
public class Videojuego {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String titulo;

    @Column(nullable = false, length = 500)
    private String descripcion;

    // BigDecimal para dinero (double tiene errores de redondeo)
    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal precio;

    @Column(name = "stock_licencias", nullable = false)
    private int stockLicencias;

    @Column(name = "fecha_lanzamiento", nullable = false)
    private LocalDate fechaLanzamiento;

    // Muchos juegos pertenecen a un género. LAZY: el género se carga solo si se pide.
    // Sin cascade: guardar o borrar un juego no debe tocar el género.
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "genero_id", nullable = false) // clave foránea
    private Genero genero;

    protected Videojuego() {
    }

    public Videojuego(String titulo, String descripcion, BigDecimal precio, int stockLicencias,
                      LocalDate fechaLanzamiento, Genero genero) {
        this.titulo = titulo;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stockLicencias = stockLicencias;
        this.fechaLanzamiento = fechaLanzamiento;
        this.genero = genero;
    }

    public Long getId() { return id; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public BigDecimal getPrecio() { return precio; }
    public void setPrecio(BigDecimal precio) { this.precio = precio; }
    public int getStockLicencias() { return stockLicencias; }
    public void setStockLicencias(int stockLicencias) { this.stockLicencias = stockLicencias; }
    public LocalDate getFechaLanzamiento() { return fechaLanzamiento; }
    public void setFechaLanzamiento(LocalDate fechaLanzamiento) { this.fechaLanzamiento = fechaLanzamiento; }
    public Genero getGenero() { return genero; }
    public void setGenero(Genero genero) { this.genero = genero; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Videojuego otro)) return false;
        return getId() != null && getId().equals(otro.getId());
    }

    @Override
    public int hashCode() {
        return Videojuego.class.hashCode();
    }

    // No incluye el género: así se evitan ciclos y errores por carga LAZY
    @Override
    public String toString() {
        return "Videojuego{id=" + id + ", titulo='" + titulo + "', precio=" + precio
                + ", stock=" + stockLicencias + ", lanzamiento=" + fechaLanzamiento + "}";
    }
}
