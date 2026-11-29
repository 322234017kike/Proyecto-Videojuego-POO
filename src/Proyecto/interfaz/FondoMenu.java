package Proyecto.interfaz;

import java.awt.Color;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.Polygon;
import java.awt.RadialGradientPaint;
import java.awt.image.BufferedImage;
import java.util.Random;

import javax.swing.JPanel;
import javax.swing.Timer;

/** Fondo del menu: atardecer con montanas, dos castillos y antorchas de luz. */
class FondoMenu extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int MILISEGUNDOS = 80;

    private final long inicio = System.nanoTime();
    private final transient Timer reloj = new Timer(MILISEGUNDOS, _ -> repaint());

    private transient BufferedImage paisaje;

    FondoMenu(LayoutManager distribucion) {
        super(distribucion);
    }

    /** La animacion solo corre mientras el panel esta en una ventana. */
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
    protected void paintComponent(Graphics graficos) {
        super.paintComponent(graficos);
        Graphics2D g = (Graphics2D) graficos.create();
        Estilo.suavizar(g);
        int ancho = Math.max(1, getWidth());
        int alto = Math.max(1, getHeight());
        double tiempo = (System.nanoTime() - inicio) / 1e9;

        // El paisaje no cambia: se pinta una vez y se reutiliza en cada cuadro.
        double escala = g.getTransform().getScaleX();
        int anchoReal = (int) Math.ceil(ancho * escala);
        int altoReal = (int) Math.ceil(alto * escala);
        if (paisaje == null || paisaje.getWidth() != anchoReal || paisaje.getHeight() != altoReal) {
            paisaje = new BufferedImage(anchoReal, altoReal, BufferedImage.TYPE_INT_RGB);
            Graphics2D lienzo = paisaje.createGraphics();
            Estilo.suavizar(lienzo);
            lienzo.scale(escala, escala);
            paisaje(lienzo, ancho, alto);
            lienzo.dispose();
        }
        g.drawImage(paisaje, 0, 0, ancho, alto, null);
        estrellas(g, ancho, alto, tiempo);

        int lado = Math.min(ancho / 4, alto * 2 / 5);
        Dibujos.castillo(g, ancho / 10, (int) (alto * 0.80) - lado * 3 / 4, lado, TableroPanel.AZUL, tiempo);
        Dibujos.castillo(g, ancho * 9 / 10 - lado, (int) (alto * 0.80) - lado * 3 / 4, lado, TableroPanel.ROJO,
                tiempo);
        titulo(g, ancho, alto);
        g.dispose();
    }

    /** Cielo, luna, montanas y colinas. */
    private void paisaje(Graphics2D g, int ancho, int alto) {
        g.setPaint(new GradientPaint(0, 0, new Color(24, 22, 62), 0, alto * 0.55f, new Color(122, 62, 104)));
        g.fillRect(0, 0, ancho, alto);
        g.setPaint(new GradientPaint(0, alto * 0.55f, new Color(122, 62, 104), 0, alto * 0.8f,
                new Color(240, 148, 84)));
        g.fillRect(0, (int) (alto * 0.55), ancho, alto);
        luna(g, ancho * 0.82f, alto * 0.18f, alto * 0.07f);
        montanas(g, ancho, alto, 0.62, new Color(78, 48, 88), 11);
        montanas(g, ancho, alto, 0.74, new Color(50, 34, 62), 23);
        // Colinas a los lados, dejando el centro para las opciones.
        g.setColor(new Color(30, 44, 34));
        g.fillOval(-ancho / 4, (int) (alto * 0.76), ancho * 3 / 4, alto / 2);
        g.fillOval(ancho / 2, (int) (alto * 0.76), ancho * 3 / 4, alto / 2);
        g.setColor(new Color(20, 31, 24));
        g.fillRect(0, (int) (alto * 0.90), ancho, alto);
    }

    private void titulo(Graphics2D g, int ancho, int alto) {
        int tamano = Math.max(40, Math.min(ancho / 10, alto / 7));
        Dibujos.texto(g, "IMPERIOS", ancho / 2.0, alto * 0.19, Estilo.letra(Font.BOLD, tamano), Estilo.ORO);
        Dibujos.texto(g, "Estrategia por turnos", ancho / 2.0, alto * 0.19 + tamano * 0.75,
                Estilo.letra(Font.ITALIC, Math.max(16, tamano / 4)), Estilo.PERGAMINO);
    }

    private void estrellas(Graphics2D g, int ancho, int alto, double tiempo) {
        Random azar = new Random(5);
        for (int i = 0; i < 110; i++) {
            int x = azar.nextInt(ancho);
            int y = azar.nextInt(Math.max(1, alto / 2));
            int brillo = (int) (130 + 110 * Math.sin(tiempo * 2 + i));
            g.setColor(new Color(255, 248, 220, brillo));
            g.fillOval(x, y, 2 + i % 2, 2 + i % 2);
        }
    }

    private void luna(Graphics2D g, float x, float y, float radio) {
        g.setPaint(new RadialGradientPaint(x, y, radio * 2.6f, new float[] { 0f, 0.38f, 1f },
                new Color[] { new Color(255, 244, 205), new Color(255, 232, 180, 80),
                    new Color(255, 232, 180, 0) }));
        g.fillOval((int) (x - radio * 2.6f), (int) (y - radio * 2.6f), (int) (radio * 5.2f),
                (int) (radio * 5.2f));
        g.setColor(new Color(255, 246, 214));
        g.fillOval((int) (x - radio), (int) (y - radio), (int) (radio * 2), (int) (radio * 2));
    }

    private void montanas(Graphics2D g, int ancho, int alto, double base, Color color, int semilla) {
        Random azar = new Random(semilla);
        Polygon sierra = new Polygon();
        sierra.addPoint(0, alto);
        int picos = 12;
        for (int i = 0; i <= picos; i++) {
            double altura = base - (i % 2 == 0 ? 0 : 0.08 + azar.nextDouble() * 0.12);
            sierra.addPoint(ancho * i / picos, (int) (alto * altura));
        }
        sierra.addPoint(ancho, alto);
        g.setColor(color);
        g.fillPolygon(sierra);
    }
}
