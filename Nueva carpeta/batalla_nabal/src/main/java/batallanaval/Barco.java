package batallanaval;

public class Barco {

    private String nombre;
    private int longitud;
    private int impactos;

    // Constructor
    public Barco(String nombre, int longitud) {

        this.nombre = nombre;
        this.longitud = longitud;
        this.impactos = 0;

    }

    // Registrar un impacto
    public void recibirImpacto() {

        if (impactos < longitud) {
            impactos++;
        }

    }

    // Comprobar si esta hundido
    public boolean estaHundido() {

        return impactos >= longitud;

    }

    // Getters
    public String getNombre() {
        return nombre;
    }

    public int getLongitud() {
        return longitud;
    }

    public int getImpactos() {
        return impactos;
    }

}

