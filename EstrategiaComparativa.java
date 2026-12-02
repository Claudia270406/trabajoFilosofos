package PSP.UT2_EstadosHilos_G2.Mateo;


public interface EstrategiaComparativa {

    void tomarCubiertos(int id) throws InterruptedException;

    void soltarCubiertos(int id);

    String getNombre();

    long getReintentosFallidos();
}

