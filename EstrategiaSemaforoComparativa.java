package PSP.UT2_EstadosHilos_G2.Mateo;


import PSP.UT2_EstadosHilos_G2.Rodrigo.Mesa;
import PSP.UT2_EstadosHilos_G2.Rodrigo.Cubierto;

import java.util.concurrent.Semaphore;

public class EstrategiaSemaforoComparativa
        implements EstrategiaComparativa {

    private final Mesa mesa;
    private final Semaphore semaforo;

    public EstrategiaSemaforoComparativa(int numFilosofos) {
        this.mesa = new Mesa(numFilosofos);
        this.semaforo = new Semaphore(numFilosofos - 1, true);
    }

    @Override
    public void tomarCubiertos(int id) throws InterruptedException {

        semaforo.acquire();

        Cubierto izquierdo = mesa.getIzquierdo(id - 1);
        Cubierto derecho = mesa.getDerecho(id - 1);

        boolean izquierdoCogido = false;

        try {
            izquierdo.coger();
            izquierdoCogido = true;

            derecho.coger();

        } catch (InterruptedException e) {

            if (izquierdoCogido) {
                izquierdo.soltar();
            }

            semaforo.release();
            throw e;
        }
    }

    @Override
    public void soltarCubiertos(int id) {

        Cubierto izquierdo = mesa.getIzquierdo(id - 1);
        Cubierto derecho = mesa.getDerecho(id - 1);

        derecho.soltar();
        izquierdo.soltar();

        semaforo.release();
    }

    @Override
    public String getNombre() {
        return "A - Semáforo justo con N-1 permisos";
    }

    @Override
    public long getReintentosFallidos() {
        return 0;
    }
}
