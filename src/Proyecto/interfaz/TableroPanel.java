package Proyecto.interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.List;
import java.util.function.Consumer;

import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;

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
    /** Espacio que ocupa el marco alrededor del mapa. */
    private static final int MARCO = 18;
    private static final int MILISEGUNDOS = 50;
    /** Tiempo minimo que se ve la victoria antes de aceptar el clic de salida. */
    private static final double SEGUNDOS_DE_VICTORIA = 1.8;

    static final Color AZUL = new Color(37, 99, 200);
    static final Color ROJO = new Color(190, 50, 45);
    private static final Color DESTINO = new Color(255, 248, 200, 90);
    private static final Color SELECCION = new Color(255, 215, 0);
    private static final Color OBJETIVO = new Color(255, 40, 40);

    private transient Partida partida;
    private transient BufferedImage fondo;
    private transient Posicion seleccion;
    private transient List<Posicion> destinos = List.of();
    private transient List<Posicion> objetivos = List.of();
    private final long inicio = System.nanoTime();
    private final transient Animaciones animaciones = new Animaciones();
    private final transient Timer reloj = new Timer(MILISEGUNDOS, _ -> repaint());
    /** Segundo en que se gano la partida; negativo mientras nadie ha ganado. */
    private double victoria = -1;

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
        animaciones.registrar(partida, tiempo());
        if (partida.getGanador() != null && victoria < 0) {
            victoria = tiempo();
        }
        repaint();
    }

    /** Verdadero cuando el cartel de victoria ya se pudo leer. */
    boolean victoriaVista() {
        return victoria >= 0 && tiempo() - victoria >= SEGUNDOS_DE_VICTORIA;
    }

    /** La animacion solo corre mientras el tablero esta en una ventana. */
    @Override
    public void addNotify() {
        super.addNotify();
        reloj.start();
    }

    @Override
    public void removeNotify() {
        reloj.stop();
        super.removeNotify();
    }

    @Override
    public Dimension getPreferredSize() {
        if (partida == null) {
            return new Dimension(12 * CELDA_INICIAL + 2 * MARCO, 10 * CELDA_INICIAL + 2 * MARCO);
        }
        return new Dimension(partida.getMapa().getAncho() * CELDA_INICIAL + 2 * MARCO,
                partida.getMapa().getAlto() * CELDA_INICIAL + 2 * MARCO);
    }

    /** Lado de cada casilla segun el tamano actual del panel. */
    private int lado() {
        Mapa mapa = partida.getMapa();
        return Math.max(1, Math.min((getWidth() - 2 * MARCO) / mapa.getAncho(),
                (getHeight() - 2 * MARCO) / mapa.getAlto()));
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
        Estilo.suavizar(g2);
        double tiempo = tiempo();
        dibujarFondo(g2);
        int lado = lado();
        g2.translate(margenX(), margenY());
        Mapa mapa = partida.getMapa();
        for (int y = 0; y < mapa.getAlto(); y++) {
            for (int x = 0; x < mapa.getAncho(); x++) {
                Posicion p = new Posicion(x, y);
                // Solo el agua se mueve; lo demas ya esta en el fondo guardado.
                if (mapa.getCasilla(p).getTerreno() == Terreno.AGUA) {
                    dibujarCasilla(g2, p, lado, tiempo);
                }
                if (destinos.contains(p)) {
                    g2.setColor(DESTINO);
                    g2.fillRoundRect(x * lado + 3, y * lado + 3, lado - 6, lado - 6, 12, 12);
                    g2.setColor(new Color(255, 250, 215, 210));
                    g2.setStroke(new BasicStroke(2));
                    g2.drawRoundRect(x * lado + 3, y * lado + 3, lado - 6, lado - 6, 12, 12);
                }
            }
        }
        for (Edificio e : partida.getEdificios()) {
            dibujarEdificio(g2, e, lado, tiempo);
        }
        for (Posicion p : objetivos) {
            marco(g2, p, lado, OBJETIVO);
        }
        if (seleccion != null) {
            marco(g2, seleccion, lado, SELECCION);
        }
        for (Unidad u : partida.getUnidades()) {
            dibujarUnidad(g2, u, lado, tiempo);
        }
        animaciones.dibujarDanos(g2, lado, tiempo);
        if (partida.getGanador() != null) {
            Victoria.dibujar(g2, mapa.getAncho() * lado, mapa.getAlto() * lado, partida.getGanador(),
                    tiempo - victoria);
        }
        g2.dispose();
    }

    /** Pinta el marco y el terreno guardados; los rehace si cambia el tamano. */
    private void dibujarFondo(Graphics2D g) {
        double escala = g.getTransform().getScaleX();
        int ancho = Math.max(1, (int) Math.ceil(getWidth() * escala));
        int alto = Math.max(1, (int) Math.ceil(getHeight() * escala));
        if (fondo == null || fondo.getWidth() != ancho || fondo.getHeight() != alto) {
            fondo = new BufferedImage(ancho, alto, BufferedImage.TYPE_INT_RGB);
            Graphics2D lienzo = fondo.createGraphics();
            Estilo.suavizar(lienzo);
            lienzo.scale(escala, escala);
            lienzo.setPaint(new GradientPaint(0, 0, new Color(76, 54, 36), 0, getHeight(), new Color(34, 23, 15)));
            lienzo.fillRect(0, 0, getWidth(), getHeight());
            int lado = lado();
            lienzo.translate(margenX(), margenY());
            Mapa mapa = partida.getMapa();
            dibujarMarco(lienzo, mapa.getAncho() * lado, mapa.getAlto() * lado);
            for (int y = 0; y < mapa.getAlto(); y++) {
                for (int x = 0; x < mapa.getAncho(); x++) {
                    dibujarCasilla(lienzo, new Posicion(x, y), lado, 0);
                }
            }
            lienzo.dispose();
        }
        g.drawImage(fondo, 0, 0, getWidth(), getHeight(), null);
    }

    private void dibujarCasilla(Graphics2D g, Posicion p, int lado, double tiempo) {
        Mapa mapa = partida.getMapa();
        Dibujos.terreno(g, mapa.getCasilla(p).getTerreno(), p.x() * lado, p.y() * lado, lado,
                p.y() * mapa.getAncho() + p.x(), tiempo);
        g.setStroke(new BasicStroke(1));
        g.setColor(new Color(30, 50, 10, 45));
        g.drawRect(p.x() * lado, p.y() * lado, lado, lado);
    }

    /** Segundos transcurridos desde que se creo el tablero. */
    private double tiempo() {
        return (System.nanoTime() - inicio) / 1e9;
    }

    /** Marco de madera con remaches dorados alrededor del mapa. */
    private void dibujarMarco(Graphics2D g, int ancho, int alto) {
        int m = MARCO - 2;
        g.setColor(new Color(0, 0, 0, 90));
        g.fillRoundRect(-m + 5, -m + 7, ancho + 2 * m, alto + 2 * m, 18, 18);
        Estilo.madera(g, -m, -m, ancho + 2 * m, alto + 2 * m, 18, Estilo.MADERA_CLARA, Estilo.MADERA_OSCURA);
        g.setStroke(new BasicStroke(2));
        g.setColor(Estilo.ORO);
        g.drawRoundRect(-m, -m, ancho + 2 * m, alto + 2 * m, 18, 18);
        g.drawRect(-2, -2, ancho + 3, alto + 3);
        for (int x : new int[] { -m + 2, ancho + m - 10 }) {
            for (int y : new int[] { -m + 2, alto + m - 10 }) {
                g.fillOval(x, y, 8, 8);
            }
        }
    }

    private void dibujarEdificio(Graphics2D g, Edificio e, int lado, double tiempo) {
        int x = e.getPosicion().x() * lado;
        int y = e.getPosicion().y() * lado;
        if (e instanceof Mina) {
            Dibujos.mina(g, x, y, lado, color(e.getBando()), tiempo);
        } else {
            Dibujos.castillo(g, x, y, lado, color(e.getBando()), tiempo);
        }
        Dibujos.placa(g, x, y, lado, String.valueOf(e.getVida()));
    }

    private void dibujarUnidad(Graphics2D g, Unidad u, int lado, double tiempo) {
        double[] donde = animaciones.posicionDe(u, tiempo);
        double x = donde[0] * lado;
        double y = donde[1] * lado;
        boolean agotada = u.getBando() == partida.getBandoActual() && u.haAtacado();
        Dibujos.ficha(g, x, y, lado, color(u.getBando()), u.getTipo().codigo(), u.getTipo().simbolo(), agotada);
        Dibujos.vida(g, x, y, lado, (double) u.getVida() / u.getTipo().vidaMaxima());
    }

    private void marco(Graphics2D g, Posicion p, int lado, Color color) {
        int x = p.x() * lado;
        int y = p.y() * lado;
        // El halo late para llamar la atencion.
        int halo = (int) (90 + 60 * Math.sin(tiempo() * 6));
        g.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(), halo));
        g.setStroke(new BasicStroke(8));
        g.drawRoundRect(x + 3, y + 3, lado - 6, lado - 6, 14, 14);
        g.setColor(color);
        g.setStroke(new BasicStroke(3));
        g.drawRoundRect(x + 3, y + 3, lado - 6, lado - 6, 14, 14);
    }

    private static Color color(Bando bando) {
        return bando == Bando.AZUL ? AZUL : ROJO;
    }
}
