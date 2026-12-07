package steam;

import steam.datos.CargadorDatos;
import steam.modelo.Cliente;
import steam.modelo.DetallePedido;
import steam.modelo.Genero;
import steam.modelo.Pedido;
import steam.modelo.Videojuego;
import steam.repositorio.CatalogoRepositorio;
import steam.repositorio.ClienteRepositorio;
import steam.repositorio.ConsultasJPQL;
import steam.repositorio.JuegoVendido;
import steam.repositorio.PaginaVideojuegos;
import steam.repositorio.VentaGenero;
import steam.repositorio.VideojuegoRepositorio;
import steam.util.Bienvenida;
import steam.util.Consola;
import steam.util.JPAUtil;

import java.math.BigDecimal;
import java.nio.charset.Charset;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;
import java.util.function.Function;

/*
 * Qué es y por qué existe:
 * Es el punto de entrada: muestra el menú, pide datos y llama a los repositorios.
 */
public class Main {

    private static final Scanner TECLADO = new Scanner(System.in, Charset.defaultCharset());
    private static final VideojuegoRepositorio JUEGOS = new VideojuegoRepositorio();
    private static final ClienteRepositorio CLIENTES = new ClienteRepositorio();
    private static final CatalogoRepositorio CATALOGO = new CatalogoRepositorio();
    private static final ConsultasJPQL CONSULTAS = new ConsultasJPQL();

    public static void main(String[] args) {
        try {
            Bienvenida.mostrar(); // título y animación (solo en terminal)
            if (CargadorDatos.cargarSiEstaVacia()) {
                System.out.println("Base vacía: se cargaron los datos de prueba.");
            }
            menu();
        } catch (NoSuchElementException e) {
            System.out.println("\nEntrada cerrada. Fin del programa.");
        } finally {
            JPAUtil.cerrar();
        }
    }

    private static void menu() {
        while (true) {
            System.out.println("""

                    ===== TIENDA DE VIDEOJUEGOS =====
                    1. Crear videojuego
                    2. Buscar videojuego por id
                    3. Listar videojuegos
                    4. Actualizar videojuego
                    5. Eliminar videojuego
                    6. Consulta 1: pedidos de un cliente
                    7. Consulta 2: total vendido por género
                    8. Consulta 3: videojuegos más vendidos
                    9. Consulta 4: filtrar videojuegos (paginado)
                    10. Crear cliente
                    11. Buscar cliente por id
                    12. Listar clientes
                    13. Actualizar cliente
                    14. Eliminar cliente
                    0. Salir""");
            String opcion = texto("Opción: ");
            enRespuesta = true; // desde aquí la respuesta sale en verde
            System.out.print(Consola.verde());
            try {
                switch (opcion) {
                    case "1" -> crear();
                    case "2" -> buscar();
                    case "3" -> JUEGOS.listar().forEach(Main::mostrar);
                    case "4" -> actualizar();
                    case "5" -> eliminar();
                    case "6" -> consultaPedidos();
                    case "7" -> consultaGeneros();
                    case "8" -> consultaMasVendidos();
                    case "9" -> consultaFiltro();
                    case "10" -> crearCliente();
                    case "11" -> mostrar(pedirCliente());
                    case "12" -> CLIENTES.listar().forEach(Main::mostrar);
                    case "13" -> actualizarCliente();
                    case "14" -> eliminarCliente();
                    case "0" -> {
                        System.out.println("Hasta luego.");
                        return;
                    }
                    default -> System.out.println(Consola.aviso("Opción no válida."));
                }
            } catch (IllegalArgumentException | IllegalStateException e) {
                System.out.println(Consola.error("Error: " + e.getMessage()));
            } catch (jakarta.persistence.PersistenceException e) {
                System.out.println(Consola.error("Error de base de datos: " + e.getMessage()));
            } finally {
                enRespuesta = false;
                System.out.print(Consola.normal());
            }
        }
    }

    // ---------- CRUD ----------

    private static void crear() {
        String titulo = validarTexto(texto("Título: "), 120);
        String descripcion = validarTexto(texto("Descripción: "), 500);
        BigDecimal precio = validarPrecio(leer("Precio (ej. 19.99): ", BigDecimal::new));
        int stock = validarNoNegativo(leer("Stock de licencias: ", Integer::valueOf));
        LocalDate fecha = leer("Fecha de lanzamiento (AAAA-MM-DD): ", LocalDate::parse);
        Genero genero = pedirGenero(texto(listaGeneros() + "Id del género: "));
        Videojuego nuevo = JUEGOS.crear(new Videojuego(titulo, descripcion, precio, stock, fecha, genero));
        System.out.println("Creado con id " + nuevo.getId());
    }

    private static void buscar() {
        Videojuego v = pedirVideojuego();
        mostrar(v);
        System.out.println("   Descripción: " + v.getDescripcion());
    }

