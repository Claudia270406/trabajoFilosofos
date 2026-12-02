package PSP.UT2_EstadosHilos_G2.Mateo;


import java.lang.management.ManagementFactory;
import java.lang.management.ThreadMXBean;

public class EjecutorComparativa {

    private static final int N = 5;
    private static final int DURACION_SEGUNDOS = 15;
    private static final int REPETICIONES = 5;

    private static class Resultado {
        String estrategia;
        long comidas;
        double esperaMedia;
        long reintentos;
        int minimoComidas;
        boolean todosComen;
        boolean deadlock;

        Resultado(String estrategia, Metricas m,
                  long reintentos, boolean deadlock) {

            this.estrategia = estrategia;
            this.comidas = m.getComidasTotales();
            this.esperaMedia = m.getEsperaMediaGlobalMs();
            this.reintentos = reintentos;
            this.minimoComidas = m.getMinComidas();
            this.todosComen = minimoComidas > 0;
            this.deadlock = deadlock;
        }
    }

    private static Resultado ejecutar(
            String tipo) throws InterruptedException {

        Metricas metricas = new Metricas(N);

        EstrategiaComparativa estrategia;

        if (tipo.equals("A")) {
            estrategia = new EstrategiaSemaforoComparativa(N);
        } else {
            estrategia = new EstrategiaTryLockComparativa(metricas);
        }

        Thread[] hilos = new Thread[N];

        for (int i = 0; i < N; i++) {
            hilos[i] = new Thread(
                    new FilosofoComparativa(i + 1, estrategia, metricas),
                    "Filosofo-" + (i + 1)
            );
        }

        System.out.println("\n====================================");
        System.out.println("EJECUTANDO: " + estrategia.getNombre());
        System.out.println("Duración: " + DURACION_SEGUNDOS + " segundos");
        System.out.println("====================================");

        for (Thread hilo : hilos) {
            hilo.start();
        }

        Thread.sleep(DURACION_SEGUNDOS * 1000L);

        // Solicitar la parada de todos los filósofos.
        for (Thread hilo : hilos) {
            hilo.interrupt();
        }

        // Esperar a que terminen.
        for (Thread hilo : hilos) {
            hilo.join(5000);
        }

        boolean sigueVivo = false;

        for (Thread hilo : hilos) {
            if (hilo.isAlive()) {
                sigueVivo = true;
            }
        }

        ThreadMXBean bean = ManagementFactory.getThreadMXBean();
        long[] bloqueados = bean.findDeadlockedThreads();

        boolean deadlock =
                bloqueados != null || sigueVivo;

        if (sigueVivo) {
            for (Thread hilo : hilos) {
                System.err.println(
                    "ERROR: el hilo " + hilo.getName()
                    + " no ha terminado."
                );
            }
        }

        Resultado resultado = new Resultado(
                estrategia.getNombre(),
                metricas,
                estrategia.getReintentosFallidos(),
                deadlock
        );

        mostrarResultadoDetallado(metricas);

        return resultado;
    }

    private static void mostrarResultadoDetallado(Metricas m) {

        System.out.println("\n--- RESULTADOS POR FILÓSOFO ---");

        for (int id = 1; id <= N; id++) {
            System.out.printf(
                "Filósofo %d | Comidas: %d | "
                + "Espera media: %.2f ms | Reintentos: %d%n",
                id,
                m.getComidas(id),
                m.getEsperaMediaMs(id),
                m.getReintentos(id)
            );
        }
    }

    private static void mostrarTabla(Resultado[] resultados) {

        System.out.println("\n================ TABLA COMPARATIVA ================");
        System.out.printf(
            "%-38s | %10s | %13s | %12s | %10s | %10s%n",
            "Estrategia", "Comidas", "Espera (ms)",
            "Reintentos", "Todos comen", "Deadlock"
        );

        System.out.println(
            "-----------------------------------------------------------------------------------------------"
        );

        for (Resultado r : resultados) {
            System.out.printf(
                "%-38s | %10d | %13.2f | %12d | %10s | %10s%n",
                r.estrategia,
                r.comidas,
                r.esperaMedia,
                r.reintentos,
                r.todosComen ? "SÍ" : "NO",
                r.deadlock ? "SÍ" : "NO"
            );
        }
    }

    public static void main(String[] args) throws InterruptedException {

        long comidasA = 0;
        long comidasB = 0;
        double esperaA = 0;
        double esperaB = 0;
        long reintentosA = 0;
        long reintentosB = 0;
        boolean todosA = true;
        boolean todosB = true;
        boolean deadlockA = false;
        boolean deadlockB = false;

        for (int i = 1; i <= REPETICIONES; i++) {

            System.out.println("\n\n******** REPETICIÓN " + i
                    + " DE " + REPETICIONES + " ********");

            Resultado a = ejecutar("A");
            Resultado b = ejecutar("B");

            comidasA += a.comidas;
            comidasB += b.comidas;

            esperaA += a.esperaMedia;
            esperaB += b.esperaMedia;

            reintentosA += a.reintentos;
            reintentosB += b.reintentos;

            todosA &= a.todosComen;
            todosB &= b.todosComen;

            deadlockA |= a.deadlock;
            deadlockB |= b.deadlock;
        }

        Resultado[] finales = new Resultado[2];

        finales[0] = new Resultado(
                "A - Semáforo justo con N-1 permisos",
                new MetricasFinales(comidasA, esperaA, todosA),
                reintentosA,
                deadlockA
        );

        finales[1] = new Resultado(
                "B - ReentrantLock justo + tryLock",
                new MetricasFinales(comidasB, esperaB, todosB),
                reintentosB,
                deadlockB
        );

        // La tabla muestra medias de las cinco ejecuciones.
        for (Resultado r : finales) {
            r.comidas /= REPETICIONES;
            r.esperaMedia /= REPETICIONES;
            r.reintentos /= REPETICIONES;
        }

        mostrarTabla(finales);
    }

    // Permite crear resultados agregados sin repetir las ejecuciones.
    private static class MetricasFinales extends Metricas {
        private final long comidas;
        private final double espera;
        private final boolean todos;

        MetricasFinales(long comidas, double espera, boolean todos) {
            super(N);
            this.comidas = comidas;
            this.espera = espera;
            this.todos = todos;
        }

        @Override
        public long getComidasTotales() {
            return comidas;
        }

        @Override
        public double getEsperaMediaGlobalMs() {
            return espera;
        }

        @Override
        public int getMinComidas() {
            return todos ? 1 : 0;
        }
    }
}

