import java.util.concurrent.locks.ReentrantLock;

/**
 * Un cubierto de la mesa. Es el RECURSO COMPARTIDO: solo un filósofo
 * puede tenerlo a la vez (exclusión mutua).
 * <p>
 * Usamos un {@link ReentrantLock} "justo" (fair = true): si varios
 * filósofos esperan el mismo cubierto, se les da por orden de llegada.
 * Así ninguno se queda esperando eternamente (no hay inanición).
 */
public class Cubierto {

    /** Candado justo: el que lleva más tiempo esperando entra primero. */
    private final ReentrantLock lock = new ReentrantLock(true);

    /**
     * Coge el cubierto. Si está ocupado, el hilo se duerme (estado WAITING),
     * sin gastar CPU (nada de bucles de espera activa).
     *
     * @throws InterruptedException si interrumpen al hilo mientras espera
     */
    public void coger() throws InterruptedException {
        lock.lockInterruptibly();
    }

    /** Suelta el cubierto para que lo use el siguiente en la cola. */
    public void soltar() {
        lock.unlock();
    }
}
