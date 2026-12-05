import java.io.IOException;
import java.util.concurrent.Semaphore;

public class Lectores extends Thread{

    private Fichero fichero;
    private String pais;

    public Lectores(Fichero fichero, String pais) {
        this.fichero = fichero;
        this.pais = pais;
    }

    @Override
    public void run() {

        try {
            String capital = null;

            while (capital == null) {

                fichero.entrarLector();

                Semaphore semaforoEspera = null;

                try {
                    capital = fichero.buscarCapital(pais);

                    if (capital == null) {
                        semaforoEspera = fichero.lectorEnEspera();

                        System.out.println("No se ha encontrado la capital del país "+ pais +" esperando a la actualización de un escritor");
                    }

                } catch (IOException e) {
                    fichero.salirLector();
                    throw e;
                }

                fichero.salirLector();

                if (capital == null) {
                    semaforoEspera.acquire();
                }
            }

            System.out.println("La capital de " + pais + " es " + capital);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

}
