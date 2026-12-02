/**
 * La mesa redonda: contiene los cubiertos y sabe cuáles tiene cada filósofo.
 * <p>
 * Con N filósofos hay N cubiertos, colocados en círculo:
 * <pre>
 *   cubierto 0 - filósofo 0 - cubierto 1 - filósofo 1 - ... - cubierto N-1 - filósofo N-1 - (vuelta al cubierto 0)
 * </pre>
 * El filósofo i tiene el cubierto i a su izquierda y el (i+1) a su derecha.
 */
public class Mesa {

    private final Cubierto[] cubiertos;

    /**
     * @param numFilosofos número de filósofos (y de cubiertos) en la mesa
     */
    public Mesa(int numFilosofos) {
        cubiertos = new Cubierto[numFilosofos];
        for (int i = 0; i < numFilosofos; i++) {
            cubiertos[i] = new Cubierto();
        }
    }

    /** @return número de filósofos sentados a la mesa. */
    public int getNumFilosofos() {
        return cubiertos.length;
    }

    /**
     * @param id identificador del filósofo
     * @return cubierto que tiene a su izquierda
     */
    public Cubierto getIzquierdo(int id) {
        return cubiertos[id];
    }

    /**
     * @param id identificador del filósofo
     * @return cubierto que tiene a su derecha (el último "da la vuelta" al 0)
     */
    public Cubierto getDerecho(int id) {
        return cubiertos[(id + 1) % cubiertos.length];
    }
}
