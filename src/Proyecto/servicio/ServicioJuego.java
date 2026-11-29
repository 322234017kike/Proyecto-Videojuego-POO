package Proyecto.servicio;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import Proyecto.modelo.Atacable;
import Proyecto.modelo.Bando;
import Proyecto.modelo.Castillo;
import Proyecto.modelo.Edificio;
import Proyecto.modelo.Jugador;
import Proyecto.modelo.Mapa;
import Proyecto.modelo.Partida;
import Proyecto.modelo.Posicion;
import Proyecto.modelo.TipoUnidad;
import Proyecto.modelo.Unidad;

/**
 * Reglas del juego. No imprime nada: asi la consola y la futura
 * interfaz en Swing pueden usar la misma logica.
 */
public class ServicioJuego {
    private static final int DANO_MINIMO = 1;

    private final Partida partida;

    public ServicioJuego(Partida partida) {
        this.partida = partida;
    }

    public Partida getPartida() {
        return partida;
    }

    public String mover(int id, Posicion destino) throws ReglaException {
        Unidad unidad = unidadPropia(id);
        if (unidad.haMovido() || unidad.haAtacado()) {
            throw new ReglaException("Esa unidad ya no puede moverse en este turno");
        }
        if (!partida.estaLibre(destino)) {
            throw new ReglaException("La casilla " + destino + " no esta libre o no existe");
        }
        int pasos = unidad.getPosicion().distancia(destino);
        if (pasos > unidad.getTipo().movimiento()) {
            throw new ReglaException("Demasiado lejos: " + pasos + " pasos y su movimiento es "
                    + unidad.getTipo().movimiento());
        }
        if (!alcanzables(unidad).contains(destino)) {
            throw new ReglaException("El " + unidad.getTipo().nombre()
                    + " no puede cruzar el lago: no tiene camino con su movimiento");
        }
        unidad.mover(destino);
        return unidad.getDescripcion() + " se movio a " + destino;
    }

    public String atacar(int id, Posicion blanco) throws ReglaException {
        Unidad atacante = unidadPropia(id);
        if (atacante.haAtacado()) {
            throw new ReglaException("Esa unidad ya ataco en este turno");
        }
        Atacable objetivo = partida.objetivoEn(blanco);
        if (objetivo == null) {
            throw new ReglaException("No hay nada que atacar en " + blanco);
        }
        if (objetivo.getBando() == atacante.getBando()) {
            throw new ReglaException("No puedes atacar a tu propio reino");
        }
        if (atacante.getPosicion().distancia(blanco) > atacante.getTipo().alcance()) {
            throw new ReglaException("Fuera de alcance (alcance " + atacante.getTipo().alcance() + ")");
        }
        int dano = calcularDano(atacante, objetivo);
        objetivo.recibirDano(dano);
        atacante.marcarAtaque();
        String resultado = atacante.getDescripcion() + " ataco a " + objetivo.getDescripcion()
                + " y causo " + dano + " de dano";
        resultado += objetivo.estaDestruido()
                ? " (destruido)"
                : " (vida restante " + objetivo.getVida() + ")";
        partida.eliminarDestruidos();
        return resultado;
    }

    /** Casillas a las que la unidad puede moverse ahora; vacia si no puede. */
    public List<Posicion> destinosPosibles(int id) {
        Unidad unidad = partida.buscarUnidad(id);
        List<Posicion> destinos = new ArrayList<>();
        if (!puedeActuar(unidad) || unidad.haMovido() || unidad.haAtacado()) {
            return destinos;
        }
        Set<Posicion> alcanzables = alcanzables(unidad);
        for (int y = 0; y < partida.getMapa().getAlto(); y++) {
            for (int x = 0; x < partida.getMapa().getAncho(); x++) {
                Posicion p = new Posicion(x, y);
                if (alcanzables.contains(p) && partida.estaLibre(p)) {
                    destinos.add(p);
                }
            }
        }
        return destinos;
    }

    /**
     * Casillas a las que llega con su movimiento, esten ocupadas o no. Quien
     * cruza el agua puede saltarla; los demas avanzan paso a paso rodeandola.
     */
    private Set<Posicion> alcanzables(Unidad unidad) {
        Mapa mapa = partida.getMapa();
        Posicion origen = unidad.getPosicion();
        Set<Posicion> visitadas = new HashSet<>();
        if (unidad.getTipo().cruzaAgua()) {
            for (int y = 0; y < mapa.getAlto(); y++) {
                for (int x = 0; x < mapa.getAncho(); x++) {
                    Posicion p = new Posicion(x, y);
                    if (origen.distancia(p) <= unidad.getTipo().movimiento()) {
                        visitadas.add(p);
                    }
                }
            }
            return visitadas;
        }
        // Busqueda en anchura: cada vuelta avanza un paso.
        visitadas.add(origen);
        List<Posicion> frontera = List.of(origen);
        for (int paso = 0; paso < unidad.getTipo().movimiento(); paso++) {
            List<Posicion> siguientes = new ArrayList<>();
            for (Posicion p : frontera) {
                for (Posicion vecina : List.of(new Posicion(p.x() + 1, p.y()), new Posicion(p.x() - 1, p.y()),
                        new Posicion(p.x(), p.y() + 1), new Posicion(p.x(), p.y() - 1))) {
                    if (mapa.contiene(vecina) && mapa.getCasilla(vecina).getTerreno().esTransitable()
                            && visitadas.add(vecina)) {
                        siguientes.add(vecina);
                    }
                }
            }
            frontera = siguientes;
        }
        return visitadas;
    }

