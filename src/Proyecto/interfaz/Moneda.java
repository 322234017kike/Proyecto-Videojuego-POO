package Proyecto.interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;

import javax.swing.Icon;

/** Icono de una moneda de oro. */
record Moneda(int lado) implements Icon {
    @Override
    public void paintIcon(Component c, Graphics graficos, int x, int y) {
        Graphics2D g = (Graphics2D) graficos.create();
        Estilo.suavizar(g);
        g.setColor(new Color(150, 105, 20));
        g.fillOval(x, y, lado, lado);
        g.setColor(Estilo.ORO);
        g.fillOval(x + 2, y + 1, lado - 4, lado - 4);
        g.setStroke(new BasicStroke(1.5f));
        g.setColor(new Color(255, 232, 150));
        g.drawOval(x + 5, y + 4, lado - 10, lado - 10);
        Dibujos.texto(g, "$", x + lado / 2.0, y + lado / 2.0 - 1, Estilo.letra(Font.BOLD, lado / 2),
                new Color(255, 246, 200));
        g.dispose();
    }

    @Override
    public int getIconWidth() {
        return lado;
    }

    @Override
    public int getIconHeight() {
        return lado;
    }
}
