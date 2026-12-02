package progamacionSeryProc.trabajoFilósofos;

import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.LongAdder;
import java.util.concurrent.locks.ReentrantLock;

public class EstrategiaTryLockB implements EstrategiaCenaB {
    /** Número de filósofos y de cubiertos. */
    private static final int N = 5;
    /** Tiempo máximo (ms) de espera por el segundo cubierto. */
    private static final long TIMEOUT_MS = 200;
    /** Rango (ms) del back-off aleatorio tras un intento fallido. */
    private static final long BACKOFF_MIN_MS = 10;
    private static final long BACKOFF_MAX_MS = 100;

    /** Cubiertos compartidos; el índice i es el cubierto i+1. */
    private final ReentrantLock[] cubiertos = new ReentrantLock[N];
    /** Contador thread-safe de intentos fallidos. */
    private final LongAdder reintentosFallidos = new LongAdder();

    /** Crea la mesa con cinco cubiertos justos (FIFO). */
    public EstrategiaTryLockB() {
        for (int i = 0; i < N; i++) {
            cubiertos[i] = new ReentrantLock(true);
        }
    }

    /**
     * Adquiere ambos cubiertos del filósofo. Repite el protocolo
     * "coger izquierdo, intentar derecho con timeout, soltar si falla"
     * hasta tener éxito.
     *
     * @param id identificador del filósofo (1..5)
     * @throws InterruptedException si se interrumpe durante la espera; en ese
     *         caso no queda ningún cubierto retenido
     */
    @Override
    public void tomarCubiertos(int id) throws InterruptedException {
        ReentrantLock izq = cubiertos[izquierdo(id)];
        ReentrantLock der = cubiertos[derecho(id)];

        while (true) {
            izq.lockInterruptibly();
            boolean exito = false;
            try {
                if (der.tryLock(TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
                    exito = true;
                    return; // tiene ambos cubiertos
                }
            } finally {
                if (!exito) {
                    izq.unlock(); // libera también si hay interrupción
                }
            }
            reintentosFallidos.increment();
            Thread.sleep(ThreadLocalRandom.current()
                    .nextLong(BACKOFF_MIN_MS, BACKOFF_MAX_MS + 1));
        }
    }

    /**
     * Libera ambos cubiertos del filósofo.
     *
     * @param id identificador del filósofo (1..5)
     */
    @Override
    public void soltarCubiertos(int id) {
        cubiertos[derecho(id)].unlock();
        cubiertos[izquierdo(id)].unlock();
    }

    /** @return total de intentos fallidos acumulados por todos los filósofos */
    @Override
    public long getReintentosFallidos() {
        return reintentosFallidos.sum();
    }

    /** @return nombre de la estrategia */
    @Override
    public String getNombre() {
        return "B (ReentrantLock justo + tryLock con timeout)";
    }

    /**
     * @param id filósofo (1..5)
     * @return índice (0..4) del cubierto izquierdo; el filósofo i usa el cubierto i
     */
    private static int izquierdo(int id) {
        return id - 1;
    }

    /**
     * @param id filósofo (1..5)
     * @return índice (0..4) del cubierto derecho; el filósofo i usa también el i+1
     */
    private static int derecho(int id) {
        return id % N;
    }

}
