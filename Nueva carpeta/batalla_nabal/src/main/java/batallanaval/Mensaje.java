package batallanaval;

import java.io.Serializable;

public class Mensaje implements Serializable {

    private static final long serialVersionUID = 1L;

    private String tipo;
    private String contenido;
    private String jugador;

    private int fila;
    private int columna;

    private int longitud;
    private boolean horizontal;

    public Mensaje(String tipo, String contenido) {

        this.tipo = tipo;
        this.contenido = contenido;
    }

    public Mensaje(String tipo, String contenido,
                   String jugador, int fila, int columna) {

        this.tipo = tipo;
        this.contenido = contenido;
        this.jugador = jugador;
        this.fila = fila;
        this.columna = columna;
    }

    public Mensaje(String tipo, String contenido,
                   String jugador, int fila, int columna,
                   int longitud, boolean horizontal) {

        this.tipo = tipo;
        this.contenido = contenido;
        this.jugador = jugador;
        this.fila = fila;
        this.columna = columna;
        this.longitud = longitud;
        this.horizontal = horizontal;
    }

    public String getTipo() {
        return tipo;
    }

    public String getContenido() {
        return contenido;
    }

    public String getJugador() {
        return jugador;
    }

    public int getFila() {
        return fila;
    }

    public int getColumna() {
        return columna;
    }

    public int getLongitud() {
        return longitud;
    }

    public boolean isHorizontal() {
        return horizontal;
    }
}
