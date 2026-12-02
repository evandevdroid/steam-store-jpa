package steam.datos;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import steam.modelo.Cliente;
import steam.modelo.EstadoPedido;
import steam.modelo.Genero;
import steam.modelo.MetodoPago;
import steam.modelo.Pedido;
import steam.modelo.Videojuego;
import steam.util.JPAUtil;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/*
 * Qué es y por qué existe:
 * Llena la base con datos INVENTADOS para la demo. Solo actúa si la base está vacía.
 */
public final class CargadorDatos {

    private CargadorDatos() {
    }

    public static boolean cargarSiEstaVacia() {
        try (EntityManager em = JPAUtil.obtenerEntityManager()) {
            long generos = em.createQuery("SELECT COUNT(g) FROM Genero g", Long.class).getSingleResult();
            if (generos > 0) {
                return false;
            }
            EntityTransaction tx = em.getTransaction();
            try {
                tx.begin();
                cargar(em);
                tx.commit(); // todo en una transacción: o se carga completo o nada
                return true;
            } finally {
                if (tx.isActive()) {
                    tx.rollback();
                }
            }
        }
    }

    private static void cargar(EntityManager em) {
        Genero accion = genero(em, "Acción");
        Genero rpg = genero(em, "RPG");
        Genero estrategia = genero(em, "Estrategia");
        Genero deportes = genero(em, "Deportes");
        Genero terror = genero(em, "Terror");

        List<Videojuego> j = new ArrayList<>();
        j.add(juego(em, "Neón Furia", "Combates rápidos en una ciudad futurista.", "29.99", 120, "2024-03-15", accion));
        j.add(juego(em, "Escuadrón Cobalto", "Misiones cooperativas contra drones.", "19.99", 200, "2023-07-02", accion));
        j.add(juego(em, "Salto al Vacío", "Plataformas y disparos en gravedad cero.", "9.99", 300, "2022-11-20", accion));
        j.add(juego(em, "Crónicas de Umbra", "Aventura de rol en un reino sin sol.", "49.99", 80, "2025-01-10", rpg));
        j.add(juego(em, "La Forja del Alba", "Crea tu héroe y reconstruye una aldea.", "34.50", 95, "2024-09-05", rpg));
        j.add(juego(em, "Runas Perdidas", "Rol por turnos con magia antigua.", "14.99", 150, "2021-05-18", rpg));
        j.add(juego(em, "Imperios de Arena", "Gestiona recursos en un desierto hostil.", "39.99", 60, "2023-02-28", estrategia));
        j.add(juego(em, "Frontera Orbital", "Colonias espaciales y batallas tácticas.", "24.99", 110, "2024-06-12", estrategia));
        j.add(juego(em, "Reino de Fichas", "Estrategia con tableros y cartas.", "7.99", 250, "2022-08-30", estrategia));
        j.add(juego(em, "Gol Andino", "Fútbol arcade con torneos de montaña.", "44.99", 130, "2025-08-22", deportes));
        j.add(juego(em, "Pedal Extremo", "Carreras de ciclismo cuesta abajo.", "17.50", 90, "2023-10-14", deportes));
        j.add(juego(em, "Canasta Urbana", "Baloncesto callejero tres contra tres.", "12.99", 140, "2022-04-09", deportes));
        j.add(juego(em, "El Faro Mudo", "Investiga la desaparición de un farero.", "21.99", 75, "2024-10-31", terror));
        j.add(juego(em, "Pasillo 13", "Escapa de un hospital que cambia de forma.", "15.99", 100, "2023-06-13", terror));
        j.add(juego(em, "Susurros del Pantano", "Supervivencia nocturna entre la niebla.", "27.00", 65, "2025-04-04", terror));

        Cliente ana = cliente(em, "Ana Torres", "ana.torres@correo.test", "Ecuador", "2024-01-12");
        Cliente bruno = cliente(em, "Bruno Salas", "bruno.salas@correo.test", "Perú", "2024-02-20");
        Cliente carla = cliente(em, "Carla Mena", "carla.mena@correo.test", "Colombia", "2024-04-03");
        Cliente diego = cliente(em, "Diego Paz", "diego.paz@correo.test", "Ecuador", "2024-05-17");
        Cliente elena = cliente(em, "Elena Ríos", "elena.rios@correo.test", "Chile", "2024-07-08");
        Cliente fabian = cliente(em, "Fabián Cruz", "fabian.cruz@correo.test", "México", "2024-09-25");
        Cliente gabriela = cliente(em, "Gabriela Luna", "gabriela.luna@correo.test", "Argentina", "2025-01-30");
        Cliente hugo = cliente(em, "Hugo Vera", "hugo.vera@correo.test", "Ecuador", "2025-03-11");

        // Cada línea es {posición del juego en la lista, cantidad}. El método null = sin pago.
        pedido(em, j, ana, "2025-09-02", MetodoPago.TARJETA, new int[][]{{0, 1}, {3, 1}});
        pedido(em, j, bruno, "2025-09-10", MetodoPago.BILLETERA_DIGITAL, new int[][]{{9, 2}});
        pedido(em, j, carla, "2025-09-21", MetodoPago.TARJETA, new int[][]{{12, 1}, {13, 1}, {2, 1}});
        pedido(em, j, ana, "2025-10-04", MetodoPago.TRANSFERENCIA, new int[][]{{6, 1}, {8, 3}});
        pedido(em, j, diego, "2025-10-15", MetodoPago.TARJETA, new int[][]{{3, 1}, {4, 1}});
        pedido(em, j, elena, "2025-10-27", MetodoPago.BILLETERA_DIGITAL, new int[][]{{0, 2}, {1, 1}});
        pedido(em, j, fabian, "2025-11-03", MetodoPago.TARJETA, new int[][]{{13, 2}, {14, 1}});
        pedido(em, j, gabriela, "2025-11-12", MetodoPago.TRANSFERENCIA, new int[][]{{7, 1}, {5, 2}});
        pedido(em, j, hugo, "2025-11-19", MetodoPago.TARJETA, new int[][]{{9, 1}, {10, 1}, {2, 2}});
        pedido(em, j, ana, "2025-11-28", MetodoPago.BILLETERA_DIGITAL, new int[][]{{12, 1}, {8, 1}});
        pedido(em, j, bruno, "2025-12-01", null, new int[][]{{11, 1}}); // queda PENDIENTE
        Pedido cancelado = pedido(em, j, carla, "2025-12-02", null, new int[][]{{4, 1}});
        cancelado.setEstado(EstadoPedido.CANCELADO);
    }

