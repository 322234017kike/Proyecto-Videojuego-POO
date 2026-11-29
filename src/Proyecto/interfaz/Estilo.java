package Proyecto.interfaz;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.GraphicsEnvironment;
import java.awt.RenderingHints;
import java.util.Arrays;
import java.util.Random;

/** Colores, letras y fondos del tema medieval. */
final class Estilo {
    static final Color PERGAMINO = new Color(242, 227, 190);
    static final Color PERGAMINO_OSCURO = new Color(205, 178, 128);
    static final Color TINTA = new Color(62, 40, 20);
    static final Color MADERA = new Color(116, 76, 42);
    static final Color MADERA_OSCURA = new Color(62, 39, 22);
    static final Color MADERA_CLARA = new Color(158, 108, 62);
    static final Color ORO = new Color(232, 188, 70);

    private static final String FAMILIA = familia("Palatino Linotype", "Book Antiqua", "Georgia");

    private Estilo() {
    }

    /** La primera letra instalada de la lista; si no hay ninguna, una con remates. */
    private static String familia(String... preferidas) {
        // Se puede fijar la letra para no revisar todas las instaladas (version web).
        String fija = System.getProperty("imperios.fuente");
        if (fija != null) {
            return fija;
        }
        String[] instaladas = GraphicsEnvironment.getLocalGraphicsEnvironment().getAvailableFontFamilyNames();
        for (String nombre : preferidas) {
            if (Arrays.asList(instaladas).contains(nombre)) {
                return nombre;
            }
        }
        return Font.SERIF;
    }

    static Font letra(int estilo, int tamano) {
        return new Font(FAMILIA, estilo, tamano);
    }

    /** Copia del contexto grafico con los bordes suavizados. */
    static void suavizar(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
    }

    /** Hoja de pergamino con motas y bordes tostados. */
    static void pergamino(Graphics2D g, int ancho, int alto) {
        g.setColor(PERGAMINO);
        g.fillRect(0, 0, ancho, alto);
        // Semilla fija: las motas no cambian al volver a dibujar.
        Random azar = new Random(7);
        g.setColor(new Color(150, 110, 60, 28));
        for (int i = 0; i < ancho * alto / 900; i++) {
            int lado = 1 + azar.nextInt(4);
            g.fillOval(azar.nextInt(Math.max(1, ancho)), azar.nextInt(Math.max(1, alto)), lado, lado);
        }
        for (int i = 0; i < 14; i++) {
            g.setColor(new Color(120, 80, 35, 6 + (14 - i)));
            g.drawRect(i, i, ancho - 2 * i - 1, alto - 2 * i - 1);
        }
    }

    /** Rellena un rectangulo redondeado con aspecto de tabla de madera. */
    static void madera(Graphics2D g, int x, int y, int ancho, int alto, int curva, Color claro, Color oscuro) {
        g.setPaint(new GradientPaint(x, y, claro, x, y + alto, oscuro));
        g.fillRoundRect(x, y, ancho, alto, curva, curva);
        g.setColor(new Color(40, 22, 10, 45));
        for (int veta = y + 5; veta < y + alto - 3; veta += 7) {
            g.drawArc(x + 6, veta - 3, Math.max(1, ancho - 12), 6, 200, 140);
        }
    }
}
