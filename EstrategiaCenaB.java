package progamacionSeryProc.trabajoFilósofos;


public interface EstrategiaCenaB {

    /**
     * Bloquea al hilo llamante hasta que el filósofo dispone de sus dos cubiertos.
     *
     * @param id identificador del filósofo (1..5)
     * @throws InterruptedException si el hilo es interrumpido mientras espera
     */
    void tomarCubiertos(int id) throws InterruptedException;

    /**
     * Libera los dos cubiertos del filósofo. Debe llamarse solo tras un
     * {@link #tomarCubiertos(int)} exitoso.
     *
     * @param id identificador del filósofo (1..5)
     */
    void soltarCubiertos(int id);

    /**
     * @return número acumulado de intentos fallidos de adquirir ambos cubiertos
     *         (0 si la estrategia no reintenta)
     */
    long getReintentosFallidos();

    /** @return nombre legible de la estrategia, para la tabla comparativa */
    String getNombre();
}

