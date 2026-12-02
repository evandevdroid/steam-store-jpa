package steam.repositorio;

import jakarta.persistence.EntityManager;
import steam.modelo.Cliente;
import steam.modelo.Genero;
import steam.util.JPAUtil;

import java.util.List;

/*
 * Qué es y por qué existe:
 * Listas de apoyo para que el usuario del menú sepa qué ids de género y cliente escoger.
 */
public class CatalogoRepositorio {

    public List<Genero> listarGeneros() {
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            return em.createQuery("SELECT g FROM Genero g ORDER BY g.id", Genero.class).getResultList();
        }
    }

    public List<Cliente> listarClientes() {
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            return em.createQuery("SELECT c FROM Cliente c ORDER BY c.id", Cliente.class).getResultList();
        }
    }
}