    private static Genero genero(EntityManager em, String nombre) {
        Genero g = new Genero(nombre);
        em.persist(g);
        return g;
    }

    private static Videojuego juego(EntityManager em, String titulo, String descripcion, String precio,
                                    int stock, String lanzamiento, Genero genero) {
        Videojuego v = new Videojuego(titulo, descripcion, new BigDecimal(precio), stock,
                LocalDate.parse(lanzamiento), genero);
        em.persist(v);
        return v;
    }

    private static Cliente cliente(EntityManager em, String nombre, String email, String pais, String registro) {
        Cliente c = new Cliente(nombre, email, pais, LocalDate.parse(registro));
        em.persist(c);
        return c;
    }

    // Persistir el pedido guarda también sus detalles y su pago gracias al cascade
    private static Pedido pedido(EntityManager em, List<Videojuego> juegos, Cliente cliente, String fecha,
                                 MetodoPago metodo, int[][] lineas) {
        Pedido p = new Pedido(LocalDate.parse(fecha), EstadoPedido.PENDIENTE, cliente);
        for (int[] linea : lineas) {
            p.agregarDetalle(juegos.get(linea[0]), linea[1]);
        }
        if (metodo != null) {
            p.registrarPago(metodo, p.getFecha());
        }
        em.persist(p);
        return p;
    }
}
