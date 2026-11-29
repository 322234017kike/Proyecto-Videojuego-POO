package Proyecto.consola;

import Proyecto.modelo.Atacable;
import Proyecto.modelo.Edificio;
import Proyecto.modelo.Mapa;
import Proyecto.modelo.Partida;
import Proyecto.modelo.Posicion;
import Proyecto.modelo.TipoUnidad;
import Proyecto.modelo.Unidad;

/** Convierte el estado del juego en texto. */
public class VistaConsola {

    public String dibujar(Partida partida) {
        Mapa mapa = partida.getMapa();
        StringBuilder texto = new StringBuilder("\n    ");
        for (int x = 0; x < mapa.getAncho(); x++) {
            texto.append(String.format("%3d", x));
        }
        texto.append('\n');
        for (int y = 0; y < mapa.getAlto(); y++) {
            texto.append(String.format("%3d ", y));
            for (int x = 0; x < mapa.getAncho(); x++) {
                texto.append(String.format("%3s", celda(partida, new Posicion(x, y))));
            }
            texto.append('\n');
        }
        return texto.toString();
    }

    private String celda(Partida partida, Posicion p) {
        Atacable ocupante = partida.objetivoEn(p);
        if (ocupante instanceof Unidad u) {
            // La letra indica el tipo y el numero es el id de la unidad.
            return u.getBando().marcar(u.getTipo().simbolo()) + "" + u.getId();
        }
        if (ocupante instanceof Edificio e) {
            return String.valueOf(e.getBando().marcar(e.getSimbolo()));
        }
        return String.valueOf(partida.getMapa().getCasilla(p).getTerreno().getSimbolo());
    }

    public String resumen(Partida partida) {
        StringBuilder texto = new StringBuilder();
        texto.append("Turno ").append(partida.getTurno())
                .append(" | Juega ").append(partida.getBandoActual())
                .append(" | Oro ").append(partida.getJugador(partida.getBandoActual()).getOro())
                .append('\n');
        for (Unidad u : partida.getUnidades()) {
            texto.append(String.format("  #%-3d %-9s %-5s %-8s vida %3d/%-3d mover:%s atacar:%s%n",
                    u.getId(), u.getTipo().nombre(), u.getBando(), u.getPosicion(),
                    u.getVida(), u.getTipo().vidaMaxima(),
                    u.haMovido() || u.haAtacado() ? "no" : "si",
                    u.haAtacado() ? "no" : "si"));
        }
        for (Edificio e : partida.getEdificios()) {
            texto.append(String.format("  %-13s %-5s %-8s vida %3d%n",
                    e.getCodigo(), e.getBando(), e.getPosicion(), e.getVida()));
        }
        return texto.toString();
    }

    public String tipos(Iterable<TipoUnidad> tipos) {
        StringBuilder texto = new StringBuilder("Unidades que puedes entrenar:\n");
        for (TipoUnidad t : tipos) {
            texto.append(String.format("  %-9s costo %3d  vida %3d  poder %2d  defensa %2d  mov %d  alcance %d%n",
                    t.codigo(), t.costo(), t.vidaMaxima(), t.ataque() + t.arma().dano(),
                    t.defensa(), t.movimiento(), t.alcance()));
        }
        return texto.toString();
    }

    public String ayuda() {
        return """
                Comandos:
                  mover ID X Y      mueve una unidad (X = columna, Y = fila)
                  atacar ID X Y     ataca lo que este en esa casilla
                  entrenar TIPO     compra una unidad junto a tu castillo
                  tipos             muestra costos y estadisticas
                  fin               termina tu turno
                  guardar NOMBRE    guarda la partida (nombre solo con letras)
                  cargar NOMBRE     recupera una partida guardada
                  partidas          lista las partidas guardadas
                  nueva             reinicia la partida
                  ayuda / salir
                Mapa: . llano   * bosque (+4 def)   ^ montana (+8 def)   ~ agua
                      G Guerrero  M Mago  P Paladin  C Castillo  O Mina
                      MAYUSCULAS = AZUL, minusculas = ROJO
                """;
    }
}
