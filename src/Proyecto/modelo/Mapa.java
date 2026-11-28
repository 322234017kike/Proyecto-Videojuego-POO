package Proyecto.modelo;

import java.util.List;

/** Matriz de casillas. */
public class Mapa {
    private final Casilla[][] casillas;
    private final int ancho;
    private final int alto;

    /** Construye el mapa a partir de las filas de texto de mapa.txt. */
    public Mapa(List<String> filas) {
        if (filas.isEmpty()) {
            throw new IllegalArgumentException("El mapa esta vacio");
        }
        alto = filas.size();
        ancho = filas.get(0).length();
        casillas = new Casilla[alto][ancho];
        for (int y = 0; y < alto; y++) {
            String fila = filas.get(y);
            if (fila.length() != ancho) {
                throw new IllegalArgumentException("La fila " + y + " del mapa no mide " + ancho);
            }
            for (int x = 0; x < ancho; x++) {
                casillas[y][x] = new Casilla(new Posicion(x, y), Terreno.desdeSimbolo(fila.charAt(x)));
            }
        }
    }

    public int getAncho() {
        return ancho;
    }

    public int getAlto() {
        return alto;
    }

    public boolean contiene(Posicion p) {
        return p.x() >= 0 && p.x() < ancho && p.y() >= 0 && p.y() < alto;
    }

    public Casilla getCasilla(Posicion p) {
        if (!contiene(p)) {
            throw new IllegalArgumentException("Posicion fuera del mapa: " + p);
        }
        return casillas[p.y()][p.x()];
    }
}
