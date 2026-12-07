package steam.util;

/*
 * Qué es y por qué existe:
 * Muestra una animación corta y el título al arrancar el programa. Es solo decoración:
 * no tiene nada de JPA. Usa solo caracteres ASCII simples para que se vea bien en cualquier consola.
 * Se salta cuando la salida no es una terminal o con -Dsteam.color=false (igual que los colores).
 */
public final class Bienvenida {

    private static final String[] TITULO = {
            " ____ _____ _____    _    __  __   ____ _____ ___  ____  _____",
            "/ ___|_   _| ____|  / \\  |  \\/  | / ___|_   _/ _ \\|  _ \\| ____|",
            "\\___ \\ | | |  _|   / _ \\ | |\\/| | \\___ \\ | || | | | |_) |  _|",
            " ___) || | | |___ / ___ \\| |  | |  ___) || || |_| |  _ <| |___",
            "|____/ |_| |_____/_/   \\_\\_|  |_| |____/ |_| \\___/|_| \\_\\_____|"
    };

    private static final int ANCHO_BARRA = 24;
    private static final int PAUSA_MS = 70; // 24 cuadros x 70 ms = 1.7 s como máximo
    private static final char[] GIRO = {'|', '/', '-', '\\'};

    private Bienvenida() {
    }

    public static void mostrar() {
        if (!Consola.activo()) {
            return; // sin terminal (por ejemplo, salida a un archivo): no se dibuja nada
        }
        animarCarga();
        System.out.println(Consola.cian());
        for (String linea : TITULO) {
            System.out.println("  " + linea);
        }
        System.out.println(Consola.normal() + "        Tienda de videojuegos  |  JPA + Hibernate + H2");
    }

    // Barra de carga con un control de videojuego que avanza: [====<o>    ]
    private static void animarCarga() {
        for (int i = 0; i <= ANCHO_BARRA; i++) {
            StringBuilder barra = new StringBuilder("\r  [");
            for (int j = 0; j < ANCHO_BARRA; j++) {
                barra.append(j < i ? '=' : ' ');
            }
            barra.append("] ").append(GIRO[i % GIRO.length])
                 .append(" Cargando la tienda ").append(i * 100 / ANCHO_BARRA).append("%  ");
            if (i < ANCHO_BARRA) {
                barra.replace(4 + i, Math.min(4 + i + 3, 4 + ANCHO_BARRA), "<o>".substring(0, Math.min(3, ANCHO_BARRA - i)));
            }
            System.out.print(Consola.verde() + barra + Consola.normal());
            System.out.flush();
            try {
                Thread.sleep(PAUSA_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        System.out.println();
    }
}
