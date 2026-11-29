package Proyecto.interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.border.TitledBorder;

import Proyecto.modelo.Bando;
import Proyecto.modelo.Partida;
import Proyecto.modelo.TipoUnidad;

/** Columna derecha: turno, oro, detalle, botones e historial. */
public class PanelInformacion extends JPanel {
    private static final long serialVersionUID = 1L;
    private static final int ANCHO = 440;
    private static final float LETRA_TURNO = 30f;
    private static final float LETRA_ORO = 24f;
    private static final float LETRA = 18f;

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
    private final JButton finTurno = new JButton("Terminar turno");

    public PanelInformacion(Iterable<TipoUnidad> tipos, Acciones acciones) {
        super(new BorderLayout(0, 12));
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        setPreferredSize(new Dimension(ANCHO, 640));

        turno.setFont(turno.getFont().deriveFont(Font.BOLD, LETRA_TURNO));
        oro.setFont(oro.getFont().deriveFont(LETRA_ORO));

        JPanel arriba = new JPanel(new BorderLayout(0, 10));
        JPanel marcador = new JPanel(new GridLayout(0, 1));
        marcador.add(turno);
        marcador.add(oro);
        arriba.add(marcador, BorderLayout.NORTH);
        arriba.add(conTitulo(new JScrollPane(detalle), "Selección"), BorderLayout.CENTER);

        JPanel botones = new JPanel(new GridLayout(0, 1, 0, 8));
        for (TipoUnidad tipo : tipos) {
            JButton boton = new JButton("Entrenar " + tipo.nombre() + " (" + tipo.costo() + " oro)");
            boton.setToolTipText("Vida " + tipo.vidaMaxima() + ", poder "
                    + (tipo.ataque() + tipo.arma().dano()) + ", defensa " + tipo.defensa()
                    + ", movimiento " + tipo.movimiento() + ", alcance " + tipo.alcance());
            boton.addActionListener(_ -> acciones.entrenar(tipo));
            entrenamientos.put(boton, tipo);
            agrandar(boton);
            botones.add(boton);
        }
        agrandar(finTurno);
        finTurno.setFont(finTurno.getFont().deriveFont(Font.BOLD));
        finTurno.addActionListener(_ -> acciones.terminarTurno());
        botones.add(finTurno);

        botones.add(boton("Guardar", acciones::guardar));
        arriba.add(botones, BorderLayout.SOUTH);

        add(arriba, BorderLayout.NORTH);
        add(conTitulo(new JScrollPane(registro), "Historial"), BorderLayout.CENTER);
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
        JButton boton = new JButton(texto);
        boton.addActionListener(_ -> accion.run());
        agrandar(boton);
        return boton;
    }

    /** Letra grande y un margen que hace el boton mas facil de pulsar. */
    private static void agrandar(JButton boton) {
        boton.setFont(boton.getFont().deriveFont(LETRA));
        boton.setMargin(new Insets(8, 8, 8, 8));
    }

    private static JTextArea areaDeTexto(int filas) {
        JTextArea area = new JTextArea(filas, 20);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        area.setFont(area.getFont().deriveFont(LETRA));
        area.setMargin(new Insets(4, 6, 4, 6));
        return area;
    }

    private static JScrollPane conTitulo(JScrollPane panel, String titulo) {
        TitledBorder borde = BorderFactory.createTitledBorder(titulo);
        borde.setTitleFont(new JLabel().getFont().deriveFont(Font.BOLD, LETRA));
        panel.setBorder(borde);
        return panel;
    }
}
