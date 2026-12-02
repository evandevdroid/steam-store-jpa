package steam.modelo;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * Qué es y por qué existe:
 * Es la compra de un cliente. Agrupa sus líneas (detalles) y su pago.
 */
@Entity
@Table(name = "pedidos")
public class Pedido {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate fecha;

    @Enumerated(EnumType.STRING) // guarda el nombre del estado, no su posición
    @Column(nullable = false, length = 20)
    private EstadoPedido estado;

    // Muchos pedidos pueden ser del mismo cliente
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    // Un pedido tiene varios detalles. mappedBy: la clave foránea está en DetallePedido.
    // cascade ALL: al guardar o borrar el pedido, pasa lo mismo con sus detalles.
    // orphanRemoval: un detalle quitado de la lista se borra de la base.
    @OneToMany(mappedBy = "pedido", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DetallePedido> detalles = new ArrayList<>();

    // Un pedido tiene como máximo un pago. Pedido es el dueño de la relación (tiene pago_id).
    // Es null cuando el pedido todavía no se paga.
    @OneToOne(fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "pago_id", unique = true)
    private Pago pago;

    protected Pedido() {
    }

    public Pedido(LocalDate fecha, EstadoPedido estado, Cliente cliente) {
        this.fecha = fecha;
        this.estado = estado;
        this.cliente = cliente;
    }

    // Agrega una línea y deja la relación conectada por los dos lados.
    // El precio se copia: si el juego cambia de precio, la venta antigua no se altera.
    public void agregarDetalle(Videojuego videojuego, int cantidad) {
        detalles.add(new DetallePedido(this, videojuego, cantidad, videojuego.getPrecio()));
    }

    // Crea el pago por el total del pedido y marca el pedido como pagado
    public void registrarPago(MetodoPago metodo, LocalDate fechaPago) {
        this.pago = new Pago(this, calcularTotal(), metodo, fechaPago);
        this.estado = EstadoPedido.PAGADO;
    }

    public BigDecimal calcularTotal() {
        return detalles.stream()
                .map(DetallePedido::calcularSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public Long getId() { return id; }
    public LocalDate getFecha() { return fecha; }
    public EstadoPedido getEstado() { return estado; }
    public void setEstado(EstadoPedido estado) { this.estado = estado; }
    public Cliente getCliente() { return cliente; }
    public List<DetallePedido> getDetalles() { return detalles; }
    public Pago getPago() { return pago; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pedido otro)) return false;
        return getId() != null && getId().equals(otro.getId());
    }

    @Override
    public int hashCode() {
        return Pedido.class.hashCode();
    }

    // Sin cliente, detalles ni pago para no crear ciclos
    @Override
    public String toString() {
        return "Pedido{id=" + id + ", fecha=" + fecha + ", estado=" + estado + "}";
    }
}
