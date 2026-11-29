package Proyecto.interfaz;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GraphicsEnvironment;
import java.awt.Font;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JScrollPane;
import javax.swing.ScrollPaneConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;

import Proyecto.datos.GestorPartida;
import Proyecto.modelo.Atacable;
import Proyecto.modelo.Bando;
import Proyecto.modelo.Partida;
import Proyecto.modelo.Posicion;
import Proyecto.modelo.TipoUnidad;
import Proyecto.modelo.Unidad;
import Proyecto.servicio.ReglaException;
import Proyecto.servicio.ServicioJuego;

/** Ventana principal: convierte clics y botones en jugadas. */
public class VentanaJuego extends JFrame implements PanelInformacion.Acciones {
    private static final long serialVersionUID = 1L;
    private static final int ANCHO_MINIMO = 900;
    private static final int ALTO_MINIMO = 560;
    private static final String AYUDA = "Clic en una unidad para elegirla. Casillas claras: mover. "
            + "Marco rojo: atacar. Clic derecho: cancelar.";

    private final transient GestorPartida gestor;
    private final TableroPanel tablero;
    private final PanelInformacion panel;
    private final JLabel estado = new JLabel(AYUDA);
    private transient ServicioJuego juego;
    /** Casilla elegida, o null. */
    private transient Posicion seleccion;

