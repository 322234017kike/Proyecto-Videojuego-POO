package Proyecto.modelo;

/** Estadisticas de un tipo de unidad, leidas de unidades.txt. */
public record TipoUnidad(String codigo, String nombre, int vidaMaxima, int ataque, int defensa,
        int movimiento, int alcance, int costo, Arma arma, boolean cruzaAgua) {

    /** Letra con la que se dibuja en el mapa. */
    public char simbolo() {
        return codigo.charAt(0);
    }
}
