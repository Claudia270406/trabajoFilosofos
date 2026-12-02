package progamacionSeryProc.trabajoFilósofos;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.ThreadLocalRandom;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.util.concurrent.atomic.LongAdder;



public class EstrategiaB {
    private static final int N = 5;
    private static final int DURACION_S = 15;

    private static final Object CONSOLA = new Object();
    private static final AtomicIntegerArray comidas = new AtomicIntegerArray(N + 1);
    private static final LongAdder esperaTotalNs = new LongAdder();
    private static final LongAdder numEsperas = new LongAdder();

    /**
     * Imprime una línea sin que se mezcle con las de otros hilos.
     *
     * @param msg línea a imprimir
     */
    private static void log(String msg) {
        synchronized (CONSOLA) {
            System.out.println(msg);
        }
    }

    //ooooo
    /**
     * Ciclo de vida de un filósofo: pensar, pedir cubiertos, comer, soltar.
     *
     * @param id identificador (1..5)
     * @param e estrategia de sincronización a utilizar
     */
    private static void vivir(int id, EstrategiaCenaB e) {
        int izq = id, der = id % N + 1;
        try {
            while (!Thread.currentThread().isInterrupted()) {
                Thread.sleep(ThreadLocalRandom.current().nextLong(1000, 3001)); // pensar

                log("[FILÓSOFO " + id + "] Estado: HAMBRIENTO. Solicitando cubiertos (Izq: "
                        + izq + ", Der: " + der + ")...");
                long t0 = System.nanoTime();
                e.tomarCubiertos(id);
                try {
                    esperaTotalNs.add(System.nanoTime() - t0);
                    numEsperas.increment();
                    Thread.sleep(ThreadLocalRandom.current().nextLong(1000, 2001)); // comer
                    int n = comidas.incrementAndGet(id);
                    log("[FILÓSOFO " + id + "] Estado: COMIENDO (Comida #" + n
                            + " finalizada con éxito).");
                } finally {
                    e.soltarCubiertos(id);
                }
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt(); // parada limpia
        }
    }

    /**
     * Punto de entrada: ejecuta 15 s, detiene los hilos con {@code shutdownNow}
     * y muestra el resumen.
     *
     * @param args no se usan
     * @throws InterruptedException si el hilo principal es interrumpido
     */
    public static void main(String[] args) throws InterruptedException {
        EstrategiaCenaB estrategia = new EstrategiaTryLockB();
        ExecutorService pool = Executors.newFixedThreadPool(N);
        for (int i = 1; i <= N; i++) {
            final int id = i;
            pool.submit(() -> vivir(id, estrategia));
        }
        TimeUnit.SECONDS.sleep(DURACION_S);
        pool.shutdownNow();
        pool.awaitTermination(5, TimeUnit.SECONDS);

        int total = 0;
        for (int i = 1; i <= N; i++) {
            System.out.println("Filósofo " + i + ": " + comidas.get(i) + " comidas");
            total += comidas.get(i);
        }
        long medioMs = numEsperas.sum() == 0 ? 0
                : TimeUnit.NANOSECONDS.toMillis(esperaTotalNs.sum() / numEsperas.sum());
        System.out.println("Estrategia B: Total comidas = " + total
                + " | Tiempo medio espera = " + medioMs + "ms"
                + " | Reintentos fallidos = " + estrategia.getReintentosFallidos());
    }
}
