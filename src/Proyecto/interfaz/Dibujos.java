package Proyecto.interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.RadialGradientPaint;
import java.awt.geom.Path2D;
import java.awt.geom.Point2D;
import java.util.Random;

import Proyecto.modelo.Terreno;

/**
 * Ilustraciones del tablero hechas con Java2D. Todas usan la esquina (x, y) y el
 * lado de la casilla, asi se ven bien a cualquier tamano.
 */
final class Dibujos {
    private Dibujos() {
    }

    /** Dibuja con proporciones: 0 es el borde izquierdo o superior y 100 el opuesto. */
    private static final class Lienzo {
        private final Graphics2D g;
        private final double x;
        private final double y;
        private final double u;

        Lienzo(Graphics2D g, double x, double y, double lado) {
            this.g = g;
            this.x = x;
            this.y = y;
            this.u = lado / 100.0;
        }

        void poligono(Color color, double... puntos) {
            Path2D.Double forma = new Path2D.Double();
            forma.moveTo(x + puntos[0] * u, y + puntos[1] * u);
            for (int i = 2; i < puntos.length; i += 2) {
                forma.lineTo(x + puntos[i] * u, y + puntos[i + 1] * u);
            }
            forma.closePath();
            g.setColor(color);
            g.fill(forma);
        }

        void rectangulo(Color color, double px, double py, double ancho, double alto) {
            poligono(color, px, py, px + ancho, py, px + ancho, py + alto, px, py + alto);
        }

        void ovalo(Color color, double px, double py, double ancho, double alto) {
            g.setColor(color);
            g.fill(new java.awt.geom.Ellipse2D.Double(x + px * u, y + py * u, ancho * u, alto * u));
        }

