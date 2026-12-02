/**
 * Contrato común de las estrategias para evitar el deadlock.
 * <p>
 * El filósofo no sabe CÓMO se consiguen los cubiertos: solo llama a
 * {@link #antesDeComer} y {@link #despuesDeComer}. Gracias a esto la
 * Estrategia A y la Estrategia B son intercambiables en el {@code Main}
 * sin tocar el código del filósofo (patrón Strategy).
 */
public interface EstrategiaCena {

    /**
     * Bloquea al filósofo hasta que pueda comer con seguridad
     * (cuando vuelve, ya tiene sus dos cubiertos).
     *
     * @param f filósofo que quiere comer
     * @throws InterruptedException si lo interrumpen mientras espera
     */
    void antesDeComer(Filosofo f) throws InterruptedException;

    /**
     * Suelta los cubiertos (y todo lo que la estrategia haya reservado).
     *
     * @param f filósofo que ha terminado de comer
     */
    void despuesDeComer(Filosofo f);

    /** @return nombre de la estrategia, para mostrarlo por pantalla. */
    String getNombre();
}
