import java.io.IOException;

public class Escritores extends Thread{

    private Fichero fichero;
    private String pais;
    private String capital;

    public Escritores(Fichero fichero, String pais, String capital) {
        this.fichero = fichero;
        this.pais = pais;
        this.capital = capital;
    }

    @Override
    public void run() {
        boolean ficheroModificado = false;

        try {
            fichero.entrarEscritor();

            try {
                String capitalExistente = fichero.buscarCapital(pais);

                if (capitalExistente == null) {
                    fichero.añadirPais(pais, capital);
                    ficheroModificado = true;

                    System.out.println("Se ha añadido la capital " + capital
                            + " del país " + pais
                            + " correctamente a la Base de Datos");
                } else {
                    System.out.println("No se ha añadido la capital " + capital
                            + " porque el país " + pais
                            + " ya existe en el fichero");
                }

            } catch (IOException e) {
                fichero.salirEscritor(false);
                throw e;
            }

            fichero.salirEscritor(ficheroModificado);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
}