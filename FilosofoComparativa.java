package PSP.UT2_EstadosHilos_G2.Mateo;


import java.util.concurrent.ThreadLocalRandom;

public class FilosofoComparativa implements Runnable {

    private final int id;
    private final EstrategiaComparativa estrategia;
    private final Metricas metricas;

    public FilosofoComparativa(
            int id,
            EstrategiaComparativa estrategia,
            Metricas metricas) {

        this.id = id;
        this.estrategia = estrategia;
        this.metricas = metricas;
    }

    private void dormir(int minimo, int maximo)
            throws InterruptedException {

        int tiempo = ThreadLocalRandom.current()
                .nextInt(minimo, maximo + 1);

        Thread.sleep(tiempo);
    }

    @Override
    public void run() {

        try {
            while (!Thread.currentThread().isInterrupted()) {

                // Pensar.
                Consola.pensando(id);
                dormir(1000, 3000);

                // Solicitar cubiertos.
                long inicioEspera = System.nanoTime();

                Consola.hambriento(id);

                estrategia.tomarCubiertos(id);

                long tiempoEspera = System.nanoTime() - inicioEspera;
                metricas.registrarEspera(id, tiempoEspera);

                try {
                    // Comer.
                    Consola.comiendo(id);
                    dormir(1000, 2000);

                    metricas.registrarComida(id);
                    Consola.comidaTerminada(id);

                } finally {
                    estrategia.soltarCubiertos(id);
                }
            }

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }
}

