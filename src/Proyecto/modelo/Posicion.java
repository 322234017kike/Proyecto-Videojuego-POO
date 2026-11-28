package Proyecto.modelo;

/** Coordenada inmutable del mapa: x es la columna, y es la fila. */
public record Posicion(int x, int y) {

    /** Distancia en pasos (sin diagonales). */
    public int distancia(Posicion otra) {
        return Math.abs(x - otra.x) + Math.abs(y - otra.y);
    }

    @Override
    public String toString() {
        return "(" + x + "," + y + ")";
    }
}
