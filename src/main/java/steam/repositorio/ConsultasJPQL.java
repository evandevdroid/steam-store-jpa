package steam.repositorio;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import steam.modelo.EstadoPedido;
import steam.modelo.Pedido;
import steam.modelo.Videojuego;
import steam.util.JPAUtil;

import java.math.BigDecimal;
import java.util.List;

/*
 * Qué es y por qué existe:
 * Reúne las 4 consultas JPQL del examen, una por método.
 * JPQL se parece a SQL pero consulta clases y atributos, no tablas y columnas.
 */
public class ConsultasJPQL {

    // CONSULTA 1: pedidos de un cliente con sus detalles.
    // JOIN FETCH trae las relaciones LAZY en la misma consulta (evita el problema N+1).
    // :clienteId es un parámetro con nombre (evita inyección de código).
    // LEFT JOIN en el pago porque un pedido pendiente no lo tiene.
    public List<Pedido> pedidosDeCliente(Long clienteId) {
        String jpql = """
                SELECT p FROM Pedido p
                JOIN FETCH p.cliente c
                LEFT JOIN FETCH p.detalles d
                LEFT JOIN FETCH d.videojuego
                LEFT JOIN FETCH p.pago
                WHERE c.id = :clienteId
                ORDER BY p.fecha, p.id
                """;
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            return em.createQuery(jpql, Pedido.class)
                    .setParameter("clienteId", clienteId)
                    .getResultList();
        }
    }

    // CONSULTA 2: total vendido por género, de mayor a menor.
    // GROUP BY agrupa por género y SUM acumula precio x cantidad. Solo cuentan pedidos PAGADOS.
    // SELECT new ... arma directamente un objeto VentaGenero por cada fila.
    public List<VentaGenero> totalVendidoPorGenero() {
        String jpql = """
                SELECT new steam.repositorio.VentaGenero(g.nombre, SUM(d.precioUnitario * d.cantidad))
                FROM DetallePedido d
                JOIN d.pedido p
                JOIN d.videojuego v
                JOIN v.genero g
                WHERE p.estado = :estado
                GROUP BY g.id, g.nombre
                ORDER BY SUM(d.precioUnitario * d.cantidad) DESC, g.nombre
                """;
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            return em.createQuery(jpql, VentaGenero.class)
                    .setParameter("estado", EstadoPedido.PAGADO)
                    .getResultList();
        }
    }

    // CONSULTA 3: videojuegos más vendidos (por unidades).
    // setMaxResults limita cuántas filas devuelve (el "top N").
    public List<JuegoVendido> videojuegosMasVendidos(int limite) {
        String jpql = """
                SELECT new steam.repositorio.JuegoVendido(v.titulo, SUM(d.cantidad))
                FROM DetallePedido d
                JOIN d.pedido p
                JOIN d.videojuego v
                WHERE p.estado = :estado
                GROUP BY v.id, v.titulo
                ORDER BY SUM(d.cantidad) DESC, v.titulo
                """;
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            return em.createQuery(jpql, JuegoVendido.class)
                    .setParameter("estado", EstadoPedido.PAGADO)
                    .setMaxResults(limite)
                    .getResultList();
        }
    }

    // CONSULTA 4: filtro + orden + paginación.
    // Los filtros son opcionales: si el parámetro llega null, esa condición no filtra nada.
    // setFirstResult salta las páginas anteriores y setMaxResults corta al tamaño de página.
    // La primera página es la 1.
    public PaginaVideojuegos filtrarVideojuegos(Long generoId, BigDecimal precioMin, BigDecimal precioMax,
                                                int pagina, int tamanioPagina) {
        if (pagina < 1 || tamanioPagina < 1) {
            throw new IllegalArgumentException("La página y el tamaño deben ser mayores que cero.");
        }
        String filtro = """
                WHERE (:generoId IS NULL OR v.genero.id = :generoId)
                  AND (:precioMin IS NULL OR v.precio >= :precioMin)
                  AND (:precioMax IS NULL OR v.precio <= :precioMax)
                """;
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            // 4a) COUNT con el mismo filtro para saber cuántas páginas hay
            TypedQuery<Long> conteo = em.createQuery("SELECT COUNT(v) FROM Videojuego v " + filtro, Long.class);
            conteo.setParameter("generoId", generoId);
            conteo.setParameter("precioMin", precioMin);
            conteo.setParameter("precioMax", precioMax);
            long total = conteo.getSingleResult();
            int totalPaginas = (int) Math.ceil((double) total / tamanioPagina);

            // 4b) Solo los juegos de la página pedida. El id desempata precios iguales.
            TypedQuery<Videojuego> consulta = em.createQuery(
                    "SELECT v FROM Videojuego v JOIN FETCH v.genero " + filtro + " ORDER BY v.precio ASC, v.id ASC",
                    Videojuego.class);
            consulta.setParameter("generoId", generoId);
            consulta.setParameter("precioMin", precioMin);
            consulta.setParameter("precioMax", precioMax);
            // Si la página no existe no hace falta consultar
            if (pagina > totalPaginas) {
                return new PaginaVideojuegos(List.of(), pagina, total, totalPaginas);
            }
            List<Videojuego> juegos = consulta
                    .setFirstResult((pagina - 1) * tamanioPagina)
                    .setMaxResults(tamanioPagina)
                    .getResultList();
            return new PaginaVideojuegos(juegos, pagina, total, totalPaginas);
        }
    }
}
