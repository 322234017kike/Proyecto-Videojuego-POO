package Proyecto.interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JViewport;
import javax.swing.Scrollable;
import javax.swing.border.TitledBorder;

import Proyecto.modelo.Bando;
import Proyecto.modelo.Partida;
import Proyecto.modelo.TipoUnidad;

/** Columna derecha: turno, oro, detalle, botones e historial. */
public class PanelInformacion extends JPanel implements Scrollable {
    private static final long serialVersionUID = 1L;
    private static final int ANCHO = 440;
    private static final int LETRA_TURNO = 30;
    private static final int LETRA_ORO = 24;
    private static final int LETRA = 18;

    /** Ordenes que el jugador da con los botones. */
    public interface Acciones {
        void entrenar(TipoUnidad tipo);

        void terminarTurno();

        void guardar();
    }

    private final JLabel turno = new JLabel();
    private final JLabel oro = new JLabel();
    private final JTextArea detalle = areaDeTexto(5);
    private final JTextArea registro = areaDeTexto(4);
    private final transient Map<JButton, TipoUnidad> entrenamientos = new LinkedHashMap<>();
    private final JButton finTurno = new BotonMedieval("Terminar turno", LETRA + 3);

    public PanelInformacion(Iterable<TipoUnidad> tipos, Acciones acciones) {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setPreferredSize(new Dimension(ANCHO, 640));

        turno.setFont(Estilo.letra(Font.BOLD, LETRA_TURNO));
        oro.setFont(Estilo.letra(Font.BOLD, LETRA_ORO));
        oro.setForeground(Estilo.TINTA);
        oro.setIcon(new Moneda(LETRA_ORO + 4));
        oro.setIconTextGap(10);

        JPanel arriba = new JPanel(new BorderLayout(0, 10));
        arriba.setOpaque(false);
        JPanel marcador = new JPanel(new GridLayout(0, 1, 0, 4));
        marcador.setOpaque(false);
        marcador.add(turno);
        marcador.add(oro);
        arriba.add(marcador, BorderLayout.NORTH);
        arriba.add(conTitulo(new JScrollPane(detalle), "Selección"), BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        botones.setOpaque(false);
        for (TipoUnidad tipo : tipos) {
            JButton boton = new BotonMedieval("Entrenar " + tipo.nombre() + " (" + tipo.costo() + " oro)",
                    LETRA);
            boton.setToolTipText("Vida " + tipo.vidaMaxima() + ", poder "
                    + (tipo.ataque() + tipo.arma().dano()) + ", defensa " + tipo.defensa()
                    + ", movimiento " + tipo.movimiento() + ", alcance " + tipo.alcance());
            boton.addActionListener(_ -> acciones.entrenar(tipo));
            entrenamientos.put(boton, tipo);
            botones.add(boton);
        }
        finTurno.addActionListener(_ -> acciones.terminarTurno());
        botones.add(finTurno);

        botones.add(boton("Guardar", acciones::guardar));
        arriba.add(botones, BorderLayout.SOUTH);

        add(arriba, BorderLayout.NORTH);
        add(conTitulo(new JScrollPane(registro), "Historial"), BorderLayout.CENTER);
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        Estilo.pergamino(g2, getWidth(), getHeight());
        g2.dispose();
    }

    @Override
    public Dimension getPreferredScrollableViewportSize() {
        return getPreferredSize();
    }

    @Override
    public int getScrollableUnitIncrement(Rectangle visible, int orientacion, int direccion) {
        return LETRA;
    }

    @Override
    public int getScrollableBlockIncrement(Rectangle visible, int orientacion, int direccion) {
        return visible.height;
    }

    /** El ancho se adapta para que la barra de desplazamiento no tape nada. */
    @Override
    public boolean getScrollableTracksViewportWidth() {
        return true;
    }

    /** Llena el alto disponible; si es menor del necesario, se desplaza. */
    @Override
    public boolean getScrollableTracksViewportHeight() {
        return getParent() instanceof JViewport vista && vista.getHeight() > getPreferredSize().height;
    }

    /** Actualiza el marcador y activa solo los botones que se pueden usar. */
    public void actualizar(Partida partida) {
        Bando bando = partida.getBandoActual();
        int disponible = partida.getJugador(bando).getOro();
        boolean abierta = partida.getGanador() == null;
        turno.setText("Turno " + partida.getTurno() + ": reino " + bando);
        turno.setForeground(bando == Bando.AZUL ? TableroPanel.AZUL : TableroPanel.ROJO);
        oro.setText("Oro: " + disponible);
        entrenamientos.forEach((boton, tipo) -> boton.setEnabled(abierta && disponible >= tipo.costo()));
        finTurno.setEnabled(abierta);
    }

    public void mostrarDetalle(String texto) {
        detalle.setText(texto);
        detalle.setCaretPosition(0);
    }

    public void anotar(String mensaje) {
        registro.append(mensaje + "\n");
        registro.setCaretPosition(registro.getDocument().getLength());
    }

    private static JButton boton(String texto, Runnable accion) {
        JButton boton = new BotonMedieval(texto, LETRA);
        boton.addActionListener(_ -> accion.run());
        return boton;
    }

    private static JTextArea areaDeTexto(int filas) {
        JTextArea area = new JTextArea(filas, 20);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(Estilo.letra(Font.PLAIN, LETRA));
        area.setForeground(Estilo.TINTA);
        // Transparente para que se vea el pergamino.
        area.setOpaque(false);
        area.setMargin(new Insets(4, 6, 4, 6));
        return area;
    }

    private static JScrollPane conTitulo(JScrollPane panel, String titulo) {
        TitledBorder borde = BorderFactory.createTitledBorder(titulo);
        borde.setTitleFont(Estilo.letra(Font.BOLD, LETRA + 1));
        borde.setTitleColor(Estilo.MADERA_OSCURA);
        borde.setBorder(BorderFactory.createLineBorder(Estilo.MADERA, 2, true));
        panel.setBorder(borde);
        panel.setOpaque(false);
        panel.getViewport().setOpaque(false);
        // Con fondo transparente hay que redibujar todo al desplazar el texto.
        panel.getViewport().setScrollMode(JViewport.SIMPLE_SCROLL_MODE);
        return panel;
    }
}
