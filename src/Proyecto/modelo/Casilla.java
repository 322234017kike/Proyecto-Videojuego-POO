package Proyecto.modelo;

/** Una celda del mapa. */
public class Casilla {
    private final Posicion posicion;
    private final Terreno terreno;

    public Casilla(Posicion posicion, Terreno terreno) {
        this.posicion = posicion;
        this.terreno = terreno;
    }

    public Posicion getPosicion() {
        return posicion;
    }

    public Terreno getTerreno() {
        return terreno;
    }
}
