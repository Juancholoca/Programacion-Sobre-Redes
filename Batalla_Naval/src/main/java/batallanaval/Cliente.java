package batallanaval;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.ArrayList;

public class Cliente {

    private static final int PUERTO = 5000;

    private static final String RESET = "\u001B[0m";
    private static final String AZUL = "\u001B[34m";
    private static final String VERDE = "\u001B[32m";
    private static final String ROJO = "\u001B[31m";
    private static final String AMARILLO = "\u001B[33m";

    private static final String[] BARCOS = {
        "Portaaviones", "Acorazado", "Crucero", "Submarino", "Destructor"
    };

    private static final int[] LONGITUDES = {5, 4, 3, 3, 2};

    private final BufferedReader teclado;
    private Socket socket;
    private ObjectOutputStream salida;
    private ObjectInputStream entrada;
    private ArrayList<ArrayList<String>> tableroPropio;
    private ArrayList<ArrayList<String>> tableroEnemigo;

    public Cliente() {
        teclado = new BufferedReader(new InputStreamReader(System.in));
        inicializarTableros();
    }

    public static void main(String[] args) {
        new Cliente().iniciar();
    }

    public void iniciar() {
        System.out.println("==============================");
        System.out.println("       BATALLA NAVAL");
        System.out.println("==============================");

        try {
            System.out.print("Ingrese IP del servidor: ");
            String ip = teclado.readLine().trim();
            System.out.print("Ingrese su nombre: ");
            String nombre = teclado.readLine().trim();

            if (ip.isEmpty() || nombre.isEmpty()) {
                System.out.println(ROJO + "La IP y el nombre son obligatorios." + RESET);
                return;
            }

            socket = new Socket(ip, PUERTO);
            salida = new ObjectOutputStream(socket.getOutputStream());
            salida.flush();
            entrada = new ObjectInputStream(socket.getInputStream());

            enviar(new Mensaje("IDENTIFICACION", "Conexión inicial", nombre, 0, 0));
            Mensaje inicio = recibir();
            System.out.println("\n" + VERDE + inicio.getContenido() + RESET);

            prepararBarcos();
            enviar(new Mensaje("LISTO", "Jugador preparado"));

            // Desde acá pueden llegar ESPERA, RESULTADO_RIVAL o TURNO.
            // El segundo jugador recibe información antes de recibir su primer turno.
            jugar();

        } catch (IOException e) {
            System.out.println(ROJO + "Error de conexión o entrada: " + e.getMessage() + RESET);
        } catch (ClassNotFoundException e) {
            System.out.println(ROJO + "No se pudo interpretar un mensaje del servidor: " + e.getMessage() + RESET);
        } finally {
            cerrarConexion();
        }
    }

    private void prepararBarcos() throws IOException, ClassNotFoundException {
        System.out.println("\n================================");
        System.out.println("          COLOCAR BARCOS");
        System.out.println("================================");

        for (int i = 0; i < BARCOS.length; i++) {
            boolean colocado = false;
            while (!colocado) {
                System.out.println("\nBarco: " + BARCOS[i] + " | Longitud: " + LONGITUDES[i]);
                int fila = leerNumero("Fila (1-10): ", 1, 10) - 1;
                int columna = leerNumero("Columna (1-10): ", 1, 10) - 1;
                String orientacion = leerOrientacion();
                boolean horizontal = orientacion.equals("H");

                enviar(new Mensaje("COLOCAR", BARCOS[i], null, fila, columna,
                        LONGITUDES[i], horizontal));

                Mensaje respuesta = recibir();
                if (respuesta.getTipo().equals("COLOCACION_OK")) {
                    System.out.println(VERDE + respuesta.getContenido() + RESET);
                    colocarEnVista(fila, columna, LONGITUDES[i], horizontal);
                    mostrarTableroPropio();
                    colocado = true;
                } else {
                    System.out.println(ROJO + respuesta.getContenido() + RESET);
                }
            }
        }
        System.out.println(VERDE + "\nTodos tus barcos fueron colocados." + RESET);
    }

