package steam.repositorio;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import steam.modelo.Cliente;
import steam.util.JPAUtil;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

/*
 * Qué es y por qué existe:
 * Concentra el CRUD de Cliente, con el mismo patrón que VideojuegoRepositorio.
 */
public class ClienteRepositorio {

    // CREAR: persist inserta un cliente nuevo
    public Cliente crear(Cliente cliente) {
        enTransaccion(em -> {
            validarEmailLibre(em, cliente.getEmail(), null);
            em.persist(cliente);
        });
        return cliente;
    }

    // LEER uno: find busca por clave primaria
    public Optional<Cliente> buscarPorId(Long id) {
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            return Optional.ofNullable(em.find(Cliente.class, id));
        }
    }

    // LEER todos
    public List<Cliente> listar() {
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            return em.createQuery("SELECT c FROM Cliente c ORDER BY c.id", Cliente.class).getResultList();
        }
    }

    // ACTUALIZAR: merge copia los cambios de un objeto que ya existía
    public void actualizar(Cliente cliente) {
        enTransaccion(em -> {
            if (cliente.getId() == null || em.find(Cliente.class, cliente.getId()) == null) {
                throw new IllegalArgumentException("No existe el cliente que se quiere actualizar.");
            }
            validarEmailLibre(em, cliente.getEmail(), cliente.getId());
            em.merge(cliente);
        });
    }

    // ELIMINAR: no se permite borrar un cliente con pedidos (se perdería el historial)
    public void eliminar(Long id) {
        enTransaccion(em -> {
            Cliente cliente = em.find(Cliente.class, id);
            if (cliente == null) {
                throw new IllegalArgumentException("No existe un cliente con id " + id + ".");
            }
            long pedidos = em.createQuery(
                            "SELECT COUNT(p) FROM Pedido p WHERE p.cliente.id = :id", Long.class)
                    .setParameter("id", id)
                    .getSingleResult();
            if (pedidos > 0) {
                throw new IllegalStateException(
                        "No se puede eliminar: el cliente tiene " + pedidos + " pedido(s).");
            }
            em.remove(cliente);
        });
    }

    // El email es único: se avisa con un mensaje claro en vez de un error de la base
    private void validarEmailLibre(EntityManager em, String email, Long idPropio) {
        long repetidos = em.createQuery(
                        "SELECT COUNT(c) FROM Cliente c WHERE LOWER(c.email) = LOWER(:email)"
                                + " AND (:id IS NULL OR c.id <> :id)", Long.class)
                .setParameter("email", email)
                .setParameter("id", idPropio)
                .getSingleResult();
        if (repetidos > 0) {
            throw new IllegalArgumentException("Ya existe un cliente con el email " + email + ".");
        }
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
