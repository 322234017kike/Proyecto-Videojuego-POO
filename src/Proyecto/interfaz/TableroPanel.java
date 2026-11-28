package Proyecto.interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;

import Proyecto.modelo.Atacable;
import Proyecto.modelo.Bando;
import Proyecto.modelo.Edificio;
import Proyecto.modelo.Mapa;
import Proyecto.modelo.Mina;
import Proyecto.modelo.Partida;
import Proyecto.modelo.Posicion;
import Proyecto.modelo.Terreno;
import Proyecto.modelo.Unidad;

/** Dibuja el mapa y avisa en que casilla se hizo clic. */
public class TableroPanel extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int CELDA_INICIAL = 56;

    static final Color AZUL = new Color(37, 99, 200);
    static final Color ROJO = new Color(190, 50, 45);
    private static final Color DESTINO = new Color(255, 255, 255, 110);
    private static final Color SELECCION = new Color(255, 215, 0);
    private static final Color OBJETIVO = new Color(255, 40, 40);

    private transient Partida partida;
    private transient Posicion seleccion;
    private transient List<Posicion> destinos = List.of();
    private transient List<Posicion> objetivos = List.of();

    /**
     * @param alElegir    recibe la casilla del clic izquierdo
     * @param alCancelar  se ejecuta con el clic derecho
     */
    public TableroPanel(Consumer<Posicion> alElegir, Runnable alCancelar) {
        addMouseListener(new MouseAdapter() {
            @Override
            public void mousePressed(MouseEvent e) {
                if (SwingUtilities.isRightMouseButton(e)) {
                    alCancelar.run();
                    return;
                }
                Posicion p = posicionEn(e.getPoint());
                if (p != null && SwingUtilities.isLeftMouseButton(e)) {
                    alElegir.accept(p);
                }
            }
        });
        setToolTipText("");
    }

    public void mostrar(Partida partida, Posicion seleccion, List<Posicion> destinos,
            List<Posicion> objetivos) {
        this.partida = partida;
        this.seleccion = seleccion;
        this.destinos = List.copyOf(destinos);
        this.objetivos = List.copyOf(objetivos);
        repaint();
    }

    @Override
    public Dimension getPreferredSize() {
        if (partida == null) {
            return new Dimension(12 * CELDA_INICIAL, 10 * CELDA_INICIAL);
        }
        return new Dimension(partida.getMapa().getAncho() * CELDA_INICIAL,
                partida.getMapa().getAlto() * CELDA_INICIAL);
    }

    /** Lado de cada casilla segun el tamano actual del panel. */
    private int lado() {
        Mapa mapa = partida.getMapa();
        return Math.max(1, Math.min(getWidth() / mapa.getAncho(), getHeight() / mapa.getAlto()));
    }

    private int margenX() {
        return (getWidth() - lado() * partida.getMapa().getAncho()) / 2;
    }

    private int margenY() {
        return (getHeight() - lado() * partida.getMapa().getAlto()) / 2;
    }

    /** Casilla bajo un punto de la pantalla, o null si cae fuera del mapa. */
    Posicion posicionEn(Point punto) {
        if (partida == null) {
            return null;
        }
        int x = Math.floorDiv(punto.x - margenX(), lado());
        int y = Math.floorDiv(punto.y - margenY(), lado());
        Posicion p = new Posicion(x, y);
        return partida.getMapa().contiene(p) ? p : null;
    }

    @Override
    public String getToolTipText(MouseEvent e) {
        Posicion p = posicionEn(e.getPoint());
        if (p == null) {
            return null;
        }
        Atacable ocupante = partida.objetivoEn(p);
        Terreno terreno = partida.getMapa().getCasilla(p).getTerreno();
        String texto = p + " " + terreno.name().toLowerCase();
        if (terreno.getDefensaExtra() > 0) {
            texto += " (+" + terreno.getDefensaExtra() + " defensa)";
        }
        if (ocupante != null) {
            texto += " | " + ocupante.getDescripcion() + ", vida " + ocupante.getVida();
        }
        return texto;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (partida == null) {
            return;
        }
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        int lado = lado();
        g2.translate(margenX(), margenY());
        Mapa mapa = partida.getMapa();
        for (int y = 0; y < mapa.getAlto(); y++) {
            for (int x = 0; x < mapa.getAncho(); x++) {
                Posicion p = new Posicion(x, y);
                dibujarTerreno(g2, mapa.getCasilla(p).getTerreno(), x * lado, y * lado, lado);
                if (destinos.contains(p)) {
                    g2.setColor(DESTINO);
                    g2.fillRect(x * lado, y * lado, lado, lado);
                }
                g2.setColor(new Color(0, 0, 0, 50));
                g2.drawRect(x * lado, y * lado, lado, lado);
            }
        }
        for (Edificio e : partida.getEdificios()) {
            dibujarEdificio(g2, e, lado);
        }
        for (Unidad u : partida.getUnidades()) {
            dibujarUnidad(g2, u, lado);
        }
        for (Posicion p : objetivos) {
            marco(g2, p, lado, OBJETIVO);
        }
        if (seleccion != null) {
            marco(g2, seleccion, lado, SELECCION);
        }
        g2.dispose();
    }

    private void dibujarTerreno(Graphics2D g, Terreno terreno, int x, int y, int lado) {
        g.setColor(switch (terreno) {
            case LLANO -> new Color(150, 195, 105);
            case BOSQUE -> new Color(110, 165, 90);
            case MONTANA -> new Color(170, 160, 135);
            case AGUA -> new Color(85, 150, 205);
        });
        g.fillRect(x, y, lado, lado);
        if (terreno == Terreno.BOSQUE) {
            g.setColor(new Color(40, 100, 50));
            triangulo(g, x + lado / 10, y + lado * 8 / 10, lado * 5 / 10, lado * 6 / 10);
            triangulo(g, x + lado * 4 / 10, y + lado * 9 / 10, lado * 5 / 10, lado * 7 / 10);
        } else if (terreno == Terreno.MONTANA) {
            g.setColor(new Color(105, 95, 80));
            triangulo(g, x + lado / 20, y + lado * 9 / 10, lado * 9 / 10, lado * 8 / 10);
            g.setColor(Color.WHITE);
            triangulo(g, x + lado * 35 / 100, y + lado * 34 / 100, lado * 3 / 10, lado * 24 / 100);
        } else if (terreno == Terreno.AGUA) {
            g.setColor(new Color(220, 240, 255, 130));
            g.drawArc(x + lado / 8, y + lado / 4, lado / 3, lado / 5, 0, 180);
            g.drawArc(x + lado / 2, y + lado * 6 / 10, lado / 3, lado / 5, 0, 180);
        }
    }

    private void triangulo(Graphics2D g, int x, int base, int ancho, int alto) {
        g.fillPolygon(new int[] { x, x + ancho / 2, x + ancho },
                new int[] { base, base - alto, base }, 3);
    }

    private void dibujarEdificio(Graphics2D g, Edificio e, int lado) {
        int x = e.getPosicion().x() * lado;
        int y = e.getPosicion().y() * lado;
        g.setColor(color(e.getBando()));
        if (e instanceof Mina) {
            g.fillPolygon(new int[] { x + lado / 2, x + lado * 9 / 10, x + lado / 2, x + lado / 10 },
                    new int[] { y + lado / 10, y + lado / 2, y + lado * 8 / 10, y + lado / 2 }, 4);
        } else {
            // Castillo: muro con tres almenas.
            g.fillRect(x + lado / 8, y + lado * 3 / 10, lado * 3 / 4, lado / 2);
            for (int i = 0; i < 3; i++) {
                g.fillRect(x + lado / 8 + i * lado * 3 / 10, y + lado / 8, lado * 15 / 100, lado / 5);
            }
        }
        letra(g, String.valueOf(e.getSimbolo()), x + lado / 2, y + lado / 2, lado / 3);
        letraPequena(g, String.valueOf(e.getVida()), x + lado / 2, y + lado * 9 / 10, lado);
    }

    private void dibujarUnidad(Graphics2D g, Unidad u, int lado) {
        int x = u.getPosicion().x() * lado;
        int y = u.getPosicion().y() * lado;
        boolean agotada = u.getBando() == partida.getBandoActual() && u.haAtacado();
        Color base = color(u.getBando());
        g.setColor(agotada ? base.darker().darker() : base);
        g.fillOval(x + lado / 8, y + lado / 16, lado * 3 / 4, lado * 3 / 4);
        g.setColor(Color.WHITE);
        g.drawOval(x + lado / 8, y + lado / 16, lado * 3 / 4, lado * 3 / 4);
        letra(g, u.getTipo().simbolo() + "" + u.getId(), x + lado / 2, y + lado * 7 / 16, lado / 3);
        // Barra de vida.
        int ancho = lado * 3 / 4;
        int lleno = ancho * u.getVida() / u.getTipo().vidaMaxima();
        g.setColor(Color.DARK_GRAY);
        g.fillRect(x + lado / 8, y + lado * 85 / 100, ancho, lado / 10);
        g.setColor(new Color(80, 230, 90));
        g.fillRect(x + lado / 8, y + lado * 85 / 100, lleno, lado / 10);
    }

    private void letra(Graphics2D g, String texto, int centroX, int centroY, int tamano) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(8, tamano)));
        FontMetrics medidas = g.getFontMetrics();
        g.setColor(Color.WHITE);
        g.drawString(texto, centroX - medidas.stringWidth(texto) / 2,
                centroY + (medidas.getAscent() - medidas.getDescent()) / 2);
    }

    private void letraPequena(Graphics2D g, String texto, int centroX, int centroY, int lado) {
        g.setFont(new Font(Font.SANS_SERIF, Font.BOLD, Math.max(8, lado / 5)));
        int ancho = g.getFontMetrics().stringWidth(texto);
        g.setColor(new Color(0, 0, 0, 150));
        g.fillRect(centroX - ancho / 2 - 2, centroY - lado / 10, ancho + 4, lado / 5);
        letra(g, texto, centroX, centroY, lado / 5);
    }

    private void marco(Graphics2D g, Posicion p, int lado, Color color) {
        g.setColor(color);
        g.setStroke(new BasicStroke(3));
        g.drawRect(p.x() * lado + 2, p.y() * lado + 2, lado - 4, lado - 4);
    }

    private static Color color(Bando bando) {
        return bando == Bando.AZUL ? AZUL : ROJO;
    }
}
