package Proyecto.interfaz;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Insets;

import javax.swing.JButton;

/** Boton con forma de tabla de madera que se ilumina al pasar el raton. */
public class BotonMedieval extends JButton {
    private static final long serialVersionUID = 1L;

    public BotonMedieval(String texto, int tamanoLetra) {
        super(texto);
        setFont(Estilo.letra(Font.BOLD, tamanoLetra));
        setMargin(new Insets(10, 16, 10, 16));
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    /** Se dibuja entero aqui, en lugar de usar la apariencia del sistema. */
    @Override
    protected void paintComponent(Graphics graficos) {
        Graphics2D g = (Graphics2D) graficos.create();
        Estilo.suavizar(g);
        boolean activo = isEnabled();
        boolean encima = activo && getModel().isRollover();
        int hundido = activo && getModel().isPressed() ? 2 : 0;
        int ancho = getWidth() - 4;
        int alto = getHeight() - 5;

        g.setColor(new Color(0, 0, 0, 60));
        g.fillRoundRect(3, 4, ancho, alto, 16, 16);

        Color claro = !activo ? new Color(170, 154, 130)
                : encima ? Estilo.MADERA_CLARA.brighter() : Estilo.MADERA_CLARA;
        Color oscuro = !activo ? new Color(138, 124, 106)
                : encima ? Estilo.MADERA : Estilo.MADERA_OSCURA;
        Estilo.madera(g, 1 + hundido, 1 + hundido, ancho, alto, 16, claro, oscuro);

        g.setStroke(new BasicStroke(encima ? 3f : 2f));
        g.setColor(!activo ? new Color(120, 108, 92) : encima ? new Color(255, 224, 130) : Estilo.ORO);
        g.drawRoundRect(2 + hundido, 2 + hundido, ancho - 2, alto - 2, 14, 14);

        g.setFont(getFont());
        FontMetrics medidas = g.getFontMetrics();
        int x = (getWidth() - medidas.stringWidth(getText())) / 2 + hundido;
        int y = (getHeight() + medidas.getAscent() - medidas.getDescent()) / 2 - 1 + hundido;
        g.setColor(new Color(0, 0, 0, activo ? 150 : 40));
        g.drawString(getText(), x + 1, y + 2);
        g.setColor(activo ? Estilo.PERGAMINO : new Color(218, 208, 190));
        g.drawString(getText(), x, y);
        g.dispose();
    }
}
