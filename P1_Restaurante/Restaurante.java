// PRÁCTICA 1 · Restaurante de comida rápida (SEMÁFOROS)
//
// Un pizzero y un bocatero cocinan sin parar y dejan lo que hacen en su
// mostrador. Los clientes eligen, cogen del mostrador, pagan y se van.
// Cuando se han ido todos los clientes, el restaurante cierra y saca el resumen.
//
// 1) Rellena los huecos marcados con COMPLETAR, en orden (del 1 al 10).
// 2) Mientras programas, pon SEGUNDO = 50 (va 20 veces más rápido).
//    Para entregar, déjalo en 1000.
// 3) Pruébalo VARIAS veces y con distinto número de clientes (0, 1, 3, 10...):
//    - tiene que terminar siempre (no quedarse colgado)
//    - recaudado tiene que ser pizzas * 12 + bocadillos * 6
// 4) Copia en el README.md una ejecución con 3 clientes.
//
// Para ejecutarlo:  java Restaurante.java

import java.util.Random;
import java.util.Scanner;
import java.util.concurrent.Semaphore;

public class Restaurante {

    static int SEGUNDO = 50;              // ms que dura "1 segundo" de la práctica

    static Mostrador pizzas;                // los dos mostradores (se crean en el main)
    static Mostrador bocadillos;

    static int pizzasVendidas = 0;          // compartido: lo ESCRIBEN los clientes al pagar
    static int bocadillosVendidos = 0;      //   -> sección crítica
    static int recaudado = 0;               //
    static Semaphore semCaja;               // protege las tres variables de arriba

    static boolean abierto = true;          // el main lo pone a false al cerrar

    // Un mostrador: el cocinero deja productos y los clientes los cogen.
    // Solo puede estar UNA persona a la vez (un cliente cogiendo o el
    // cocinero dejando) -> "disponibles" se toca siempre con su "sem".
    static class Mostrador {
        String producto;                    // "pizza" o "bocadillo"
        int precio;                         // € por unidad
        int disponibles = 0;                // compartido -> sección crítica
        Semaphore sem;

        Mostrador(String p, int pr, Semaphore s) {
            producto = p;
            precio = pr;
            sem = s;
        }
    }

    static class Pizzero extends Thread {

        // Dice qué va a hacer y después duerme "segundos".
        void paso(String queHace, int segundos) throws InterruptedException {
            System.out.println("Pizzero: " + queHace +  " durante " + segundos);
            sleep(segundos * SEGUNDO);
        }

        @Override
        public void run() {

            while (abierto) {
                try {
                    paso("estirar masa", 2);
                    paso("poner ingredientes", 1);
                    paso("cocinar la pizza", 5);
                    pizzas.sem.acquire();
                    pizzas.disponibles++;
                    int pizzasEnMostrador = pizzas.disponibles;
                    pizzas.sem.release();
                    System.out.println("PIZZERO: dejo una pizza en el mostrador, ahora hay " + pizzasEnMostrador);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            System.out.println("PIZZERO: el restaurante ha cerrado, me voy a casa");
        }
    }

    static class Bocatero extends Thread {

        void paso(String queHace, int segundos) throws InterruptedException {
            System.out.println("Bocatero: " + queHace +  " durante " + segundos);
            sleep(segundos * SEGUNDO);
        }

        @Override
        public void run() {
            while (abierto) {
                try {
                    paso("cortar el pan", 1);
                    paso("poner mayonesa en el pan", 1);
                    paso("poner resto de ingredientes", 2);
                    paso("envolver el bocadillo", 3);
                    bocadillos.sem.acquire();
                    bocadillos.disponibles++;
                    int bocadillosEnMostrador = bocadillos.disponibles;
                    bocadillos.sem.release();
                    System.out.println("BOCATERO: dejo un bocata en el mostrador, ahora hay " + bocadillosEnMostrador);
                } catch (InterruptedException e) {
                    e.printStackTrace();
                }
            }

            System.out.println("BOCATERO: el restaurante ha cerrado, me voy a casa");
        }
    }

    static class Cliente extends Thread {
        int id;

        Cliente(int n) {
            id = n;
        }

        @Override
        public void run() {
            Random r = new Random();
            Mostrador m;            // pizzas o bocadillos
            int quiero;             // de 1 a 4
            int tengo = 0;          // los que lleva cogidos

            System.out.println("CLIENTE " + id + ": entro y miro la carta...");

            // Todo lo de aquí abajo va dentro de un try/catch (sleep y acquire).

            // COMPLETAR 7: elige al azar el mostrador (r.nextBoolean()) y la
            //   cantidad de 1 a 4 (r.nextInt(4) da de 0 a 3). Tarda 10 segundos
            //   en decidirse. Después escribe qué quiere.
            m = pizzas;             // <- borra estas dos líneas
            quiero = 1;             //    al hacer el COMPLETAR 7


            // COMPLETAR 8: mientras tengo < quiero:
            //   - acquire del semáforo del mostrador
            //   - coge los que le faltan, o los que haya si no hay bastantes,
            //     y réstalos de m.disponibles
            //   - release
            //   - súmalos a "tengo" y escribe cuántos ha cogido
            //   - si aún le faltan: se aparta del mostrador y espera 10 segundos
            //     (¿antes o después del release? -> pregunta 5 de la guía)


            // COMPLETAR 9: paga. Dentro de semCaja: suma "quiero" a pizzasVendidas
            //   o a bocadillosVendidos (pista: m == pizzas) y quiero * m.precio
            //   a recaudado. Fuera ya del semáforo, escribe cuánto ha pagado y se despide.

        }
    }

    public static void main(String[] args) throws InterruptedException {
        Scanner sc = new Scanner(System.in);
        System.out.print("¿Cuántos clientes entran hoy? ");
        int numClientes = sc.nextInt();

        semCaja = new Semaphore(1);
        Semaphore semMostradorPizzas = new Semaphore(1);
        Semaphore semMostradorBocatas = new Semaphore(1); 

        pizzas = new Mostrador ("pizza", 12, semMostradorPizzas);
        bocadillos = new Mostrador ("bocadillo", 6, semMostradorBocatas);
        

        Pizzero pizzero = new Pizzero();
        pizzero.start();

        Bocatero bocatero = new Bocatero();
        bocatero.start();

        Cliente[] clientes = new Cliente[numClientes];
        for (int i = 0; i < clientes.length; i++) {
            Cliente cliente = new Cliente(i + 1);
            clientes[i] = cliente;
            cliente.start();
        }


        // COMPLETAR 10: espera a que terminen TODOS los clientes (join), cierra
        //   el restaurante (abierto = false) y espera a los dos cocineros (join)


        System.out.println();
        System.out.println("===== EL RESTAURANTE HA CERRADO =====");
        System.out.println("Pizzas vendidas:     " + pizzasVendidas);
        System.out.println("Bocadillos vendidos: " + bocadillosVendidos);
        System.out.println("Dinero recaudado:    " + recaudado + " €");
    }
}
