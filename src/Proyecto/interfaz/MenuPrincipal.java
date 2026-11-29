package Proyecto.interfaz;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.io.IOException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;

import Proyecto.datos.GestorPartida;
import Proyecto.modelo.Partida;

/** Primera ventana: nueva partida, cargar partida o salir. */
public class MenuPrincipal extends JFrame {
    private static final long serialVersionUID = 1L;

    private final transient GestorPartida gestor;
    private final JButton cargar = boton("CARGAR PARTIDA", this::mostrarGuardadas);

    public MenuPrincipal(GestorPartida gestor) {
        super("Imperios");
        this.gestor = gestor;

        JLabel titulo = new JLabel("IMPERIOS", SwingConstants.CENTER);
        titulo.setFont(titulo.getFont().deriveFont(Font.BOLD, 40f));

        JPanel opciones = new JPanel(new GridLayout(0, 1, 0, 12));
        opciones.setBorder(BorderFactory.createEmptyBorder(30, 60, 40, 60));
        opciones.add(titulo);
        opciones.add(boton("NUEVA PARTIDA", this::nuevaPartida));
        opciones.add(cargar);
        opciones.add(boton("SALIR", () -> System.exit(0)));
        add(opciones);

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        pack();
        setSize(new Dimension(Math.max(getWidth(), 420), Math.max(getHeight(), 360)));
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private void nuevaPartida() {
        try {
            jugar(gestor.nueva());
        } catch (IOException e) {
            errorDeArchivo(e);
        }
    }

    /** Despliega la lista de partidas debajo del boton. */
    private void mostrarGuardadas() {
        try {
            menuDeGuardadas().show(cargar, 0, cargar.getHeight());
        } catch (IOException e) {
            errorDeArchivo(e);
        }
    }

    /** Menu con una opcion por cada partida guardada. */
    JPopupMenu menuDeGuardadas() throws IOException {
        JPopupMenu menu = new JPopupMenu();
        List<String> nombres = gestor.listarGuardadas();
        for (String nombre : nombres) {
            JMenuItem opcion = new JMenuItem(nombre);
            opcion.addActionListener(_ -> cargarPartida(nombre));
            menu.add(opcion);
        }
        if (nombres.isEmpty()) {
            JMenuItem vacio = new JMenuItem("No hay partidas guardadas");
            vacio.setEnabled(false);
            menu.add(vacio);
        }
        menu.setPopupSize(Math.max(cargar.getWidth(), menu.getPreferredSize().width),
                menu.getPreferredSize().height);
        return menu;
    }

    private void cargarPartida(String nombre) {
        try {
            jugar(gestor.cargar(nombre));
        } catch (IOException e) {
            errorDeArchivo(e);
        }
    }

    /** Abre la ventana del juego y cierra el menu. */
    private void jugar(Partida partida) {
        new VentanaJuego(gestor, partida).setVisible(true);
        dispose();
    }

    private void errorDeArchivo(IOException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error de archivo", JOptionPane.ERROR_MESSAGE);
    }

    private static JButton boton(String texto, Runnable accion) {
        JButton boton = new JButton(texto);
        boton.setFont(boton.getFont().deriveFont(Font.BOLD, 16f));
        boton.addActionListener(_ -> accion.run());
        return boton;
    }
}