    /** Abre el tablero con una partida nueva o cargada desde el menu. */
    public VentanaJuego(GestorPartida gestor, Partida partida) {
        super("Imperios");
        this.gestor = gestor;
        this.juego = new ServicioJuego(partida);
        this.tablero = new TableroPanel(this::elegir, this::cancelar);
        this.panel = new PanelInformacion(gestor.getTipos().values(), this);

        estado.setBorder(new EmptyBorder(8, 14, 8, 14));
        estado.setFont(Estilo.letra(Font.BOLD, 16));
        estado.setOpaque(true);
        estado.setBackground(Estilo.MADERA_OSCURA);
        estado.setForeground(Estilo.PERGAMINO);
        add(tablero, BorderLayout.CENTER);
        // Si la pantalla es baja, el panel se desplaza en lugar de cortarse.
        JScrollPane lateral = new JScrollPane(panel, ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED,
                ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        lateral.setBorder(null);
        lateral.getVerticalScrollBar().setUnitIncrement(20);
        add(lateral, BorderLayout.EAST);
        add(estado, BorderLayout.SOUTH);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        // Al cerrar el tablero se regresa al menu; salir del programa se hace desde ahi.
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                new MenuPrincipal(gestor).setVisible(true);
            }
        });
        refrescar();
        anunciarInicio();
        pack();
        ajustarA(GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds().getSize());
        setLocationRelativeTo(null);
        // Abre ocupando toda la pantalla; al restaurar vuelve al tamano calculado arriba.
        setExtendedState(MAXIMIZED_BOTH);
    }

    /** Evita que el tamano inicial o el minimo superen el espacio disponible. */
    void ajustarA(Dimension disponible) {
        setSize(Math.min(getWidth(), disponible.width), Math.min(getHeight(), disponible.height));
        setMinimumSize(new Dimension(Math.min(ANCHO_MINIMO, disponible.width),
                Math.min(ALTO_MINIMO, disponible.height)));
    }

    /** Clic izquierdo: ataca, mueve o selecciona segun lo que haya en la casilla. */
    void elegir(Posicion p) {
        if (juego.getPartida().getGanador() != null) {
            // Un doble clic en el golpe final no debe saltarse el cartel.
            if (tablero.victoriaVista()) {
                volverAlMenu();
            }
            return;
        }
        Unidad elegida = unidadElegida();
        if (elegida != null && juego.objetivosPosibles(elegida.getId()).contains(p)) {
            jugar(() -> juego.atacar(elegida.getId(), p), elegida.getPosicion());
        } else if (elegida != null && juego.destinosPosibles(elegida.getId()).contains(p)) {
            // La seleccion sigue a la unidad para que pueda atacar despues.
            jugar(() -> juego.mover(elegida.getId(), p), p);
        } else {
            seleccion = juego.getPartida().objetivoEn(p) == null ? null : p;
            estado.setText(AYUDA);
            refrescar();
        }
    }

    /** Cierra el tablero y muestra otra vez el menu principal. */
    private void volverAlMenu() {
        new MenuPrincipal(gestor).setVisible(true);
        dispose();
    }

    void cancelar() {
        seleccion = null;
        estado.setText(AYUDA);
        refrescar();
    }

    @Override
    public void entrenar(TipoUnidad tipo) {
        jugar(() -> juego.entrenar(tipo), null);
    }

    @Override
    public void terminarTurno() {
        jugar(juego::terminarTurno, null);
    }

    @Override
    public void guardar() {
        String nombre = DialogoNombre.pedir(this);
        if (nombre != null && (!gestor.existe(nombre)
                || confirmar("Ya existe la partida " + nombre + ". ¿Reemplazarla?"))) {
            guardarComo(nombre);
        }
    }

    void guardarComo(String nombre) {
        try {
            gestor.guardar(juego.getPartida(), nombre);
            estado.setText("Partida guardada como " + nombre);
        } catch (IOException e) {
            errorDeArchivo(e);
        }
    }

    /** Avisa que reino salio sorteado para empezar. */
    private void anunciarInicio() {
        Partida partida = juego.getPartida();
        // Una partida cargada puede ir ya avanzada.
        String mensaje = (partida.getTurno() == 1 && partida.getBandoActual() == partida.getPrimerBando()
                ? "Empieza el reino " : "Juega el reino ") + partida.getBandoActual();
        panel.anotar(mensaje);
        estado.setText(mensaje + ". " + AYUDA);
    }

    Partida getPartida() {
        return juego.getPartida();
    }

    /** Una orden al servicio que puede ser rechazada por las reglas. */
    private interface Jugada {
        String ejecutar() throws ReglaException;
    }

    private void jugar(Jugada jugada, Posicion nuevaSeleccion) {
        String evento;
        try {
            evento = jugada.ejecutar();
        } catch (ReglaException e) {
            estado.setText("No se puede: " + e.getMessage());
            return;
        }
        seleccion = nuevaSeleccion;
        estado.setText(evento);
        panel.anotar(evento);
        refrescar();
        Bando ganador = juego.getPartida().getGanador();
        try {
            gestor.registrar("Turno " + juego.getPartida().getTurno() + " | " + evento);
            if (ganador != null) {
                gestor.registrar("Victoria del reino " + ganador);
            }
        } catch (IOException e) {
            errorDeArchivo(e);
        }
        if (ganador != null) {
            anunciarVictoria(ganador);
        }
    }

    private void anunciarVictoria(Bando ganador) {
        String mensaje = "Victoria del reino " + ganador;
        // El tablero muestra la pantalla de victoria.
        estado.setText(mensaje + ". Haz clic en el tablero para volver al menú.");
        panel.anotar(mensaje);
    }

    /** Unidad propia seleccionada, o null. */
    private Unidad unidadElegida() {
        if (seleccion != null && juego.getPartida().objetivoEn(seleccion) instanceof Unidad u
                && u.getBando() == juego.getPartida().getBandoActual()) {
            return u;
        }
        return null;
    }

    private void refrescar() {
        Unidad elegida = unidadElegida();
        List<Posicion> destinos = elegida == null ? List.of() : juego.destinosPosibles(elegida.getId());
        List<Posicion> objetivos = elegida == null ? List.of() : juego.objetivosPosibles(elegida.getId());
        tablero.mostrar(juego.getPartida(), seleccion, destinos, objetivos);
        panel.actualizar(juego.getPartida());
        panel.mostrarDetalle(describirSeleccion());
    }

    private String describirSeleccion() {
        Atacable objetivo = seleccion == null ? null : juego.getPartida().objetivoEn(seleccion);
        if (objetivo == null) {
            return "Nada seleccionado";
        }
        String texto = objetivo.getDescripcion() + "\nCasilla " + objetivo.getPosicion()
                + "\nVida " + objetivo.getVida() + ", defensa " + objetivo.getDefensa();
        if (objetivo instanceof Unidad u) {
            texto += "\nPoder " + u.getPoder() + " (" + u.getTipo().arma().nombre() + ")"
                    + "\nMovimiento " + u.getTipo().movimiento() + ", alcance " + u.getTipo().alcance();
        }
        return texto;
    }

    private boolean confirmar(String pregunta) {
        return JOptionPane.showConfirmDialog(this, pregunta, "Imperios",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    private void errorDeArchivo(IOException e) {
        JOptionPane.showMessageDialog(this, e.getMessage(), "Error de archivo", JOptionPane.ERROR_MESSAGE);
    }
}