    /** Casillas con enemigos que la unidad puede atacar ahora. */
    public List<Posicion> objetivosPosibles(int id) {
        Unidad unidad = partida.buscarUnidad(id);
        if (!puedeActuar(unidad) || unidad.haAtacado()) {
            return new ArrayList<>();
        }
        List<Atacable> todos = new ArrayList<>(partida.getUnidades());
        todos.addAll(partida.getEdificios());
        return new ArrayList<>(todos.stream()
                .filter(o -> o.getBando() != unidad.getBando())
                .map(Atacable::getPosicion)
                .filter(p -> unidad.getPosicion().distancia(p) <= unidad.getTipo().alcance())
                .toList());
    }

    private boolean puedeActuar(Unidad unidad) {
        return partida.getGanador() == null && unidad != null
                && unidad.getBando() == partida.getBandoActual();
    }

    /** Poder del atacante menos la defensa del objetivo y la del terreno. */
    public int calcularDano(Unidad atacante, Atacable objetivo) {
        int defensa = objetivo.getDefensa()
                + partida.getMapa().getCasilla(objetivo.getPosicion()).getTerreno().getDefensaExtra();
        return Math.max(DANO_MINIMO, atacante.getPoder() - defensa);
    }

    /** La unidad nueva aparece junto al castillo y no actua hasta el siguiente turno. */
    public String entrenar(TipoUnidad tipo) throws ReglaException {
        exigirPartidaAbierta();
        if (tipo == null) {
            throw new ReglaException("Ese tipo de unidad no existe");
        }
        Bando bando = partida.getBandoActual();
        Jugador jugador = partida.getJugador(bando);
        if (jugador.getOro() < tipo.costo()) {
            throw new ReglaException("Necesitas " + tipo.costo() + " de oro y tienes " + jugador.getOro());
        }
        Posicion lugar = casillaJuntoAlCastillo(bando);
        Unidad nueva = new Unidad(partida.siguienteId(), tipo, bando, lugar);
        nueva.agotar();
        partida.agregar(nueva);
        jugador.gastarOro(tipo.costo());
        return nueva.getDescripcion() + " entrenado en " + lugar;
    }

    private Posicion casillaJuntoAlCastillo(Bando bando) throws ReglaException {
        for (Edificio edificio : partida.getEdificios()) {
            if (edificio instanceof Castillo && edificio.getBando() == bando) {
                Posicion centro = edificio.getPosicion();
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        Posicion p = new Posicion(centro.x() + dx, centro.y() + dy);
                        if (partida.estaLibre(p)) {
                            return p;
                        }
                    }
                }
            }
        }
        throw new ReglaException("No hay espacio libre junto a tu castillo");
    }

    /** Cambia de bando, cobra el ingreso y reactiva sus unidades. */
    public String terminarTurno() throws ReglaException {
        exigirPartidaAbierta();
        partida.cambiarTurno();
        Bando bando = partida.getBandoActual();
        int ingreso = partida.getEdificios().stream()
                .filter(e -> e.getBando() == bando)
                .mapToInt(Edificio::getIngreso)
                .sum();
        partida.getJugador(bando).ganarOro(ingreso);
        partida.getUnidades().stream()
                .filter(u -> u.getBando() == bando)
                .forEach(Unidad::reiniciarAcciones);
        return "Turno " + partida.getTurno() + " de " + bando + " (+" + ingreso + " de oro)";
    }

    private Unidad unidadPropia(int id) throws ReglaException {
        exigirPartidaAbierta();
        Unidad unidad = partida.buscarUnidad(id);
        if (unidad == null) {
            throw new ReglaException("No existe la unidad #" + id);
        }
        if (unidad.getBando() != partida.getBandoActual()) {
            throw new ReglaException("La unidad #" + id + " no es tuya");
        }
        return unidad;
    }

    private void exigirPartidaAbierta() throws ReglaException {
        if (partida.getGanador() != null) {
            throw new ReglaException("La partida ya termino");
        }
    }
}
