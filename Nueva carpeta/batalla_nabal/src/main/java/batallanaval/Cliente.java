package batallanaval;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;
import java.util.Scanner;

public class Cliente {

    private static final int PUERTO = 5000;

    private static final String RESET = "\u001B[0m";
    private static final String AZUL = "\u001B[34m";
    private static final String VERDE = "\u001B[32m";
    private static final String ROJO = "\u001B[31m";
    private static final String AMARILLO = "\u001B[33m";

    private static final String[] BARCOS = {
        "Portaaviones",
        "Acorazado",
        "Crucero",
        "Submarino",
        "Destructor"
    };

    private static final int[] LONGITUDES = {
        5, 4, 3, 3, 2
    };

    private Socket socket;

    private ObjectOutputStream salida;
    private ObjectInputStream entrada;

    private Scanner teclado;

    private ArrayList<ArrayList<String>> tableroPropio;
    private ArrayList<ArrayList<String>> tableroEnemigo;

    public Cliente() {

        teclado = new Scanner(System.in);

        inicializarTableros();
    }

    public static void main(String[] args) {

        Cliente cliente = new Cliente();

        cliente.iniciar();
    }

    public void iniciar() {

        System.out.println("==============================");
        System.out.println(" BATALLA NAVAL");
        System.out.println("==============================");

        System.out.print("Ingrese IP del servidor: ");
        String ip = teclado.nextLine();

        System.out.print("Ingrese su nombre: ");
        String nombre = teclado.nextLine();

        try {

            socket = new Socket(ip, PUERTO);

            salida = new ObjectOutputStream(
                socket.getOutputStream()
            );

            salida.flush();

            entrada = new ObjectInputStream(
                socket.getInputStream()
            );

            enviar(new Mensaje(
                "IDENTIFICACION",
                "Conexión inicial",
                nombre,
                0,
                0
            ));

            Mensaje inicio = recibir();

            System.out.println(
                "\n" + VERDE + inicio.getContenido() + RESET
            );

            prepararBarcos();

            enviar(new Mensaje("LISTO", "Jugador preparado"));

            Mensaje respuesta = recibir();

            while (respuesta.getTipo().equals("ESPERA")) {

                System.out.println(
                    AMARILLO + respuesta.getContenido() + RESET
                );

                respuesta = recibir();
            }

            if (respuesta.getTipo().equals("TURNO")) {

                System.out.println(
                    VERDE + respuesta.getContenido() + RESET
                );

                jugar(respuesta);
            }

        } catch (IOException | ClassNotFoundException e) {

            System.out.println(
                ROJO + "Error de conexión: " +
                e.getMessage() + RESET
            );

        } finally {

            cerrarConexion();
        }
    }

    private void prepararBarcos()
            throws IOException, ClassNotFoundException {

        System.out.println("\n================================");
        System.out.println(" COLOCAR TUS BARCOS");
        System.out.println("================================");

        for (int i = 0; i < BARCOS.length; i++) {

            boolean colocado = false;

            while (!colocado) {

                System.out.println(
                    "\nBarco: " + BARCOS[i] +
                    " | Longitud: " + LONGITUDES[i]
                );

                System.out.print("Fila (1-10): ");
                int fila = teclado.nextInt();

                System.out.print("Columna (1-10): ");
                int columna = teclado.nextInt();

                System.out.print(
                    "Orientación (H horizontal / V vertical): "
                );

                String orientacion = teclado.next();

                fila--;
                columna--;

                boolean horizontal =
                    orientacion.equalsIgnoreCase("H");

                if (!horizontal &&
                    !orientacion.equalsIgnoreCase("V")) {

                    System.out.println(
                        ROJO + "Orientación incorrecta." + RESET
                    );

                    continue;
                }

                if (fila < 0 || fila >= 10 ||
                    columna < 0 || columna >= 10) {

                    System.out.println(
                        ROJO + "Coordenadas incorrectas." + RESET
                    );

                    continue;
                }

                Mensaje mensaje = new Mensaje(
                    "COLOCAR",
                    BARCOS[i],
                    null,
                    fila,
                    columna,
                    LONGITUDES[i],
                    horizontal
                );

                enviar(mensaje);

                Mensaje respuesta = recibir();

                if (respuesta.getTipo().equals("COLOCACION_OK")) {

                    System.out.println(
                        VERDE + respuesta.getContenido() + RESET
                    );

                    colocarEnVista(
                        fila,
                        columna,
                        LONGITUDES[i],
                        horizontal
                    );

                    mostrarTableroPropio();

                    colocado = true;

                } else {

                    System.out.println(
                        ROJO + respuesta.getContenido() + RESET
                    );
                }
            }
        }

        System.out.println(
            VERDE + "\nTodos tus barcos fueron colocados." + RESET
        );
    }
    private void actualizarTableroPropio(
            String resultado, int fila, int columna) {

        if (fila < 0 || fila >= 10 ||
            columna < 0 || columna >= 10) {
            return;
        }

        String texto = resultado.toLowerCase();

        if (texto.contains("impacto") ||
            texto.contains("hundido")) {

            tableroPropio.get(fila).set(columna, "X");

        } else {

            tableroPropio.get(fila).set(columna, "O");
        }
    }


