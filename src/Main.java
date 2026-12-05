public class Main {

    public static void main(String[] args) {

        Fichero fichero = new Fichero();


        //Lanzamos 4 lectores
        Lectores lector1 = new Lectores(fichero, "Austria");
        Lectores lector2 = new Lectores(fichero, "Francia");
        Lectores lector3 = new Lectores(fichero, "Japon");
        Lectores lector4 = new Lectores(fichero, "China");  //País que no existe en el fichero

        //Lanzamos 3 escritores

        Escritores escritor1 = new Escritores(fichero, "China","Pekin");  // País del lector bloqueado
        Escritores escritor2 = new Escritores(fichero, "España", "Madrid"); //País que se va a añadir
        Escritores escritor3 = new Escritores(fichero, "Portugal", "Lisboa"); //País que ya estaba creado

        //Iniciamos los lectores y escritores
        lector1.start();
        lector2.start();
        lector3.start();
        lector4.start();

        try {
            Thread.sleep(1000);
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
        escritor1.start();
        escritor2.start();
        escritor3.start();
    }
}