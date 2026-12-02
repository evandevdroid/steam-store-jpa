package steam.repositorio;

import java.math.BigDecimal;

/* Fila del resultado de la consulta 2 (no es una entidad, solo transporta datos). */
public record VentaGenero(String genero, BigDecimal total) {
}
