package batallanaval;

import java.util.Scanner;

public class Partida {

    private Scanner entrada;

    private Tablero tableroJugador1;
    private Tablero tableroJugador2;

    private final String[] nombresBarcos = {
        "Portaaviones",
        "Acorazado",
        "Crucero",
        "Submarino",
        "Destructor"
    };

    private final int[] longitudesBarcos = {
        5, 4, 3, 3, 2
    };

    // Colores para la consola
    private static final String RESET = "\u001B[0m";
    private static final String VERDE = "\u001B[32m";
    private static final String ROJO = "\u001B[31m";
    private static final String AMARILLO = "\u001B[33m";
    private static final String CYAN = "\u001B[36m";
    private static final String AZUL = "\u001B[34m";

    public Partida() {

        entrada = new Scanner(System.in);

        tableroJugador1 = new Tablero();
        tableroJugador2 = new Tablero();

    }
    
    private void limpiarConsola() {

        System.out.print("\033[H\033[2J");

        System.out.flush();

    }


    // Iniciar el juego
    public void iniciar() {

        limpiarConsola();

        System.out.println("==================================");
        System.out.println(" BATALLA NAVAL");
        System.out.println("==================================");

        System.out.println("\nBienvenidos al juego.");

        prepararJugador(1, tableroJugador1);

        esperarCambioJugador(1, 2);

        prepararJugador(2, tableroJugador2);

        esperarCambioJugador(2, 1);

        jugar();

    }
    
    private void esperarCambioJugador(int jugadorActual, int siguienteJugador) {

        System.out.println("\n==================================");

        System.out.println(" CAMBIO DE JUGADOR");

        System.out.println("==================================");

        System.out.println(
            "Jugador " + jugadorActual + " terminó."
        );

        System.out.println(
            "Entregue el dispositivo al Jugador " + siguienteJugador
        );

        System.out.println("\nPresione ENTER para continuar...");

        entrada.nextLine();

        limpiarConsola();

    }


    // Colocacion de barcos
    private void prepararJugador(int numeroJugador, Tablero tablero) {

        System.out.println("\n==================================");
        System.out.println(" PREPARACION DEL JUGADOR " + numeroJugador);
        System.out.println("==================================");

        System.out.println("Coloca tus cinco barcos.");

        for (int i = 0; i < nombresBarcos.length; i++) {

            boolean colocado = false;

            while (!colocado) {

                System.out.println("\nBarco: " + nombresBarcos[i]);
                System.out.println("Longitud: " + longitudesBarcos[i]);

                int fila = leerCoordenada("Ingrese fila (1-10): ");
                int columna = leerCoordenada("Ingrese columna (1-10): ");

                System.out.println("Orientacion:");
                System.out.println("H - Horizontal");
                System.out.println("V - Vertical");

                String orientacion = leerOrientacion();

                boolean horizontal = orientacion.equals("H");

                colocado = tablero.colocarBarco(
                    nombresBarcos[i],
                    fila,
                    columna,
                    longitudesBarcos[i],
                    horizontal
                );

                if (colocado) {

                    System.out.println(
                        VERDE + "Barco colocado correctamente."
                        + RESET
                    );

                    tablero.mostrarTablero(false);

                } else {

                    System.out.println(
                        ROJO + "No se puede colocar el barco."
                        + RESET
                    );

                    System.out.println(
                        "Revisa los limites y las posiciones ocupadas."
                    );

                }

            }

        }

        System.out.println(
            VERDE + "\nTodos tus barcos fueron colocados."
            + RESET
        );

        tablero.mostrarBarcos();

        System.out.println(
            "\nJugador " + numeroJugador + " listo."
        );

    }

    // Leer coordenadas
    private int leerCoordenada(String mensaje) {

        while (true) {

            System.out.print(mensaje);

            try {

                int numero = Integer.parseInt(entrada.nextLine());

                if (numero >= 1 && numero <= 10) {

                    return numero - 1;

                }

                System.out.println(
                    ROJO + "Ingrese un numero entre 1 y 10."
                    + RESET
                );

            } catch (NumberFormatException e) {

                System.out.println(
                    ROJO + "Debe ingresar un numero valido."
                    + RESET
                );

            }

        }

    }

    // Leer orientacion
    private String leerOrientacion() {

        while (true) {

            System.out.print("Seleccione H o V: ");

            String orientacion = entrada.nextLine()
                .trim()
                .toUpperCase();

            if (orientacion.equals("H")
                    || orientacion.equals("V")) {

                return orientacion;

            }

            System.out.println(
                ROJO + "Orientacion incorrecta."
                + RESET
            );

        }

    }

    // Desarrollo de la partida
    private void jugar() {

        int turno = 1;

        boolean partidaTerminada = false;

        while (!partidaTerminada) {

            Tablero propio;
            Tablero enemigo;

            if (turno == 1) {

                propio = tableroJugador1;
                enemigo = tableroJugador2;

            } else {

                propio = tableroJugador2;
                enemigo = tableroJugador1;

            }

            System.out.println("\n==================================");
            System.out.println(" TURNO DEL JUGADOR " + turno);
            System.out.println("==================================");

            System.out.println(
                CYAN + "\nTU TABLERO" + RESET
            );

            propio.mostrarTablero(false);

            System.out.println(
                AMARILLO + "\nTABLERO ENEMIGO" + RESET
            );

            enemigo.mostrarTablero(true);

            System.out.println("\nIngrese las coordenadas del disparo.");

            int fila = leerCoordenada("Fila (1-10): ");
            int columna = leerCoordenada("Columna (1-10): ");

            String resultado = enemigo.disparar(fila, columna);

            // Comprobar si se repitio un disparo
            if (resultado.equals("Ya disparaste en esta posicion.")) {

                System.out.println(
                    ROJO + resultado + RESET
                );

                System.out.println("Intenta nuevamente.");

                continue;

            }

            // Mostrar resultado
            if (resultado.startsWith("¡HUNDIDO!")) {

                System.out.println(
                    VERDE + resultado + RESET
                );

            } else if (resultado.equals("¡IMPACTO!")) {

                System.out.println(
                    AMARILLO + resultado + RESET
                );

            } else {

                System.out.println(
                    AZUL + resultado + RESET
                );

            }

            // Comprobar ganador
            if (enemigo.todosLosBarcosCaidos()) {

                System.out.println("\n==================================");
                System.out.println(
                    VERDE + " ¡JUGADOR " + turno
                    + " ES EL GANADOR!" + RESET
                );
                System.out.println("==================================");

                partidaTerminada = true;

            } else {

            	// Cambiar turno
            	int jugadorAnterior = turno;

            	if (turno == 1) {
            	    turno = 2;
            	} else {
            	    turno = 1;
            	}

            	esperarCambioJugador(jugadorAnterior, turno);

            }

        }

        System.out.println("\nFIN DE LA PARTIDA.");

        System.out.println("\nEstado final del Jugador 1:");
        tableroJugador1.mostrarBarcos();

        System.out.println("\nEstado final del Jugador 2:");
        tableroJugador2.mostrarBarcos();

    }

}