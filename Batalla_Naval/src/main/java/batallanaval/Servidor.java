package batallanaval;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Servidor {

    private static final int PUERTO = 5000;

    private ManejadorCliente jugadorEsperando;

    public static void main(String[] args) {

        Servidor servidor = new Servidor();

        servidor.iniciar();
    }

    public void iniciar() {

        System.out.println("==============================");
        System.out.println(" SERVIDOR BATALLA NAVAL");
        System.out.println("==============================");

        try (ServerSocket servidor =
                new ServerSocket(PUERTO)) {

            System.out.println(
                "Servidor iniciado en puerto " + PUERTO
            );

            System.out.println(
                "Esperando jugadores..."
            );

            while (true) {

                Socket socket = servidor.accept();

                System.out.println(
                    "Nueva conexión: " +
                    socket.getInetAddress()
                );

                ManejadorCliente cliente =
                    new ManejadorCliente(socket, this);

                cliente.start();
            }

        } catch (IOException e) {

            System.out.println(
                "Error en el servidor: " + e.getMessage()
            );
        }
    }

    public synchronized void registrarJugador(
            ManejadorCliente cliente) {

        if (jugadorEsperando == null) {

            jugadorEsperando = cliente;

            System.out.println(
                "Esperando al segundo jugador..."
            );

        } else {

            Sala sala = new Sala(
                jugadorEsperando,
                cliente
            );

            System.out.println(
                "Dos jugadores encontrados. Creando sala..."
            );

            sala.iniciar();

            jugadorEsperando = null;

            System.out.println(
                "Sala creada correctamente."
            );
        }
    }
    public synchronized void quitarJugadorEsperando(
            ManejadorCliente cliente) {

        if (jugadorEsperando == cliente) {
            jugadorEsperando = null;
            System.out.println("Se quitó un jugador de la sala de espera.");
        }
    }

}

