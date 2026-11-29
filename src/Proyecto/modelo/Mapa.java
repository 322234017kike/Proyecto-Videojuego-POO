package Proyecto.modelo;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Deque;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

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

    /**
     * Camino mas corto por casillas transitables, incluyendo ambos extremos. Si no
     * hay ninguno, devuelve solo el origen y el destino.
     */
    public List<Posicion> camino(Posicion origen, Posicion destino) {
        Map<Posicion, Posicion> desde = new HashMap<>();
        Deque<Posicion> pendientes = new ArrayDeque<>();
        desde.put(origen, origen);
        pendientes.add(origen);
        while (!pendientes.isEmpty() && !desde.containsKey(destino)) {
            Posicion p = pendientes.remove();
            for (Posicion vecina : p.vecinas()) {
                if (contiene(vecina) && getCasilla(vecina).getTerreno().esTransitable()
                        && desde.putIfAbsent(vecina, p) == null) {
                    pendientes.add(vecina);
                }
            }
        }
        if (!desde.containsKey(destino)) {
            return List.of(origen, destino);
        }
        List<Posicion> pasos = new ArrayList<>();
        for (Posicion p = destino; !p.equals(origen); p = desde.get(p)) {
            pasos.add(p);
        }
        pasos.add(origen);
        Collections.reverse(pasos);
        return pasos;
    }

    public Casilla getCasilla(Posicion p) {
        if (!contiene(p)) {
            throw new IllegalArgumentException("Posicion fuera del mapa: " + p);
        }
        return casillas[p.y()][p.x()];
    }
}
