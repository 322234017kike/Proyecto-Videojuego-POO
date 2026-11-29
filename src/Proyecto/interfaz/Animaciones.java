package Proyecto.interfaz;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import Proyecto.modelo.Edificio;
import Proyecto.modelo.Partida;
import Proyecto.modelo.Posicion;
import Proyecto.modelo.Unidad;

/**
 * Compara el tablero con la ultima vez que se dibujo para animar los cambios:
 * unidades que caminan y numeros de dano que suben. No modifica la partida.
 */
class Animaciones {
    private static final double SEGUNDOS_POR_CASILLA = 0.12;
    private static final double SEGUNDOS_DE_DANO = 1.3;

    /** Foto de una unidad o edificio. */
    private record Estado(Posicion posicion, int vida) {
    }

    /** Camino que esta recorriendo una unidad; con salto va por el aire. */
    private record Recorrido(List<Posicion> pasos, double inicio, boolean salto) {
        double duracion() {
            int casillas = salto
                    ? pasos.get(0).distancia(pasos.get(pasos.size() - 1))
                    : pasos.size() - 1;
            return Math.max(1, casillas) * SEGUNDOS_POR_CASILLA;
        }
    }

    private record Dano(Posicion posicion, int puntos, double inicio) {
    }

    private final Map<String, Estado> anterior = new HashMap<>();
    private final Map<Integer, Recorrido> recorridos = new HashMap<>();
    private final List<Dano> danos = new ArrayList<>();
    private boolean hayFoto;

    /** Anota lo que cambio desde la llamada anterior. */
    void registrar(Partida partida, double ahora) {
        Map<String, Estado> actual = new HashMap<>();
        for (Unidad u : partida.getUnidades()) {
            String clave = "U" + u.getId();
            Estado antes = anterior.get(clave);
            actual.put(clave, new Estado(u.getPosicion(), u.getVida()));
            if (antes != null && !antes.posicion().equals(u.getPosicion())) {
                boolean salto = u.getTipo().cruzaAgua();
                List<Posicion> pasos = salto
                        ? List.of(antes.posicion(), u.getPosicion())
                        : partida.getMapa().camino(antes.posicion(), u.getPosicion());
                recorridos.put(u.getId(), new Recorrido(pasos, ahora, salto));
            }
        }
        for (Edificio e : partida.getEdificios()) {
            actual.put("E" + e.getPosicion(), new Estado(e.getPosicion(), e.getVida()));
        }
        if (hayFoto) {
            anterior.forEach((clave, antes) -> {
                Estado despues = actual.get(clave);
                // Si ya no existe, perdio toda la vida que le quedaba.
                int perdida = antes.vida() - (despues == null ? 0 : despues.vida());
                if (perdida > 0) {
                    Posicion donde = despues == null ? antes.posicion() : despues.posicion();
                    danos.add(new Dano(donde, perdida, ahora));
                }
            });
        }
        anterior.clear();
        anterior.putAll(actual);
        hayFoto = true;
    }

    /** Columna y fila, quiza con decimales, donde hay que dibujar la unidad. */
    double[] posicionDe(Unidad unidad, double ahora) {
        Recorrido r = recorridos.get(unidad.getId());
        double avance = r == null ? 1 : (ahora - r.inicio()) / r.duracion();
        if (avance >= 1) {
            recorridos.remove(unidad.getId());
            return new double[] { unidad.getPosicion().x(), unidad.getPosicion().y() };
        }
        double tramo = Math.max(0, avance) * (r.pasos().size() - 1);
        int i = Math.min((int) tramo, r.pasos().size() - 2);
        Posicion de = r.pasos().get(i);
        Posicion a = r.pasos().get(i + 1);
        double parte = tramo - i;
        // Un salto describe un arco; al caminar hay un pequeno rebote por casilla.
        double altura = r.salto() ? Math.sin(Math.PI * parte) * 0.7 : Math.sin(Math.PI * parte) * 0.08;
        return new double[] { de.x() + (a.x() - de.x()) * parte, de.y() + (a.y() - de.y()) * parte - altura };
    }

    /** Numeros rojos que suben desde la casilla golpeada y se desvanecen. */
    void dibujarDanos(Graphics2D g, int lado, double ahora) {
        danos.removeIf(d -> ahora - d.inicio() >= SEGUNDOS_DE_DANO);
        for (Dano d : danos) {
            double avance = Math.max(0, (ahora - d.inicio()) / SEGUNDOS_DE_DANO);
            double x = (d.posicion().x() + 0.5) * lado;
            double y = (d.posicion().y() + 0.45 - avance * 0.7) * lado;
            int opacidad = (int) (255 * Math.min(1, 2 * (1 - avance)));
            if (avance < 0.3) {
                // Destello del golpe.
                g.setColor(new Color(255, 80, 40, (int) (150 * (1 - avance / 0.3))));
                g.fillOval(d.posicion().x() * lado + 4, d.posicion().y() * lado + 4, lado - 8, lado - 8);
            }
            Dibujos.texto(g, "-" + d.puntos(), x, y, Estilo.letra(Font.BOLD, Math.max(12, lado * 2 / 5)),
                    new Color(255, 90, 70, opacidad));
        }
    }
}
