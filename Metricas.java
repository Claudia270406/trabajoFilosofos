package PSP.UT2_EstadosHilos_G2.Mateo;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.LongAdder;

public class Metricas {

    private final int numFilosofos;

    // Comidas completadas por filósofo.
    private final ConcurrentHashMap<Integer, AtomicInteger> comidas =
            new ConcurrentHashMap<>();

    // Tiempo total de espera, en nanosegundos, por filósofo.
    private final ConcurrentHashMap<Integer, LongAdder> esperaTotal =
            new ConcurrentHashMap<>();

    // Número de muestras de espera por filósofo.
    private final ConcurrentHashMap<Integer, AtomicInteger> muestrasEspera =
            new ConcurrentHashMap<>();

    // Reintentos fallidos por filósofo.
    private final ConcurrentHashMap<Integer, LongAdder> reintentos =
            new ConcurrentHashMap<>();

    public Metricas(int numFilosofos) {
        this.numFilosofos = numFilosofos;

        for (int id = 1; id <= numFilosofos; id++) {
            comidas.put(id, new AtomicInteger(0));
            esperaTotal.put(id, new LongAdder());
            muestrasEspera.put(id, new AtomicInteger(0));
            reintentos.put(id, new LongAdder());
        }
    }

    public void registrarComida(int id) {
        comidas.get(id).incrementAndGet();
    }

    public void registrarEspera(int id, long tiempoNs) {
        esperaTotal.get(id).add(tiempoNs);
        muestrasEspera.get(id).incrementAndGet();
    }

    public void registrarReintento(int id) {
        reintentos.get(id).increment();
    }

    public int getComidas(int id) {
        return comidas.get(id).get();
    }

    public long getComidasTotales() {
        long total = 0;

        for (AtomicInteger contador : comidas.values()) {
            total += contador.get();
        }

        return total;
    }

    public double getEsperaMediaMs(int id) {
        int muestras = muestrasEspera.get(id).get();

        if (muestras == 0) {
            return 0;
        }

        return esperaTotal.get(id).sum()
                / (double) muestras / 1_000_000.0;
    }

    public double getEsperaMediaGlobalMs() {
        long totalNs = 0;
        int totalMuestras = 0;

        for (int id = 1; id <= numFilosofos; id++) {
            totalNs += esperaTotal.get(id).sum();
            totalMuestras += muestrasEspera.get(id).get();
        }

        if (totalMuestras == 0) {
            return 0;
        }

        return totalNs / (double) totalMuestras / 1_000_000.0;
    }

    public long getReintentos(int id) {
        return reintentos.get(id).sum();
    }

    public long getReintentosTotales() {
        long total = 0;

        for (LongAdder contador : reintentos.values()) {
            total += contador.sum();
        }

        return total;
    }

    public int getMinComidas() {
        int minimo = Integer.MAX_VALUE;

        for (AtomicInteger contador : comidas.values()) {
            minimo = Math.min(minimo, contador.get());
        }

        return minimo;
    }
}

