package Proyecto.interfaz;

import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.io.IOException;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JMenuItem;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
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

        // El titulo lo dibuja el fondo; las opciones van debajo, centradas.
        JPanel opciones = new JPanel(new GridLayout(0, 1, 0, 18));
        opciones.setOpaque(false);
        opciones.setPreferredSize(new Dimension(360, 230));
        opciones.add(boton("NUEVA PARTIDA", this::nuevaPartida));
        opciones.add(cargar);
        opciones.add(boton("SALIR", () -> System.exit(0)));
        FondoMenu fondo = new FondoMenu(new GridBagLayout());
        GridBagConstraints centro = new GridBagConstraints();
        centro.insets = new Insets(120, 0, 0, 0);
        fondo.add(opciones, centro);
        setContentPane(fondo);

        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        setSize(1000, 700);
        setMinimumSize(new Dimension(760, 560));
        setLocationRelativeTo(null);
        setExtendedState(MAXIMIZED_BOTH);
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
        menu.setBackground(Estilo.PERGAMINO);
        menu.setBorder(BorderFactory.createLineBorder(Estilo.MADERA_OSCURA, 3));
        List<String> nombres = gestor.listarGuardadas();
        for (String nombre : nombres) {
            JMenuItem opcion = opcionDeMenu(nombre);
            opcion.addActionListener(_ -> cargarPartida(nombre));
            menu.add(opcion);
        }
        if (nombres.isEmpty()) {
            JMenuItem vacio = opcionDeMenu("No hay partidas guardadas");
            vacio.setEnabled(false);
            menu.add(vacio);
        }
        menu.setPopupSize(Math.max(cargar.getWidth(), menu.getPreferredSize().width),
                menu.getPreferredSize().height);
        return menu;
    }

    private static JMenuItem opcionDeMenu(String texto) {
        JMenuItem opcion = new JMenuItem(texto);
        opcion.setFont(Estilo.letra(Font.BOLD, 18));
        opcion.setForeground(Estilo.TINTA);
        opcion.setBackground(Estilo.PERGAMINO);
        return opcion;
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
        JButton boton = new BotonMedieval(texto, 22);
        boton.addActionListener(_ -> accion.run());
        return boton;
    }
}
