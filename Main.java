/**
 * Programa principal: crea la mesa, elige la estrategia, lanza un hilo por
 * filósofo, los deja cenar un tiempo y los detiene mostrando cuántas veces
 * comió cada uno.
 * <p>
 * Uso: {@code java Main [segundos]}  (por defecto 30 s)
 */
public class Main {

    private static final int NUM_FILOSOFOS = 5;

    /**
     * @param args opcional: segundos que dura la simulación
     * @throws InterruptedException si interrumpen al hilo principal
     */
    public static void main(String[] args) throws InterruptedException {
        int segundos = (args.length > 0) ? Integer.parseInt(args[0]) : 30;

        // 1º Se crean los recursos compartidos (la mesa con sus cubiertos)
        Mesa mesa = new Mesa(NUM_FILOSOFOS);

        // 2º Se elige la estrategia. Para probar la B bastaría cambiar esta línea.
        EstrategiaCena estrategia = new EstrategiaSemaforo(mesa);
        System.out.println("Usando: " + estrategia.getNombre());

        // 3º Se crean y lanzan los hilos (siempre en este orden: recursos y luego hilos)
        Filosofo[] filosofos = new Filosofo[NUM_FILOSOFOS];
        Thread[] hilos = new Thread[NUM_FILOSOFOS];
        for (int i = 0; i < NUM_FILOSOFOS; i++) {
            filosofos[i] = new Filosofo(i, estrategia);
            hilos[i] = new Thread(filosofos[i], "Filosofo-" + i);
            hilos[i].start();
        }

        // 4º Dejamos cenar y luego pedimos a todos que terminen
        Thread.sleep(segundos * 1000L);
        for (Thread h : hilos) {
            h.interrupt();
        }

        // 5º El hilo principal espera a que todos acaben (join)
        for (Thread h : hilos) {
            h.join();
        }

        // 6º Resumen: si todos comieron, no hubo deadlock ni inanición
        System.out.println("\n--- Resumen de comidas ---");
        for (Filosofo f : filosofos) {
            System.out.println("Filósofo " + f.getId() + ": " + f.getComidas());
        }
    }
}