    private static void actualizar() {
        Videojuego v = pedirVideojuego();
        mostrar(v);
        System.out.println("Deja en blanco (Enter) lo que no quieras cambiar.");
        String titulo = texto("Nuevo título: ");
        if (!titulo.isEmpty()) v.setTitulo(validarTexto(titulo, 120));
        String descripcion = texto("Nueva descripción: ");
        if (!descripcion.isEmpty()) v.setDescripcion(validarTexto(descripcion, 500));
        BigDecimal precio = leerOpcional("Nuevo precio: ", BigDecimal::new);
        if (precio != null) v.setPrecio(validarPrecio(precio));
        Integer stock = leerOpcional("Nuevo stock: ", Integer::valueOf);
        if (stock != null) v.setStockLicencias(validarNoNegativo(stock));
        LocalDate fecha = leerOpcional("Nueva fecha (AAAA-MM-DD): ", LocalDate::parse);
        if (fecha != null) v.setFechaLanzamiento(fecha);
        String genero = texto(listaGeneros() + "Nuevo id de género: ");
        if (!genero.isEmpty()) v.setGenero(pedirGenero(genero));
        JUEGOS.actualizar(v);
        System.out.println("Actualizado.");
        mostrar(v);
    }

    private static void eliminar() {
        Videojuego v = pedirVideojuego();
        mostrar(v);
        if (texto("¿Seguro que quieres eliminarlo? (s/n): ").equalsIgnoreCase("s")) {
            JUEGOS.eliminar(v.getId());
            System.out.println("Eliminado.");
        } else {
            System.out.println(Consola.aviso("Cancelado."));
        }
    }

    // ---------- CRUD DE CLIENTES ----------

    private static void crearCliente() {
        String nombre = validarTexto(texto("Nombre: "), 100);
        String email = validarEmail(texto("Email: "));
        String pais = validarTexto(texto("País: "), 60);
        LocalDate fecha = leerOpcional("Fecha de registro (AAAA-MM-DD, Enter = hoy): ", LocalDate::parse);
        Cliente nuevo = CLIENTES.crear(new Cliente(nombre, email, pais, fecha == null ? LocalDate.now() : fecha));
        System.out.println("Cliente creado con id " + nuevo.getId());
    }

    private static void actualizarCliente() {
        Cliente c = pedirCliente();
        mostrar(c);
        System.out.println("Deja en blanco (Enter) lo que no quieras cambiar.");
        String nombre = texto("Nuevo nombre: ");
        if (!nombre.isEmpty()) c.setNombre(validarTexto(nombre, 100));
        String email = texto("Nuevo email: ");
        if (!email.isEmpty()) c.setEmail(validarEmail(email));
        String pais = texto("Nuevo país: ");
        if (!pais.isEmpty()) c.setPais(validarTexto(pais, 60));
        CLIENTES.actualizar(c);
        System.out.println("Cliente actualizado.");
        mostrar(c);
    }

    private static void eliminarCliente() {
        Cliente c = pedirCliente();
        mostrar(c);
        if (texto("¿Seguro que quieres eliminarlo? (s/n): ").equalsIgnoreCase("s")) {
            CLIENTES.eliminar(c.getId());
            System.out.println("Cliente eliminado.");
        } else {
            System.out.println(Consola.aviso("Cancelado."));
        }
    }

    // ---------- CONSULTAS ----------

    private static void consultaPedidos() {
        CATALOGO.listarClientes().forEach(c -> System.out.println("  " + c.getId() + ". " + c.getNombre()));
        List<Pedido> pedidos = CONSULTAS.pedidosDeCliente(leer("Id del cliente: ", Long::valueOf));
        System.out.println("\n--- CONSULTA 1: pedidos del cliente ---");
        if (pedidos.isEmpty()) {
            System.out.println(Consola.aviso("Sin pedidos (o el cliente no existe)."));
            return;
        }
        System.out.println("Cliente: " + pedidos.get(0).getCliente().getNombre());
        for (Pedido p : pedidos) {
            String pago = p.getPago() == null ? "sin pago"
                    : p.getPago().getMetodo() + " $" + p.getPago().getMonto();
            System.out.println("Pedido #" + p.getId() + " | " + p.getFecha() + " | " + p.getEstado() + " | " + pago);
            for (DetallePedido d : p.getDetalles()) {
                System.out.printf("    %d x %-22s $%s c/u = $%s%n", d.getCantidad(),
                        d.getVideojuego().getTitulo(), d.getPrecioUnitario(), d.calcularSubtotal());
            }
            System.out.println("    Total del pedido: $" + p.calcularTotal());
        }
    }

    private static void consultaGeneros() {
        System.out.println("\n--- CONSULTA 2: total vendido por género (pedidos pagados) ---");
        for (VentaGenero v : CONSULTAS.totalVendidoPorGenero()) {
            System.out.printf("%-12s $%s%n", v.genero(), v.total());
        }
    }

