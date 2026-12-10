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

    static int SEGUNDO = 1000;              // ms que dura "1 segundo" de la práctica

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

            try {
                m = r.nextBoolean() ? pizzas : bocadillos;
                quiero = (int) (Math.random() * 4) + 1;
                sleep(10 * SEGUNDO);
                System.out.println("CLIENTE " + id + ", quiere " + quiero + " " + m.producto);
                while (tengo < quiero) {
                    m.sem.acquire();
                    int necesito = quiero - tengo;
                    if (necesito > m.disponibles) {
                        tengo = tengo + m.disponibles;
                        System.out.println("CLIENTE " + id + ", cojo " + m.disponibles + " " + m.producto);
                        m.disponibles = 0;         
                    } else {
                        tengo = tengo + necesito;
                        m.disponibles = m.disponibles - necesito;
                        System.out.println("CLIENTE " + id + ", cojo " + necesito + " " + m.producto);
                    }
                    m.sem.release();
                    
                    if (tengo < quiero) {
                        System.out.println("CLIENTE " + id + ": me faltan " + (quiero - tengo) + ", espero 10 segundos");
                        sleep(10 * SEGUNDO);
                    }
                }

                semCaja.acquire();
                    if (m.producto.equals("pizza")) {
                        pizzasVendidas = pizzasVendidas + quiero;
                    } else {
                        bocadillosVendidos = bocadillosVendidos + quiero;
                    }
                    recaudado = recaudado + (quiero * m.precio);
                semCaja.release();
                System.out.println("CLIENTE " + id + ": ha pagado " + (quiero * m.precio) + " €");


            } catch (InterruptedException  e) {
                e.printStackTrace();
            }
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
        for (int i = 0; i < clientes.length; i++) {
            clientes[i].join();
        }

        abierto = false;

        pizzero.join();
        bocatero.join();

        System.out.println();
        System.out.println("===== EL RESTAURANTE HA CERRADO =====");
        System.out.println("Pizzas vendidas:     " + pizzasVendidas);
        System.out.println("Bocadillos vendidos: " + bocadillosVendidos);
        System.out.println("Dinero recaudado:    " + recaudado + " €");
    }
}
