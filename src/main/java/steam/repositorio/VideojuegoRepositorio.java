package steam.repositorio;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import steam.modelo.Videojuego;
import steam.util.JPAUtil;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/*
 * Qué es y por qué existe:
 * Concentra el CRUD de Videojuego, para que el menú no tenga código de base de datos.
 */
public class VideojuegoRepositorio {

    // CREAR: persist inserta una entidad nueva
    public Videojuego crear(Videojuego videojuego) {
        enTransaccion(em -> em.persist(videojuego));
        return videojuego;
    }

    // LEER uno: se usa JOIN FETCH para traer también el género (es LAZY)
    public Optional<Videojuego> buscarPorId(Long id) {
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            return em.createQuery(
                            "SELECT v FROM Videojuego v JOIN FETCH v.genero WHERE v.id = :id", Videojuego.class)
                    .setParameter("id", id)
                    .getResultStream()
                    .findFirst();
        }
    }

    // LEER todos
    public List<Videojuego> listar() {
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            return em.createQuery(
                            "SELECT v FROM Videojuego v JOIN FETCH v.genero ORDER BY v.id", Videojuego.class)
                    .getResultList();
        }
    }

    // ACTUALIZAR: merge copia los cambios de un objeto que ya existía
    public void actualizar(Videojuego videojuego) {
        enTransaccion(em -> {
            if (videojuego.getId() == null || em.find(Videojuego.class, videojuego.getId()) == null) {
                throw new IllegalArgumentException("No existe el videojuego que se quiere actualizar.");
            }
            em.merge(videojuego);
        });
    }

    // ELIMINAR: no se permite borrar un juego que ya aparece en pedidos (se perdería el historial)
    public void eliminar(Long id) {
        enTransaccion(em -> {
            Videojuego videojuego = em.find(Videojuego.class, id);
            if (videojuego == null) {
                throw new IllegalArgumentException("No existe un videojuego con id " + id + ".");
            }
            long ventas = em.createQuery(
                            "SELECT COUNT(d) FROM DetallePedido d WHERE d.videojuego.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (ventas > 0) {
                throw new IllegalStateException(
                        "No se puede eliminar: el juego aparece en " + ventas + " detalle(s) de pedido.");
            }
            em.remove(videojuego);
        });
    }

    // Abre la transacción, hace el trabajo y confirma. Si algo falla, deshace todo (rollback).
    private void enTransaccion(Consumer<EntityManager> trabajo) {
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                trabajo.accept(em);
                tx.commit();
            } finally {
                if (tx.isActive()) {
                    tx.rollback();
                }
            }
        }
    }
}
