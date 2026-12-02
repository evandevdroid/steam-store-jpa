package steam.util;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

import java.util.logging.Level;
import java.util.logging.Logger;

/*
 * Qué es y por qué existe:
 * Es el único lugar donde se crea el EntityManagerFactory y se entregan los EntityManager.
 * La fábrica es pesada, así que se crea una sola vez. El EntityManager es liviano:
 * se pide uno por operación y se cierra al terminar.
 */
public final class JPAUtil {

    // Se guarda la referencia para que Java no pierda la configuración del log
    private static final Logger LOG_HIBERNATE = Logger.getLogger("org.hibernate");

    private static EntityManagerFactory fabrica;

    private JPAUtil() {
    }

    private static synchronized EntityManagerFactory obtenerFabrica() {
        if (fabrica == null) {
            // Ocultamos los mensajes informativos para que el menú se lea bien (los errores sí salen)
            LOG_HIBERNATE.setLevel(Level.SEVERE);
            // "steamPU" es el nombre de la unidad definida en persistence.xml
            fabrica = Persistence.createEntityManagerFactory("steamPU");
        }
        return fabrica;
    }

    public static EntityManager obtenerEntityManager() {
        return obtenerFabrica().createEntityManager();
    }

    public static synchronized void cerrar() {
        if (fabrica != null && fabrica.isOpen()) {
            fabrica.close();
        }
        fabrica = null;
    }
}