        void linea(Color color, double grosor, double x1, double y1, double x2, double y2) {
            g.setColor(color);
            g.setStroke(new BasicStroke((float) (grosor * u), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new java.awt.geom.Line2D.Double(x + x1 * u, y + y1 * u, x + x2 * u, y + y2 * u));
        }

        void arco(Color color, double grosor, double px, double py, double ancho, double alto, int desde,
                int grados) {
            g.setColor(color);
            g.setStroke(new BasicStroke((float) (grosor * u), BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g.draw(new java.awt.geom.Arc2D.Double(x + px * u, y + py * u, ancho * u, alto * u, desde, grados,
                    java.awt.geom.Arc2D.OPEN));
        }
    }

    /**
     * @param semilla fija los detalles de cada casilla
     * @param tiempo  segundos transcurridos, para mover el agua
     */
    static void terreno(Graphics2D g, Terreno terreno, int x, int y, int lado, int semilla, double tiempo) {
        Lienzo l = new Lienzo(g, x, y, lado);
        Random azar = new Random(semilla * 31L + 17);
        if (terreno == Terreno.AGUA) {
            agua(g, l, x, y, lado, semilla, tiempo);
            return;
        }
        Color arriba = terreno == Terreno.BOSQUE ? new Color(104, 150, 70) : new Color(148, 188, 92);
        Color abajo = terreno == Terreno.BOSQUE ? new Color(78, 122, 55) : new Color(120, 163, 74);
        g.setPaint(new GradientPaint(x, y, arriba, x + lado, y + lado, abajo));
        g.fillRect(x, y, lado, lado);
        for (int i = 0; i < 9; i++) {
            double px = 6 + azar.nextInt(86);
            double py = 10 + azar.nextInt(82);
            Color hoja = azar.nextBoolean() ? new Color(180, 214, 115, 150) : new Color(75, 115, 45, 130);
            l.linea(hoja, 1.6, px, py, px - 2, py - 5);
            l.linea(hoja, 1.6, px, py, px + 3, py - 4);
        }
        if (terreno == Terreno.BOSQUE) {
            pino(l, 8, 8, 0.72);
            pino(l, 48, 4, 0.80);
            pino(l, 26, 34, 0.88);
        } else if (terreno == Terreno.MONTANA) {
            montana(l);
        } else if (azar.nextInt(4) == 0) {
            // De vez en cuando, unas flores.
            Color petalo = azar.nextBoolean() ? new Color(255, 236, 130) : new Color(250, 250, 250);
            double px = 20 + azar.nextInt(55);
            double py = 20 + azar.nextInt(55);
            for (int i = 0; i < 3; i++) {
                l.ovalo(petalo, px + i * 8, py + (i % 2) * 7, 5, 5);
            }
        }
    }

    private static void agua(Graphics2D g, Lienzo l, int x, int y, int lado, int semilla, double tiempo) {
        g.setPaint(new GradientPaint(x, y, new Color(70, 146, 198), x, y + lado, new Color(44, 108, 168)));
        g.fillRect(x, y, lado, lado);
        for (int i = 0; i < 3; i++) {
            double fase = tiempo * 1.6 + semilla * 0.9 + i * 2.1;
            double px = 10 + i * 24 + Math.sin(fase) * 8;
            double py = 14 + i * 28 + Math.cos(fase * 0.7) * 3;
            int brillo = (int) (110 + 80 * Math.sin(fase));
            l.arco(new Color(224, 244, 255, brillo), 2.6, px, py, 30, 14, 20, 140);
        }
    }

    private static void pino(Lienzo l, double x, double y, double escala) {
        l.ovalo(new Color(20, 40, 10, 70), x + 2, y + 56 * escala, 40 * escala, 12 * escala);
        l.rectangulo(new Color(94, 62, 34), x + 17 * escala, y + 48 * escala, 8 * escala, 14 * escala);
        for (int piso = 0; piso < 3; piso++) {
            double base = y + (26 + piso * 13) * escala;
            double mitad = (13 + piso * 4) * escala;
            double centro = x + 21 * escala;
            double punta = base - 25 * escala;
            l.poligono(new Color(44, 108, 52), centro, punta, centro - mitad, base, centro, base);
            l.poligono(new Color(26, 76, 38), centro, punta, centro + mitad, base, centro, base);
        }
    }

    private static void montana(Lienzo l) {
        l.ovalo(new Color(30, 30, 15, 60), 4, 76, 94, 20);
        l.poligono(new Color(150, 138, 116), 36, 22, 4, 86, 42, 86);
        l.poligono(new Color(104, 92, 76), 36, 22, 42, 86, 70, 86);
        l.poligono(new Color(172, 158, 134), 62, 8, 30, 88, 62, 88);
        l.poligono(new Color(112, 98, 80), 62, 8, 62, 88, 96, 88);
        l.poligono(Color.WHITE, 62, 8, 50, 38, 57, 33, 62, 40);
        l.poligono(new Color(205, 218, 232), 62, 8, 62, 40, 68, 32, 75, 38);
    }

    static void castillo(Graphics2D g, int x, int y, int lado, Color bando, double tiempo) {
        Lienzo l = new Lienzo(g, x, y, lado);
        Color piedra = new Color(196, 188, 172);
        Color sombra = new Color(146, 138, 124);
        l.ovalo(new Color(0, 0, 0, 60), 6, 74, 88, 18);
        // Muro central y dos torres.
        l.rectangulo(piedra, 26, 46, 48, 36);
        for (int i = 0; i < 4; i++) {
            l.rectangulo(piedra, 27 + i * 13, 39, 7, 8);
        }
        for (int torre = 0; torre < 2; torre++) {
            double tx = torre == 0 ? 10 : 68;
            l.rectangulo(piedra, tx, 36, 22, 48);
            l.rectangulo(sombra, tx + 14, 36, 8, 48);
            l.poligono(bando, tx - 3, 37, tx + 11, 15, tx + 25, 37);
            l.poligono(bando.darker(), tx + 11, 15, tx + 25, 37, tx + 11, 37);
            l.rectangulo(new Color(60, 45, 30), tx + 8, 48, 5, 10);
        }
        l.ovalo(new Color(80, 52, 28), 41, 60, 18, 20);
        l.rectangulo(new Color(80, 52, 28), 41, 70, 18, 12);
        // Bandera que ondea.
        double onda = Math.sin(tiempo * 4 + x) * 3;
        l.linea(new Color(70, 50, 30), 2.4, 50, 40, 50, 6);
        l.poligono(bando, 51, 6, 74, 10 + onda, 51, 19);
    }

    static void mina(Graphics2D g, int x, int y, int lado, Color bando, double tiempo) {
        Lienzo l = new Lienzo(g, x, y, lado);
        l.ovalo(new Color(0, 0, 0, 60), 6, 70, 88, 20);
        l.poligono(new Color(128, 108, 86), 8, 82, 22, 36, 48, 16, 76, 32, 92, 82);
        l.poligono(new Color(100, 82, 64), 48, 16, 76, 32, 92, 82, 62, 82);
        l.ovalo(new Color(38, 26, 18), 30, 44, 40, 40);
        l.rectangulo(new Color(38, 26, 18), 30, 64, 40, 18);
        Color viga = new Color(140, 96, 52);
        l.linea(viga, 6, 29, 82, 29, 50);
        l.linea(viga, 6, 71, 82, 71, 50);
        l.linea(viga, 6, 26, 48, 74, 48);
        // Pepitas de oro con un destello.
        l.poligono(Estilo.ORO, 36, 80, 42, 68, 50, 72, 52, 82);
        l.poligono(new Color(255, 221, 110), 48, 82, 56, 66, 64, 74, 62, 82);
        int brillo = (int) (127 + 127 * Math.sin(tiempo * 3 + x));
        l.linea(new Color(255, 255, 220, brillo), 2, 56, 58, 56, 68);
        l.linea(new Color(255, 255, 220, brillo), 2, 51, 63, 61, 63);
        l.linea(new Color(70, 50, 30), 2.4, 22, 38, 22, 8);
        l.poligono(bando, 23, 8, 44, 14, 23, 21);
    }

    /**
     * Ficha de una unidad: disco del color del reino con el arma de su tipo y su
     * inicial.
     *
     * @param agotada true si ya no puede atacar en este turno
     */
    static void ficha(Graphics2D g, double x, double y, int lado, Color bando, String codigo, char inicial,
            boolean agotada) {
        Lienzo l = new Lienzo(g, x, y, lado);
        Color base = agotada ? bando.darker().darker() : bando;
        l.ovalo(new Color(0, 0, 0, 80), 17, 66, 66, 18);
        l.ovalo(agotada ? new Color(150, 125, 70) : Estilo.ORO, 12, 3, 76, 76);
        l.ovalo(new Color(110, 78, 28), 15, 6, 70, 70);
        float centroX = (float) (x + lado * 0.50);
        float centroY = (float) (y + lado * 0.41);
        g.setPaint(new RadialGradientPaint(new Point2D.Float(centroX - lado * 0.12f, centroY - lado * 0.16f),
                lado * 0.55f, new float[] { 0f, 1f },
                new Color[] { base.brighter(), base.darker() }));
        g.fill(new java.awt.geom.Ellipse2D.Double(x + lado * 0.17, y + lado * 0.08, lado * 0.66, lado * 0.66));
        switch (codigo) {
            case "MAGO" -> baston(l);
            case "PALADIN" -> martillo(l);
            default -> espada(l);
        }
        texto(g, String.valueOf(inicial), x + lado * 0.50, y + lado * 0.57,
                Estilo.letra(Font.BOLD, Math.max(9, lado * 30 / 100)), Color.WHITE);
    }

    private static void espada(Lienzo l) {
        l.poligono(new Color(232, 238, 245), 50, 9, 55, 16, 54, 34, 46, 34, 45, 16);
        l.linea(new Color(150, 165, 185), 1.5, 50, 13, 50, 33);
        l.linea(Estilo.ORO, 4.5, 39, 35, 61, 35);
        l.linea(new Color(110, 70, 35), 4.5, 50, 38, 50, 41);
    }

    private static void baston(Lienzo l) {
        l.linea(new Color(150, 100, 55), 5, 39, 41, 59, 19);
        l.ovalo(new Color(150, 235, 255, 110), 52, 7, 22, 22);
        l.ovalo(new Color(180, 245, 255), 57, 12, 12, 12);
        l.ovalo(Color.WHITE, 59, 14, 4, 4);
        l.ovalo(new Color(255, 240, 160), 33, 17, 4, 4);
        l.ovalo(new Color(255, 240, 160), 42, 10, 3, 3);
    }

    private static void martillo(Lienzo l) {
        l.linea(new Color(150, 100, 55), 5, 50, 22, 50, 41);
        l.poligono(new Color(225, 231, 240), 33, 11, 67, 11, 67, 26, 33, 26);
        l.poligono(new Color(155, 168, 188), 33, 21, 67, 21, 67, 26, 33, 26);
        l.linea(Estilo.ORO, 3, 50, 12, 50, 25);
    }

    /** Barra de vida que pasa de verde a rojo. */
    static void vida(Graphics2D g, double x, double y, int lado, double parte) {
        Lienzo l = new Lienzo(g, x, y, lado);
        double p = Math.max(0, Math.min(1, parte));
        l.rectangulo(new Color(40, 24, 12), 14, 83, 72, 12);
        Color color = p > 0.5 ? new Color(96, 214, 74) : p > 0.25 ? new Color(240, 186, 45) : new Color(226, 62, 50);
        l.rectangulo(color, 16, 85, 68 * p, 8);
        l.rectangulo(new Color(255, 255, 255, 80), 16, 85, 68 * p, 3);
    }

    /** Numero de vida de un edificio sobre una placa. */
    static void placa(Graphics2D g, int x, int y, int lado, String valor) {
        Font letra = Estilo.letra(Font.BOLD, Math.max(9, lado / 5));
        g.setFont(letra);
        int ancho = g.getFontMetrics().stringWidth(valor) + lado / 6;
        int alto = lado * 23 / 100;
        int px = x + (lado - ancho) / 2;
        int py = y + lado - alto - 1;
        g.setColor(new Color(50, 30, 15, 215));
        g.fillRoundRect(px, py, ancho, alto, alto / 2, alto / 2);
        texto(g, valor, x + lado / 2.0, py + alto / 2.0, letra, Estilo.PERGAMINO);
    }

    /** Texto centrado en un punto, con contorno oscuro. */
    static void texto(Graphics2D g, String texto, double centroX, double centroY, Font letra, Color color) {
        g.setFont(letra);
        FontMetrics medidas = g.getFontMetrics();
        float px = (float) (centroX - medidas.stringWidth(texto) / 2.0);
        float py = (float) (centroY + (medidas.getAscent() - medidas.getDescent()) / 2.0);
        g.setColor(new Color(0, 0, 0, Math.min(190, color.getAlpha())));
        float borde = Math.max(1f, letra.getSize() / 18f);
        g.drawString(texto, px - borde, py);
        g.drawString(texto, px + borde, py);
        g.drawString(texto, px, py - borde);
        g.drawString(texto, px, py + borde * 1.6f);
        g.setColor(color);
        g.drawString(texto, px, py);
    }
}
