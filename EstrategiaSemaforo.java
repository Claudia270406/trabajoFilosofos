import java.util.concurrent.Semaphore;

/**
 * ESTRATEGIA A: semáforo que limita a N-1 filósofos "intentando comer".
 * <p>
 * Idea: con 5 filósofos solo dejamos que 4 a la vez intenten coger
 * cubiertos. Con 5 cubiertos y solo 4 filósofos compitiendo, siempre
 * sobra al menos un cubierto, así que al menos un filósofo consigue sus dos
 * (principio del palomar). Por tanto es IMPOSIBLE que todos se queden con
 * un cubierto en la mano esperando el del vecino: no hay deadlock.
 * <p>
 * Sin starvation: el semáforo es "fair" (justo, cola FIFO) y los cubiertos
 * usan un lock justo. Sin espera activa: acquire() y lock() duermen el hilo.
 */
public class EstrategiaSemaforo implements EstrategiaCena {

    private final Mesa mesa;

    /** Semáforo con N-1 permisos; el 'true' lo hace justo (fair). */
    private final Semaphore sala;

    /**
     * @param mesa mesa de la que se obtienen los cubiertos
     */
    public EstrategiaSemaforo(Mesa mesa) {
        this.mesa = mesa;
        this.sala = new Semaphore(mesa.getNumFilosofos() - 1, true);
    }

    @Override
    public void antesDeComer(Filosofo f) throws InterruptedException {
        // 1º Pedir permiso para "entrar en la sala" (máximo N-1 dentro)
        sala.acquire();

        Cubierto izq = mesa.getIzquierdo(f.getId());
        Cubierto der = mesa.getDerecho(f.getId());
        boolean tieneIzq = false;
        boolean tieneDer = false;
        try {
            // 2º Coger los dos cubiertos (siempre izquierdo y luego derecho)
            izq.coger();
            tieneIzq = true;
            der.coger();
            tieneDer = true;
        } finally {
            // Si nos interrumpen a medias, devolvemos lo que tuviéramos
            // para no dejar recursos bloqueados para siempre.
            if (!tieneDer) {
                if (tieneIzq) {
                    izq.soltar();
                }
                sala.release();
            }
        }
    }

    @Override
    public void despuesDeComer(Filosofo f) {
        // Soltamos en orden inverso al que cogimos y salimos de la sala
        mesa.getDerecho(f.getId()).soltar();
        mesa.getIzquierdo(f.getId()).soltar();
        sala.release(); // otro filósofo puede entrar
    }

    @Override
    public String getNombre() {
        return "Estrategia A (semáforo justo con N-1 permisos)";
    }
}
