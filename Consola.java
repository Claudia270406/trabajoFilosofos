package PSP.UT2_EstadosHilos_G2.Mateo;


public class Consola {

    private static final Object BLOQUEO_CONSOLA = new Object();

    public static void hambriento(int id) {
        int izquierdo = id;
        int derecho = id % 5 + 1;

        synchronized (BLOQUEO_CONSOLA) {
            System.out.printf(
                "[FILÓSOFO %d] Estado: HAMBRIENTO. "
                + "Solicitando cubiertos (Izq: %d, Der: %d)...%n",
                id, izquierdo, derecho
            );
        }
    }

    public static void comiendo(int id) {
        synchronized (BLOQUEO_CONSOLA) {
            System.out.printf(
                "[FILÓSOFO %d] Estado: COMIENDO.%n", id
            );
        }
    }

    public static void pensando(int id) {
        synchronized (BLOQUEO_CONSOLA) {
            System.out.printf(
                "[FILÓSOFO %d] Estado: PENSANDO.%n", id
            );
        }
    }

    public static void comidaTerminada(int id) {
        synchronized (BLOQUEO_CONSOLA) {
            System.out.printf(
                "[FILÓSOFO %d] Ha terminado de comer.%n", id
            );
        }
    }
}
