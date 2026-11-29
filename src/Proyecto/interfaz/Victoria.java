package Proyecto.interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.Random;

import Proyecto.modelo.Bando;

/** Pantalla de victoria que se dibuja encima del tablero. */
final class Victoria {
    private static final Color[] CONFETI = { Estilo.ORO, new Color(255, 245, 210), new Color(220, 70, 60),
        new Color(70, 130, 230), new Color(100, 200, 90) };

    private Victoria() {
    }

    /** @param segundos tiempo transcurrido desde que se gano */
    static void dibujar(Graphics2D g, int ancho, int alto, Bando ganador, double segundos) {
        // El velo y el cartel aparecen poco a poco, despues del ultimo golpe.
        double aparicion = Math.max(0, Math.min(1, (segundos - 0.6) / 0.6));
        if (aparicion <= 0) {
            return;
        }
        g.setColor(new Color(10, 5, 0, (int) (160 * aparicion)));
        g.fillRect(0, 0, ancho, alto);

        Random azar = new Random(3);
        for (int i = 0; i < 140; i++) {
            double velocidad = 60 + azar.nextInt(110);
            double x = azar.nextInt(Math.max(1, ancho)) + Math.sin(segundos * 2 + i) * 12;
            double y = (azar.nextInt(Math.max(1, alto)) + segundos * velocidad) % Math.max(1, alto);
            g.setColor(CONFETI[i % CONFETI.length]);
            g.fillRect((int) x, (int) y, 6, 10);
        }

        int cartelAncho = ancho * 7 / 10;
        int cartelAlto = alto * 2 / 5;
        int x = (ancho - cartelAncho) / 2;
        int y = (int) ((alto - cartelAlto) / 2 - (1 - aparicion) * alto / 4);
        Estilo.madera(g, x - 12, y - 12, cartelAncho + 24, cartelAlto + 24, 30, Estilo.MADERA_CLARA,
                Estilo.MADERA_OSCURA);
        g.setColor(Estilo.PERGAMINO);
        g.fillRoundRect(x, y, cartelAncho, cartelAlto, 20, 20);
        g.setStroke(new BasicStroke(3));
        g.setColor(Estilo.ORO);
        g.drawRoundRect(x, y, cartelAncho, cartelAlto, 20, 20);

        Color color = ganador == Bando.AZUL ? TableroPanel.AZUL : TableroPanel.ROJO;
        double centro = ancho / 2.0;
        Dibujos.texto(g, "¡VICTORIA!", centro, y + cartelAlto * 0.30,
                Estilo.letra(Font.BOLD, Math.max(16, cartelAncho / 9)), Estilo.ORO);
        Dibujos.texto(g, "Reino " + ganador, centro, y + cartelAlto * 0.60,
                Estilo.letra(Font.BOLD, Math.max(14, cartelAncho / 14)), color);
        Dibujos.texto(g, "Haz clic para volver al menú", centro, y + cartelAlto * 0.83,
                Estilo.letra(Font.ITALIC, Math.max(11, cartelAncho / 28)), Estilo.PERGAMINO);
    }
}
