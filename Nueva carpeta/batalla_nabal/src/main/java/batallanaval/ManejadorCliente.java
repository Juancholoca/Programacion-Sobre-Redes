package batallanaval;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

public class ManejadorCliente extends Thread {

    private Socket socket;

    private ObjectInputStream entrada;
    private ObjectOutputStream salida;

    private volatile Sala sala;

    private String nombre;

    private Servidor servidor;

    public ManejadorCliente(Socket socket, Servidor servidor) {

        this.socket = socket;
        this.servidor = servidor;
    }

    @Override
    public void run() {

        try {

            salida = new ObjectOutputStream(
                socket.getOutputStream()
            );

            salida.flush();

            entrada = new ObjectInputStream(
                socket.getInputStream()
            );

            Mensaje identificacion =
                (Mensaje) entrada.readObject();

            nombre = identificacion.getJugador();

            if (nombre == null || nombre.isBlank()) {
                nombre = "Jugador";
            }

            System.out.println(
                nombre + " se conectó."
            );

            servidor.registrarJugador(this);

            while (true) {

                Mensaje mensaje =
                    (Mensaje) entrada.readObject();

                if (sala != null) {

                    sala.procesarMensaje(this, mensaje);
                }

                if (mensaje.getTipo().equals("SALIR")) {
                    break;
                }
            }

        } catch (IOException | ClassNotFoundException e) {

            System.out.println(
                "Se perdió la conexión con " + nombre
            );

        } finally {

            if (sala != null) {
                sala.desconectar(this);
            }

            cerrarConexion();
        }
    }

    public void setSala(Sala sala) {
        this.sala = sala;
    }

    public synchronized void enviarMensaje(Mensaje mensaje) {

        try {

            if (salida != null) {

                salida.writeObject(mensaje);
                salida.flush();
                salida.reset();
            }

        } catch (IOException e) {

            System.out.println(
                "Error enviando mensaje a " + nombre
            );
        }
    }

    public String getNombre() {
        return nombre;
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

