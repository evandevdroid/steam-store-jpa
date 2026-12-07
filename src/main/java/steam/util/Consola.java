package steam.util;

/*
 * Qué es y por qué existe:
 * Da color a las respuestas del menú: verde = salió bien, rojo = error, amarillo = aviso.
 * Si la consola no admite colores (o la salida va a un archivo), no imprime nada extra.
 * Para apagar los colores: variable de entorno NO_COLOR o -Dsteam.color=false.
 * No tiene nada que ver con JPA: solo cambia cómo se ve el texto.
 */
public final class Consola {

    private static final boolean ACTIVO = detectar();

    private static final String VERDE = "\u001B[32m";
    private static final String ROJO = "\u001B[31m";
    private static final String AMARILLO = "\u001B[33m";
    private static final String NORMAL = "\u001B[0m";
    private static final String CIAN = "\u001B[36m";

    private Consola() {
    }

    // true si la consola admite colores y animación
    public static boolean activo() { return ACTIVO; }

    public static String cian() { return ACTIVO ? CIAN : ""; }

    // Lo que se imprima después de esto sale en verde (la respuesta de una opción)
    public static String verde() { return ACTIVO ? VERDE : ""; }

    // Vuelve al color normal de la consola
    public static String normal() { return ACTIVO ? NORMAL : ""; }

    public static String error(String texto) { return ACTIVO ? ROJO + texto + NORMAL : texto; }

    public static String aviso(String texto) { return ACTIVO ? AMARILLO + texto + NORMAL : texto; }

    private static boolean detectar() {
        String forzado = System.getProperty("steam.color");
        if ("false".equalsIgnoreCase(forzado) || System.getenv("NO_COLOR") != null) {
            return false;
        }
        if ("true".equalsIgnoreCase(forzado)) {
            return true;
        }
        if (System.console() == null) {
            return false; // salida redirigida a un archivo: sin códigos de color
        }
        if (System.getProperty("os.name", "").toLowerCase().startsWith("windows")) {
            // En la consola clásica de Windows hay que activar los colores ANSI.
            // Ejecutar "cmd /c" vacío en la misma consola los deja activados.
            try {
                new ProcessBuilder("cmd", "/c", "").inheritIO().start().waitFor();
            } catch (Exception e) {
                if (e instanceof InterruptedException) Thread.currentThread().interrupt();
                return false;
            }
        }
        return true;
    }
}