    private void jugar() throws IOException, ClassNotFoundException {
        boolean miTurno = false;

        while (true) {
            if (miTurno) {
                System.out.println("\n" + VERDE + "========== TU TURNO ==========" + RESET);
                mostrarTableros();
                int fila = leerNumero("Fila del disparo (1-10): ", 1, 10) - 1;
                int columna = leerNumero("Columna del disparo (1-10): ", 1, 10) - 1;
                enviar(new Mensaje("DISPARAR", "Disparo", null, fila, columna));
                miTurno = false;
            }

            Mensaje mensaje = recibir();
            String tipo = mensaje.getTipo();

            if (tipo.equals("TURNO")) {
                System.out.println(VERDE + "\n" + mensaje.getContenido() + RESET);
                miTurno = true;
            } else if (tipo.equals("RESULTADO")) {
                System.out.println(AMARILLO + "\nResultado: " + mensaje.getContenido() + RESET);
                actualizarTableroEnemigo(mensaje.getContenido(), mensaje.getFila(), mensaje.getColumna());
                mostrarTableroEnemigo();
            } else if (tipo.equals("RESULTADO_RIVAL")) {
                System.out.println(ROJO + "\n" + mensaje.getContenido() + RESET);
                actualizarTableroPropio(mensaje.getContenido(), mensaje.getFila(), mensaje.getColumna());
                mostrarTableroPropio();
            } else if (tipo.equals("ESPERA")) {
                System.out.println(AMARILLO + "\n" + mensaje.getContenido() + RESET);
            } else if (tipo.equals("ERROR")) {
                System.out.println(ROJO + "\n" + mensaje.getContenido() + RESET);
                // Ante un disparo inválido se conserva el turno y se vuelve a pedir coordenadas.
                if (!mensaje.getContenido().equals("No es tu turno.")) {
                    miTurno = true;
                }
            } else if (tipo.equals("FIN")) {
                System.out.println(VERDE + "\n================================\n" +
                        mensaje.getContenido() + "\n================================" + RESET);
                break;
            } else {
                System.out.println(AMARILLO + "Mensaje recibido: " + mensaje.getContenido() + RESET);
            }
        }
    }

    private int leerNumero(String mensaje, int minimo, int maximo) throws IOException {
        while (true) {
            System.out.print(mensaje);
            String texto = teclado.readLine();
            try {
                int numero = Integer.parseInt(texto.trim());
                if (numero >= minimo && numero <= maximo) {
                    return numero;
                }
            } catch (NumberFormatException e) {
                // Se vuelve a solicitar el dato.
            }
            System.out.println(ROJO + "Ingrese un número entre " + minimo + " y " + maximo + "." + RESET);
        }
    }

    private String leerOrientacion() throws IOException {
        while (true) {
            System.out.print("Orientación (H horizontal / V vertical): ");
            String orientacion = teclado.readLine().trim().toUpperCase();
            if (orientacion.equals("H") || orientacion.equals("V")) {
                return orientacion;
            }
            System.out.println(ROJO + "Orientación incorrecta. Use H o V." + RESET);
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

    private void colocarEnVista(int fila, int columna, int longitud, boolean horizontal) {
        for (int i = 0; i < longitud; i++) {
            int f = horizontal ? fila : fila + i;
            int c = horizontal ? columna + i : columna;
            tableroPropio.get(f).set(c, "B");
        }
    }

    private void actualizarTableroPropio(String resultado, int fila, int columna) {
        if (!coordenadaValida(fila, columna)) return;
        String texto = resultado.toLowerCase();
        tableroPropio.get(fila).set(columna,
                texto.contains("impacto") || texto.contains("hundido") ? "X" : "O");
    }

    private void actualizarTableroEnemigo(String resultado, int fila, int columna) {
        if (!coordenadaValida(fila, columna)) return;
        String texto = resultado.toLowerCase();
        tableroEnemigo.get(fila).set(columna,
                texto.contains("impacto") || texto.contains("hundido") ? "X" : "O");
    }

    private boolean coordenadaValida(int fila, int columna) {
        return fila >= 0 && fila < 10 && columna >= 0 && columna < 10;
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

    private void mostrarGrilla(ArrayList<ArrayList<String>> tablero) {
        System.out.print("   ");
        for (int i = 1; i <= 10; i++) System.out.printf("%2d ", i);
        System.out.println();
        for (int i = 0; i < 10; i++) {
            System.out.printf("%2d ", i + 1);
            for (int j = 0; j < 10; j++) {
                String simbolo = tablero.get(i).get(j);
                if (simbolo.equals("B")) System.out.print(AZUL + " B " + RESET);
                else if (simbolo.equals("X")) System.out.print(ROJO + " X " + RESET);
                else if (simbolo.equals("O")) System.out.print(AMARILLO + " O " + RESET);
                else System.out.print(" ~ ");
            }
            System.out.println();
        }
    }

    private void enviar(Mensaje mensaje) throws IOException {
        salida.writeObject(mensaje);
        salida.flush();
        salida.reset();
    }

    private Mensaje recibir() throws IOException, ClassNotFoundException {
        return (Mensaje) entrada.readObject();
    }

    private void cerrarConexion() {
        try {
            if (socket != null && !socket.isClosed()) socket.close();
        } catch (IOException e) {
            System.out.println("Error cerrando conexión: " + e.getMessage());
        }
    }
}
