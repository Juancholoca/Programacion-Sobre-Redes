package batallanaval;

import batallanaval.Tablero;

public class Sala {

    private ManejadorCliente jugador1;
    private ManejadorCliente jugador2;

    private Tablero tablero1;
    private Tablero tablero2;

    private int barcosJugador1 = 0;
    private int barcosJugador2 = 0;

    private boolean listoJugador1 = false;
    private boolean listoJugador2 = false;

    private int turno = 1;

    private boolean finalizada = false;

    private final String[] nombres = {
        "Portaaviones",
        "Acorazado",
        "Crucero",
        "Submarino",
        "Destructor"
    };

    private final int[] longitudes = {
        5, 4, 3, 3, 2
    };

    public Sala(ManejadorCliente jugador1,
                ManejadorCliente jugador2) {

        this.jugador1 = jugador1;
        this.jugador2 = jugador2;

        tablero1 = new Tablero();
        tablero2 = new Tablero();
    }

    public void iniciar() {

        jugador1.setSala(this);
        jugador2.setSala(this);

        jugador1.enviarMensaje(
            new Mensaje("INICIO",
                "Partida encontrada. Sos el Jugador 1.")
        );

        jugador2.enviarMensaje(
            new Mensaje("INICIO",
                "Partida encontrada. Sos el Jugador 2.")
        );

        System.out.println(
            "Sala iniciada: " +
            jugador1.getNombre() + " vs " +
            jugador2.getNombre()
        );
    }

    public synchronized void procesarMensaje(
            ManejadorCliente emisor, Mensaje mensaje) {

        if (finalizada) {
            return;
        }

        if (mensaje.getTipo().equals("COLOCAR")) {

            colocarBarco(emisor, mensaje);

        } else if (mensaje.getTipo().equals("LISTO")) {

            jugadorListo(emisor);

        } else if (mensaje.getTipo().equals("DISPARAR")) {

            realizarDisparo(emisor, mensaje);

        } else if (mensaje.getTipo().equals("SALIR")) {

            desconectar(emisor);
        }
    }

    private void colocarBarco(
            ManejadorCliente jugador, Mensaje mensaje) {

        boolean esJugador1 = jugador == jugador1;

        int cantidad = esJugador1
            ? barcosJugador1 : barcosJugador2;

        Tablero tablero = esJugador1
            ? tablero1 : tablero2;

        if (cantidad >= nombres.length) {

            jugador.enviarMensaje(
                new Mensaje("COLOCACION_ERROR",
                    "Ya colocaste todos tus barcos.")
            );

            return;
        }

        String nombreEsperado = nombres[cantidad];
        int longitudEsperada = longitudes[cantidad];

        if (mensaje.getLongitud() != longitudEsperada ||
            !nombreEsperado.equals(mensaje.getContenido())) {

            jugador.enviarMensaje(
                new Mensaje("COLOCACION_ERROR",
                    "Datos del barco incorrectos.")
            );

            return;
        }

        boolean colocado = tablero.colocarBarco(
            nombreEsperado,
            mensaje.getFila(),
            mensaje.getColumna(),
            longitudEsperada,
            mensaje.isHorizontal()
        );

        if (!colocado) {

            jugador.enviarMensaje(
                new Mensaje("COLOCACION_ERROR",
                    "Posición inválida o superpuesta. Intentá nuevamente.")
            );

            return;
        }

        if (esJugador1) {
            barcosJugador1++;
        } else {
            barcosJugador2++;
        }

        jugador.enviarMensaje(
            new Mensaje("COLOCACION_OK",
                nombreEsperado + " colocado correctamente.")
        );

        System.out.println(
            jugador.getNombre() +
            " colocó " + nombreEsperado
        );
    }

    private void jugadorListo(ManejadorCliente jugador) {

        if (jugador == jugador1) {

            if (barcosJugador1 != 5) {
                jugador.enviarMensaje(
                    new Mensaje("ERROR",
                        "Todavía no colocaste los cinco barcos.")
                );
                return;
            }

            listoJugador1 = true;

        } else {

            if (barcosJugador2 != 5) {
                jugador.enviarMensaje(
                    new Mensaje("ERROR",
                        "Todavía no colocaste los cinco barcos.")
                );
                return;
            }

            listoJugador2 = true;
        }

        jugador.enviarMensaje(
            new Mensaje("ESPERA",
                "Esperando que el otro jugador esté listo.")
        );

        if (listoJugador1 && listoJugador2) {

            jugador1.enviarMensaje(
                new Mensaje("TURNO",
                    "¡Comienza la partida! Es tu turno.")
            );

            jugador2.enviarMensaje(
                new Mensaje("ESPERA",
                    "Comienza el Jugador 1.")
            );

            System.out.println("Comienza la batalla.");
        }
    }

    private void realizarDisparo(
            ManejadorCliente jugador, Mensaje mensaje) {

        int jugadorActual = jugador == jugador1 ? 1 : 2;

        if (jugadorActual != turno) {

            jugador.enviarMensaje(
                new Mensaje("ERROR",
                    "No es tu turno.")
            );

            return;
        }

        int fila = mensaje.getFila();
        int columna = mensaje.getColumna();

        if (fila < 0 || fila >= 10 ||
            columna < 0 || columna >= 10) {

            jugador.enviarMensaje(
                new Mensaje("ERROR",
                    "Coordenadas fuera del tablero.")
            );

            return;
        }

        Tablero enemigo = jugadorActual == 1
            ? tablero2 : tablero1;

        String resultado = enemigo.disparar(fila, columna);

        if (resultado == null ||
            resultado.toLowerCase().contains("ya disparaste") ||
            resultado.toLowerCase().contains("inválida")) {

            jugador.enviarMensaje(
                new Mensaje("ERROR", resultado == null
                    ? "No se pudo realizar el disparo."
                    : resultado)
            );

            return;
        }

        ManejadorCliente contrario =
            jugadorActual == 1 ? jugador2 : jugador1;

        jugador.enviarMensaje(
        	    new Mensaje(
        	        "RESULTADO",
        	        resultado,
        	        null,
        	        fila,
        	        columna
        	    )
        	);

        	contrario.enviarMensaje(
        	    new Mensaje(
        	        "RESULTADO_RIVAL",
        	        jugador.getNombre() + " disparó. Resultado: " +
        	        resultado,
        	        null,
        	        fila,
        	        columna
        	    )
        	);
        System.out.println(
            jugador.getNombre() + " disparó (" +
            fila + "," + columna + "): " + resultado
        );

        if (enemigo.todosLosBarcosCaidos()) {

            finalizada = true;

            jugador.enviarMensaje(
                new Mensaje("FIN",
                    "¡FELICITACIONES! Ganaste la partida.")
            );

            contrario.enviarMensaje(
                new Mensaje("FIN",
                    "Perdiste. Todos tus barcos fueron hundidos.")
            );

            System.out.println(
                "Ganador: " + jugador.getNombre()
            );

            return;
        }

        turno = turno == 1 ? 2 : 1;

        contrario.enviarMensaje(
            new Mensaje("TURNO",
                "Es tu turno de disparar.")
        );
    }

    public synchronized void desconectar(
            ManejadorCliente jugador) {

        if (finalizada) {
            return;
        }

        finalizada = true;

        ManejadorCliente contrario =
            jugador == jugador1 ? jugador2 : jugador1;

        if (contrario != null) {

            contrario.enviarMensaje(
                new Mensaje("FIN",
                    "Tu oponente se desconectó.")
            );
        }
    }
}