    private static void consultaMasVendidos() {
        int limite = leer("¿Cuántos juegos mostrar?: ", Integer::valueOf);
        if (limite < 1) throw new IllegalArgumentException("El límite debe ser mayor que cero.");
        System.out.println("\n--- CONSULTA 3: videojuegos más vendidos (pedidos pagados) ---");
        int puesto = 1;
        for (JuegoVendido j : CONSULTAS.videojuegosMasVendidos(limite)) {
            System.out.printf("%2d. %-22s %d unidades%n", puesto++, j.titulo(), j.unidades());
        }
    }

    private static void consultaFiltro() {
        System.out.println("Deja en blanco los filtros que no quieras usar.");
        Long genero = leerOpcional(listaGeneros() + "Id del género: ", Long::valueOf);
        BigDecimal min = leerOpcional("Precio mínimo: ", BigDecimal::new);
        BigDecimal max = leerOpcional("Precio máximo: ", BigDecimal::new);
        int pagina = leer("Página (desde 1): ", Integer::valueOf);
        int tamanio = leer("Tamaño de página: ", Integer::valueOf);
        PaginaVideojuegos r = CONSULTAS.filtrarVideojuegos(genero, min, max, pagina, tamanio);
        System.out.println("\n--- CONSULTA 4: filtro, orden por precio y paginación ---");
        System.out.println("Página " + r.pagina() + " de " + r.totalPaginas()
                + " | resultados totales: " + r.totalResultados());
        if (r.juegos().isEmpty()) System.out.println(Consola.aviso("No hay juegos en esta página."));
        r.juegos().forEach(Main::mostrar);
    }

    // ---------- Apoyo para leer y validar datos ----------

    private static void mostrar(Videojuego v) {
        System.out.printf("%3d | %-22s | %-10s | $%7s | stock %3d | %s%n", v.getId(), v.getTitulo(),
                v.getGenero().getNombre(), v.getPrecio(), v.getStockLicencias(), v.getFechaLanzamiento());
    }

    private static void mostrar(Cliente c) {
        System.out.printf("%3d | %-20s | %-28s | %-10s | %s%n", c.getId(), c.getNombre(), c.getEmail(),
                c.getPais(), c.getFechaRegistro());
    }

    private static Cliente pedirCliente() {
        Long id = leer("Id del cliente: ", Long::valueOf);
        return CLIENTES.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe un cliente con id " + id + "."));
    }

    private static String validarEmail(String s) {
        validarTexto(s, 150);
        if (!s.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new IllegalArgumentException("Email no válido.");
        }
        return s;
    }

    private static Videojuego pedirVideojuego() {
        Long id = leer("Id del videojuego: ", Long::valueOf);
        return JUEGOS.buscarPorId(id)
                .orElseThrow(() -> new IllegalArgumentException("No existe un videojuego con id " + id + "."));
    }

    private static String listaGeneros() {
        StringBuilder sb = new StringBuilder("Géneros:");
        CATALOGO.listarGeneros().forEach(g -> sb.append(" [").append(g.getId()).append("] ").append(g.getNombre()));
        return sb.append('\n').toString();
    }

    private static Genero pedirGenero(String idTexto) {
        return CATALOGO.listarGeneros().stream()
                .filter(g -> String.valueOf(g.getId()).equals(idTexto))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Género no válido."));
    }

    // true mientras se ejecuta una opción: su respuesta se pinta de verde
    private static boolean enRespuesta = false;

    // Las preguntas salen en color normal y, al responder, se vuelve al verde si toca
    private static String texto(String mensaje) {
        System.out.print(Consola.normal() + mensaje);
        String linea = TECLADO.nextLine().trim();
        if (enRespuesta) System.out.print(Consola.verde());
        return linea;
    }

    private static <T> T leer(String mensaje, Function<String, T> convertir) {
        T valor = leerOpcional(mensaje, convertir);
        if (valor == null) throw new IllegalArgumentException("Este dato es obligatorio.");
        return valor;
    }

    // Devuelve null si se deja en blanco
    private static <T> T leerOpcional(String mensaje, Function<String, T> convertir) {
        String s = texto(mensaje);
        if (s.isEmpty()) return null;
        try {
            return convertir.apply(s);
        } catch (NumberFormatException | DateTimeParseException e) {
            throw new IllegalArgumentException("Formato no válido: " + s);
        }
    }

    private static String validarTexto(String s, int maximo) {
        if (s.isEmpty() || s.length() > maximo) {
            throw new IllegalArgumentException("El texto es obligatorio y admite hasta " + maximo + " caracteres.");
        }
        return s;
    }

    private static BigDecimal validarPrecio(BigDecimal p) {
        if (p.signum() < 0 || p.compareTo(new BigDecimal("99999999.99")) > 0 || p.stripTrailingZeros().scale() > 2) {
            throw new IllegalArgumentException("Precio no válido (positivo y con máximo 2 decimales).");
        }
        return p.setScale(2);
    }

    private static int validarNoNegativo(int n) {
        if (n < 0) throw new IllegalArgumentException("El stock no puede ser negativo.");
        return n;
    }
}
