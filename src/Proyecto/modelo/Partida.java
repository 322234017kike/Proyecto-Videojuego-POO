package Proyecto.modelo;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Estado completo del juego: mapa, jugadores, unidades y edificios. */
public class Partida {
    private final Mapa mapa;
    private final Map<Bando, Jugador> jugadores = new EnumMap<>(Bando.class);
    private final List<Unidad> unidades = new ArrayList<>();
    private final List<Edificio> edificios = new ArrayList<>();
    private int turno;
    private Bando bandoActual;

    public Partida(Mapa mapa, int turno, Bando bandoActual) {
        this.mapa = mapa;
        this.turno = turno;
        this.bandoActual = bandoActual;
    }

    public Mapa getMapa() {
        return mapa;
    }

    public int getTurno() {
        return turno;
    }

    public Bando getBandoActual() {
        return bandoActual;
    }

    public Jugador getJugador(Bando bando) {
        return jugadores.get(bando);
    }

    public List<Unidad> getUnidades() {
        return Collections.unmodifiableList(unidades);
    }

    public List<Edificio> getEdificios() {
        return Collections.unmodifiableList(edificios);
    }

    public void agregar(Jugador jugador) {
        jugadores.put(jugador.getBando(), jugador);
    }

    public void agregar(Unidad unidad) {
        verificarLibre(unidad.getPosicion());
        if (buscarUnidad(unidad.getId()) != null) {
            throw new IllegalArgumentException("Id de unidad repetido: " + unidad.getId());
        }
        unidades.add(unidad);
    }

    public void agregar(Edificio edificio) {
        verificarLibre(edificio.getPosicion());
        edificios.add(edificio);
    }

    private void verificarLibre(Posicion p) {
        if (!estaLibre(p)) {
            throw new IllegalArgumentException("La casilla " + p + " no esta libre");
        }
    }

    /** Devuelve null si no existe. */
    public Unidad buscarUnidad(int id) {
        for (Unidad unidad : unidades) {
            if (unidad.getId() == id) {
                return unidad;
            }
        }
        return null;
    }

    /** Unidad o edificio que ocupa la posicion, o null. */
    public Atacable objetivoEn(Posicion p) {
        for (Unidad unidad : unidades) {
            if (unidad.getPosicion().equals(p)) {
                return unidad;
            }
        }
        for (Edificio edificio : edificios) {
            if (edificio.getPosicion().equals(p)) {
                return edificio;
            }
        }
        return null;
    }

    /** Dentro del mapa, transitable y sin nadie encima. */
    public boolean estaLibre(Posicion p) {
        return mapa.contiene(p)
                && mapa.getCasilla(p).getTerreno().esTransitable()
                && objetivoEn(p) == null;
    }

    public int siguienteId() {
        int mayor = 0;
        for (Unidad unidad : unidades) {
            mayor = Math.max(mayor, unidad.getId());
        }
        return mayor + 1;
    }

    public void eliminarDestruidos() {
        unidades.removeIf(Unidad::estaDestruido);
        edificios.removeIf(Edificio::estaDestruido);
    }

    /** El bando que aun tiene castillo cuando el otro ya no; null si siguen ambos. */
    public Bando getGanador() {
        for (Bando bando : Bando.values()) {
            if (!tieneCastillo(bando.rival())) {
                return bando;
            }
        }
        return null;
    }

    private boolean tieneCastillo(Bando bando) {
        return edificios.stream().anyMatch(e -> e instanceof Castillo && e.getBando() == bando);
    }

    /** Pasa el turno al rival. El numero sube cuando vuelve a jugar AZUL. */
    public void cambiarTurno() {
        bandoActual = bandoActual.rival();
        if (bandoActual == Bando.AZUL) {
            turno++;
        }
    }
}