    private void jugar(Mensaje primerMensaje)
            throws IOException, ClassNotFoundException {

        Mensaje mensaje = primerMensaje;

        while (true) {

            if (mensaje.getTipo().equals("TURNO")) {

                System.out.println(
                    "\n" + VERDE +
                    "========== TU TURNO ==========" +
                    RESET
                );

                System.out.println(mensaje.getContenido());

                mostrarTableros();

                System.out.print("Fila del disparo (1-10): ");
                int fila = teclado.nextInt();

                System.out.print("Columna del disparo (1-10): ");
                int columna = teclado.nextInt();

                if (fila < 1 || fila > 10 ||
                    columna < 1 || columna > 10) {

                    System.out.println(
                        ROJO + "Coordenadas incorrectas." + RESET
                    );

                    continue;
                }

                enviar(new Mensaje(
                    "DISPARAR",
                    "Disparo",
                    null,
                    fila - 1,
                    columna - 1
                ));

            } else if (mensaje.getTipo().equals("RESULTADO")) {

                System.out.println(
                    AMARILLO + "\nResultado: " +
                    mensaje.getContenido() + RESET
                );

                actualizarTableroEnemigo(
                    mensaje.getContenido(),
                    mensaje.getFila(),
                    mensaje.getColumna()
                );

                mostrarTableroEnemigo();

            } else if (mensaje.getTipo().equals("RESULTADO_RIVAL")) {

                System.out.println(
                    ROJO + "\n" + mensaje.getContenido() + RESET
                );

                String resultado = mensaje.getContenido();

                actualizarTableroPropio(
                    resultado,
                    mensaje.getFila(),
                    mensaje.getColumna()
                );

                mostrarTableroPropio();

            } else if (mensaje.getTipo().equals("ESPERA")) {

                System.out.println(
                    AMARILLO + "\n" +
                    mensaje.getContenido() + RESET
                );

            } else if (mensaje.getTipo().equals("ERROR")) {

                System.out.println(
                    ROJO + "\n" +
                    mensaje.getContenido() + RESET
                );

                // Si el error corresponde a un disparo,
                // el jugador conserva su turno.
                if (mensaje.getContenido().equals("No es tu turno.")) {
                    // El servidor enviará el turno cuando corresponda.
                }

            } else if (mensaje.getTipo().equals("FIN")) {

                System.out.println(
                    VERDE + "\n================================" +
                    "\n" + mensaje.getContenido() +
                    "\n================================" + RESET
                );

                break;
            }

            mensaje = recibir();
        }
    }

    private void inicializarTableros() {

        tableroPropio = new ArrayList<>();
        tableroEnemigo = new ArrayList<>();

        for (int i = 0; i < 10; i++) {

            ArrayList<String> filaPropia = new ArrayList<>();
            ArrayList<String> filaEnemiga = new ArrayList<>();

            for (int j = 0; j < 10; j++) {

                filaPropia.add("~");
                filaEnemiga.add("~");
            }

            tableroPropio.add(filaPropia);
            tableroEnemigo.add(filaEnemiga);
        }
    }

    private void colocarEnVista(
            int fila, int columna,
            int longitud, boolean horizontal) {

        for (int i = 0; i < longitud; i++) {

            int f = horizontal ? fila : fila + i;
            int c = horizontal ? columna + i : columna;

            tableroPropio.get(f).set(c, "B");
        }
    }

    private void mostrarTableroPropio() {

        System.out.println("\n--- TU TABLERO ---");

        mostrarGrilla(tableroPropio);
    }

    private void mostrarTableroEnemigo() {

        System.out.println("\n--- TABLERO ENEMIGO ---");

        mostrarGrilla(tableroEnemigo);
    }

    private void mostrarTableros() {

        mostrarTableroPropio();
        mostrarTableroEnemigo();
    }

    private void mostrarGrilla(
            ArrayList<ArrayList<String>> tablero) {

        System.out.print(" ");

        for (int i = 1; i <= 10; i++) {
            System.out.printf("%2d ", i);
        }

        System.out.println();

        for (int i = 0; i < 10; i++) {

            System.out.printf("%2d ", i + 1);

            for (int j = 0; j < 10; j++) {

                String simbolo = tablero.get(i).get(j);

                if (simbolo.equals("B")) {
                    System.out.print(AZUL + " B " + RESET);

                } else if (simbolo.equals("X")) {
                    System.out.print(ROJO + " X " + RESET);

                } else if (simbolo.equals("O")) {
                    System.out.print(AMARILLO + " O " + RESET);

                } else {
                    System.out.print(" ~ ");
                }
            }

            System.out.println();
        }
    }

    private void actualizarTableroEnemigo(
            String resultado, int fila, int columna) {

        if (fila < 0 || fila >= 10 ||
            columna < 0 || columna >= 10) {
            return;
        }

        String texto = resultado.toLowerCase();

        if (texto.contains("impacto") ||
            texto.contains("hundido")) {

            tableroEnemigo.get(fila).set(columna, "X");

        } else {

            tableroEnemigo.get(fila).set(columna, "O");
        }
    }

    private void enviar(Mensaje mensaje) throws IOException {

        salida.writeObject(mensaje);
        salida.flush();
        salida.reset();
    }

    private Mensaje recibir()
            throws IOException, ClassNotFoundException {

        return (Mensaje) entrada.readObject();
    }

    private void cerrarConexion() {

        try {

            if (entrada != null) {
                entrada.close();
            }

            if (salida != null) {
                salida.close();
            }

            if (socket != null && !socket.isClosed()) {
                socket.close();
            }

        } catch (IOException e) {

            System.out.println(
                "Error cerrando conexión."
            );
        }
    }
}

