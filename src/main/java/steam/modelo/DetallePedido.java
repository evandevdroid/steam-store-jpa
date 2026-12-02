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

/*
 * Qué es y por qué existe:
 * Es una línea del pedido: qué juego se compró, cuántas licencias y a qué precio.
 */
@Entity
@Table(name = "detalles_pedido")
public class DetallePedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private int cantidad;

    @Column(name = "precio_unitario", nullable = false, precision = 10, scale = 2)
    private BigDecimal precioUnitario;

    // Muchos detalles pertenecen a un pedido (lado dueño de la relación)
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "pedido_id", nullable = false)
    private Pedido pedido;

    // Muchos detalles pueden apuntar al mismo videojuego
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "videojuego_id", nullable = false)
    private Videojuego videojuego;

    protected DetallePedido() {
    }

    public DetallePedido(Pedido pedido, Videojuego videojuego, int cantidad, BigDecimal precioUnitario) {
        this.pedido = pedido;
        this.videojuego = videojuego;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
    }

    public BigDecimal calcularSubtotal() {
        return precioUnitario.multiply(BigDecimal.valueOf(cantidad));
    }

    public Long getId() { return id; }
    public int getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public Pedido getPedido() { return pedido; }
    public Videojuego getVideojuego() { return videojuego; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof DetallePedido otro)) return false;
        return getId() != null && getId().equals(otro.getId());
    }

    @Override
    public int hashCode() {
        return DetallePedido.class.hashCode();
    }

    @Override
    public String toString() {
        return "DetallePedido{id=" + id + ", cantidad=" + cantidad + ", precioUnitario=" + precioUnitario + "}";
    }
}
