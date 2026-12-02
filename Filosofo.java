import java.util.Random;

/**
 * Un filósofo: hilo que repite "pensar -> coger cubiertos -> comer -> soltar".
 * <p>
 * Implementa {@link Runnable} (lo recomendado en el temario). No sabe cómo
 * se evita el deadlock: eso lo decide la {@link EstrategiaCena} recibida.
 */
public class Filosofo implements Runnable {

    // Tiempos en milisegundos (rango [MIN, MAX])
    private static final int PENSAR_MIN = 1000, PENSAR_MAX = 3000;
    private static final int COMER_MIN = 1000, COMER_MAX = 2000;

    private final int id;
    private final EstrategiaCena estrategia;
    private final Random azar = new Random();

    /** Veces que ha comido. Solo lo escribe su propio hilo; se lee tras join(). */
    private int comidas = 0;

    /**
     * @param id         número del filósofo (0..N-1)
     * @param estrategia estrategia usada para conseguir los cubiertos
     */
    public Filosofo(int id, EstrategiaCena estrategia) {
        this.id = id;
        this.estrategia = estrategia;
    }

    /** @return identificador del filósofo. */
    public int getId() {
        return id;
    }

    /** @return número de veces que ha comido (sirve para comprobar que no hay inanición). */
    public int getComidas() {
        return comidas;
    }

    /** Bucle de vida del filósofo; termina cuando lo interrumpen (interrupt()). */
    @Override
    public void run() {
        try {
            while (!Thread.currentThread().isInterrupted()) {
                pensar();
                estrategia.antesDeComer(this);   // se bloquea hasta tener los 2 cubiertos
                try {
                    comer();
                } finally {
                    estrategia.despuesDeComer(this); // siempre se sueltan, pase lo que pase
                }
            }
        } catch (InterruptedException e) {
            // Nos piden terminar: restauramos el flag y salimos del bucle
            Thread.currentThread().interrupt();
        }
        System.out.println("Filósofo " + id + " se levanta de la mesa (comió " + comidas + " veces)");
    }

    /** Pensar: duerme un tiempo aleatorio entre 1000 y 3000 ms. */
    private void pensar() throws InterruptedException {
        System.out.println("El filósofo " + id + " está pensando");
        Thread.sleep(PENSAR_MIN + azar.nextInt(PENSAR_MAX - PENSAR_MIN + 1));
    }

    /** Comer: duerme un tiempo aleatorio entre 1000 y 2000 ms. */
    private void comer() throws InterruptedException {
        System.out.println("Filósofo " + id + " comiendo");
        Thread.sleep(COMER_MIN + azar.nextInt(COMER_MAX - COMER_MIN + 1));
        comidas++;
    }
}
