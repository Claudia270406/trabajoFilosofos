package PSP.UT2_EstadosHilos_G2.Mateo;


import java.util.concurrent.TimeUnit;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.atomic.LongAdder;

public class EstrategiaTryLockComparativa
        implements EstrategiaComparativa {

    private static final int N = 5;
    private static final long TIMEOUT_MS = 200;
    private static final int BACKOFF_MIN = 10;
    private static final int BACKOFF_MAX = 100;

    private final ReentrantLock[] cubiertos = new ReentrantLock[N];
    private final LongAdder reintentos = new LongAdder();
    private final Metricas metricas;

    public EstrategiaTryLockComparativa(Metricas metricas) {
        this.metricas = metricas;

        for (int i = 0; i < N; i++) {
            cubiertos[i] = new ReentrantLock(true);
        }
    }

    @Override
    public void tomarCubiertos(int id) throws InterruptedException {

        int indiceIzquierdo = id - 1;
        int indiceDerecho = id % N;

        while (true) {

            cubiertos[indiceIzquierdo].lockInterruptibly();

            boolean conseguido = false;

            try {
                conseguido = cubiertos[indiceDerecho]
                        .tryLock(TIMEOUT_MS, TimeUnit.MILLISECONDS);

                if (conseguido) {
                    return;
                }

            } finally {
                if (!conseguido) {
                    cubiertos[indiceIzquierdo].unlock();
                }
            }

            reintentos.increment();
            metricas.registrarReintento(id);

            int espera = ThreadLocalRandom.current()
                    .nextInt(BACKOFF_MIN, BACKOFF_MAX + 1);

            Thread.sleep(espera);
        }
    }

    @Override
    public void soltarCubiertos(int id) {
        int izquierdo = id - 1;
        int derecho = id % N;

        cubiertos[derecho].unlock();
        cubiertos[izquierdo].unlock();
    }

    @Override
    public String getNombre() {
        return "B - ReentrantLock justo + tryLock";
    }

    @Override
    public long getReintentosFallidos() {
        return reintentos.sum();
    }
}

