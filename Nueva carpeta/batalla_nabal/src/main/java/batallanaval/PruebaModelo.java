package batallanaval;

public class PruebaModelo {

    public static void main(String[] args) {

        // Crear tablero
        Tablero tablero = new Tablero();

        System.out.println("================================");
        System.out.println(" BATALLA NAVAL");
        System.out.println("================================");

        // Colocar barcos
        System.out.println("\n--- COLOCACION DE BARCOS ---");

        System.out.println("Portaaviones: "
                + tablero.colocarBarco(
                        "Portaaviones", 0, 0, 5, true));

        System.out.println("Acorazado: "
                + tablero.colocarBarco(
                        "Acorazado", 2, 0, 4, true));

        System.out.println("Crucero: "
                + tablero.colocarBarco(
                        "Crucero", 4, 0, 3, true));

        System.out.println("Submarino: "
                + tablero.colocarBarco(
                        "Submarino", 6, 0, 3, true));

        System.out.println("Destructor: "
                + tablero.colocarBarco(
                        "Destructor", 8, 0, 2, true));

        // Comprobar superposicion
        System.out.println("\n--- PRUEBA DE SUPERPOSICION ---");

        System.out.println("Resultado: "
                + tablero.colocarBarco(
                        "Otro barco", 0, 0, 3, true));

        // Mostrar tablero
        System.out.println("\n--- TABLERO PROPIO ---");

        tablero.mostrarTablero(false);

        System.out.println("--- TABLERO ENEMIGO ---");

        tablero.mostrarTablero(true);

        // Disparar al portaaviones
        System.out.println("--- DISPAROS ---");

        for (int col = 0; col < 5; col++) {

            System.out.println(
                    "Disparo (0," + col + "): "
                    + tablero.disparar(0, col)
            );

        }

        // Repetir disparo
        System.out.println("\n--- DISPARO REPETIDO ---");

        System.out.println(tablero.disparar(0, 0));

        // Mostrar tablero actualizado
        System.out.println("\n--- TABLERO ACTUALIZADO ---");

        tablero.mostrarTablero(false);

        // Mostrar estado de los barcos
        tablero.mostrarBarcos();

        // Comprobar victoria
        System.out.println("\n--- COMPROBACION FINAL ---");

        System.out.println(
                "Todos los barcos hundidos: "
                + tablero.todosLosBarcosCaidos()
        );

    }

}

