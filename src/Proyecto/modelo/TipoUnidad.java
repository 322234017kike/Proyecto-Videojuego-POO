package Proyecto.modelo;

/** Estadisticas de un tipo de unidad, leidas de unidades.txt. */
public record TipoUnidad(String codigo, String nombre, int vidaMaxima, int ataque, int defensa,
        int movimiento, int alcance, int costo, Arma arma, boolean cruzaAgua) {
    /** Tope de movimiento y alcance: de sobra para cualquier mapa. */
    private static final int DISTANCIA_MAXIMA = 100;

    public TipoUnidad {
        if (codigo.isBlank() || nombre.isBlank()) {
            throw new IllegalArgumentException("El tipo y el nombre no pueden estar vacios");
        }
        exigir("vida", vidaMaxima, 1, Integer.MAX_VALUE);
        exigir("ataque", ataque, 0, Integer.MAX_VALUE);
        exigir("defensa", defensa, 0, Integer.MAX_VALUE);
        exigir("movimiento", movimiento, 0, DISTANCIA_MAXIMA);
        exigir("alcance", alcance, 1, DISTANCIA_MAXIMA);
        exigir("costo", costo, 0, Integer.MAX_VALUE);
        exigir("dano del arma", arma.dano(), 0, Integer.MAX_VALUE);
    }

    private static void exigir(String campo, int valor, int minimo, int maximo) {
        if (valor < minimo || valor > maximo) {
            throw new IllegalArgumentException("El valor de " + campo + " debe estar entre " + minimo
                    + (maximo == Integer.MAX_VALUE ? " o mas" : " y " + maximo) + ": " + valor);
        }
    }

    /** Letra con la que se dibuja en el mapa. */
    public char simbolo() {
        return codigo.charAt(0);
    }
}
