package steam.repositorio;

import steam.modelo.Videojuego;

import java.util.List;

/* Resultado de la consulta 4: los juegos de una página y los datos de la paginación. */
public record PaginaVideojuegos(List<Videojuego> juegos, int pagina, long totalResultados, int totalPaginas) {
}
