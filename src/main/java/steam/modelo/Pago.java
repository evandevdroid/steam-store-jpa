package steam.modelo;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/*
 * Qué es y por qué existe:
 * Registra cuánto, cómo y cuándo se pagó un pedido.
 */
@Entity
@Table(name = "pagos")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MetodoPago metodo;

    @Column(nullable = false)
    private LocalDate fecha;

    // Lado inverso del uno a uno: mappedBy indica que la clave foránea está en Pedido.
    // Nota: en este lado Hibernate puede cargar el pedido aunque se pida LAZY.
    @OneToOne(mappedBy = "pago", fetch = FetchType.LAZY)
    private Pedido pedido;

    protected Pago() {
    }

    public Pago(Pedido pedido, BigDecimal monto, MetodoPago metodo, LocalDate fecha) {
        this.pedido = pedido;
        this.monto = monto;
        this.metodo = metodo;
        this.fecha = fecha;
    }

    public Long getId() { return id; }
    public BigDecimal getMonto() { return monto; }
    public MetodoPago getMetodo() { return metodo; }
    public LocalDate getFecha() { return fecha; }
    public Pedido getPedido() { return pedido; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Pago otro)) return false;
        return getId() != null && getId().equals(otro.getId());
    }

    @Override
    public int hashCode() {
        return Pago.class.hashCode();
    }

    @Override
    public String toString() {
        return "Pago{id=" + id + ", monto=" + monto + ", metodo=" + metodo + ", fecha=" + fecha + "}";
    }
}
