# steam-store-jpa

Examen Práctico de Persistencia de Datos (UPS). Demo local de consola.

## Negocio

Tienda de videojuegos digitales inspirada en Steam. Los clientes hacen pedidos de licencias,
cada pedido tiene detalles y, si se pagó, un pago. Todos los datos son inventados.
No hay web, hosting ni pasarela de pago.

## Diagrama de clases

```mermaid
classDiagram
    class Cliente { Long id; String nombre; String email; String pais; LocalDate fechaRegistro }
    class Genero { Long id; String nombre }
    class Videojuego { Long id; String titulo; String descripcion; BigDecimal precio; int stockLicencias; LocalDate fechaLanzamiento }
    class Pedido { Long id; LocalDate fecha; EstadoPedido estado }
    class DetallePedido { Long id; int cantidad; BigDecimal precioUnitario }
    class Pago { Long id; BigDecimal monto; MetodoPago metodo; LocalDate fecha }
    class EstadoPedido { <<enumeration>> PENDIENTE PAGADO CANCELADO }
    class MetodoPago { <<enumeration>> TARJETA BILLETERA_DIGITAL TRANSFERENCIA }

    Videojuego "*" --> "1" Genero : ManyToOne
    Pedido "*" --> "1" Cliente : ManyToOne
    Pedido "1" *-- "*" DetallePedido : OneToMany
    DetallePedido "*" --> "1" Videojuego : ManyToOne
    Pedido "1" -- "0..1" Pago : OneToOne
    Pedido --> EstadoPedido
    Pago --> MetodoPago
```

## Cómo ejecutar

Requisitos: JDK 17 o superior y Maven. La primera vez Maven necesita internet para bajar dependencias.

```bash
mvn compile exec:java
```

La base se guarda en `data/`. Los datos de prueba se cargan solo si está vacía.
Para empezar de cero, borra la carpeta `data/`.

## Dónde está cada cosa

Las rutas Java parten de `src/main/java/steam/`.

| Elemento | Ubicación |
|---|---|
| EntityManagerFactory y EntityManager | `util/JPAUtil.java` |
| persistence.xml | `src/main/resources/META-INF/persistence.xml` |
| Entidad Cliente | `modelo/Cliente.java` |
| Entidad Genero | `modelo/Genero.java` |
| Entidad Videojuego | `modelo/Videojuego.java` |
| Entidad Pedido | `modelo/Pedido.java` |
| Entidad DetallePedido | `modelo/DetallePedido.java` |
| Entidad Pago | `modelo/Pago.java` |
| Enums | `modelo/EstadoPedido.java`, `modelo/MetodoPago.java` |
| CRUD de Videojuego | `repositorio/VideojuegoRepositorio.java` |
| Consulta 1: pedidos de un cliente (JOIN FETCH) | `repositorio/ConsultasJPQL.java`, `pedidosDeCliente` |
| Consulta 2: total vendido por género | `repositorio/ConsultasJPQL.java`, `totalVendidoPorGenero` |
| Consulta 3: videojuegos más vendidos | `repositorio/ConsultasJPQL.java`, `videojuegosMasVendidos` |
| Consulta 4: filtro, orden y paginación | `repositorio/ConsultasJPQL.java`, `filtrarVideojuegos` |
| Listas de apoyo del menú | `repositorio/CatalogoRepositorio.java` |
| Datos de prueba | `datos/CargadorDatos.java` |
| Menú | `Main.java` |

## Decisiones

- Las consultas de ventas (2 y 3) cuentan solo pedidos `PAGADO`.
- No se puede eliminar un videojuego que aparece en pedidos, para no perder el historial.
- `Pedido` es el dueño de la relación con `Pago` (columna `pago_id`).
