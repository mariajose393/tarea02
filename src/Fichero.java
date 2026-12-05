import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Semaphore;
import java.io.IOException;
import java.io.BufferedReader;
import java.io.FileReader;
import java.io.BufferedWriter;
import java.io.FileWriter;

public class Fichero {

    private Semaphore semaforoLectores = new Semaphore(1);  //Controlamos el acceso al contador de lectores y a la cola de espera
    private Semaphore maximoLectores = new Semaphore(4);  //Permite que haya un máximo de 4 lectores simultáneamente
    private int contadorLectores = 0;         //Contamos cuántos lectores están leyendo
    private Semaphore semaforoFichero = new Semaphore(1);   //Lectores y escritores no pueden acceder a la vez
    private String nombreFichero = "ficheroPaises.txt";

    private List<Semaphore> colaLectores = new ArrayList<>();

    public void entrarLector() throws InterruptedException{

        maximoLectores.acquire();

        try {
            semaforoLectores.acquire();
        } catch (InterruptedException e) {
            maximoLectores.release();
            throw e;
        }
        contadorLectores++;

        if (contadorLectores == 1) {
            try {
                semaforoFichero.acquire();
            } catch (InterruptedException e) {
                contadorLectores--;
                semaforoLectores.release();
                maximoLectores.release();
                throw e;
            }
        }

        semaforoLectores.release();
    }

    public void salirLector() throws InterruptedException{

        semaforoLectores.acquire();
        contadorLectores--;

        if (contadorLectores == 0){       //Hasta que no haya ningún lector leyendo no podrán entrar los escritores
            semaforoFichero.release();
        }
        semaforoLectores.release();
        maximoLectores.release();
    }

    public void entrarEscritor() throws InterruptedException{
        semaforoFichero.acquire();
    }

    public void salirEscritor(boolean ficheroModificado) throws InterruptedException {
        semaforoFichero.release();

        if (ficheroModificado){
            avisarLector();
        }
    }

    public Semaphore lectorEnEspera() throws InterruptedException{
        Semaphore semaforoEspera = new Semaphore(0);
        semaforoLectores.acquire();
        colaLectores.add(semaforoEspera);

        semaforoLectores.release();

        return semaforoEspera;
    }

    public void avisarLector() throws InterruptedException{
        semaforoLectores.acquire();

        for (int i=0; i < colaLectores.size(); i++){
            colaLectores.get(i).release();
        }

        colaLectores.clear();
        semaforoLectores.release();
    }

    public String buscarCapital(String pais) throws IOException {

        BufferedReader lector = new BufferedReader(new FileReader(nombreFichero));

        String linea;
        String capital = null;

        while ((linea = lector.readLine()) != null) {

            String[] datos = linea.split(":");

            if (datos[0].equalsIgnoreCase(pais)) {
                capital = datos[1];
                break;
            }
        }

        lector.close();

        return capital;
    }

    public void añadirPais(String pais,String capital) throws IOException{

        BufferedWriter escritor = new BufferedWriter(new FileWriter(nombreFichero,true));
        escritor.write(pais + ":"+capital);
        escritor.newLine();

        escritor.close();
    }
}
