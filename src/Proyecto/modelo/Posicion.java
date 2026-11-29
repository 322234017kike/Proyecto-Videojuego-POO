package Proyecto.modelo;

import java.util.List;

/** Coordenada inmutable del mapa: x es la columna, y es la fila. */
public record Posicion(int x, int y) {

    /** Distancia en pasos (sin diagonales). */
    public int distancia(Posicion otra) {
        return Math.abs(x - otra.x) + Math.abs(y - otra.y);
    }

    /** Las cuatro casillas contiguas (pueden quedar fuera del mapa). */
    public List<Posicion> vecinas() {
        return List.of(new Posicion(x + 1, y), new Posicion(x - 1, y), new Posicion(x, y + 1),
                new Posicion(x, y - 1));
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
