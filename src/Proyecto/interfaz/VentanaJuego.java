package Proyecto.interfaz;

import java.awt.BorderLayout;
import java.io.IOException;
import java.util.List;

import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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

        estado.setBorder(new EmptyBorder(4, 8, 4, 8));
        add(tablero, BorderLayout.CENTER);
        add(panel, BorderLayout.EAST);
        add(estado, BorderLayout.SOUTH);
        setDefaultCloseOperation(WindowConstants.DISPOSE_ON_CLOSE);
        refrescar();
        anunciarInicio();
        pack();
        setMinimumSize(getSize());
        setLocationRelativeTo(null);
    }

    /** Clic izquierdo: ataca, mueve o selecciona segun lo que haya en la casilla. */
    void elegir(Posicion p) {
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
    public void nuevaPartida() {
        if (confirmar("¿Empezar una partida nueva? Se pierde lo que no hayas guardado.")) {
            reemplazar(null);
        }
    }

    @Override
    public void cargar() {
        try {
            List<String> nombres = gestor.listarGuardadas();
            if (nombres.isEmpty()) {
                estado.setText("Todavía no hay una partida guardada");
                return;
            }
            Object elegida = JOptionPane.showInputDialog(this,
                    "Elige la partida. Se pierde lo que no hayas guardado.", "Cargar partida",
                    JOptionPane.PLAIN_MESSAGE, null, nombres.toArray(), nombres.get(0));
            if (elegida != null) {
                reemplazar((String) elegida);
            }
        } catch (IOException e) {
            errorDeArchivo(e);
        }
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

    /** Sustituye la partida actual por la guardada con ese nombre; con null, por una nueva. */
    void reemplazar(String nombre) {
        boolean guardada = nombre != null;
        try {
            juego = new ServicioJuego(guardada ? gestor.cargar(nombre) : gestor.nueva());
            seleccion = null;
            panel.limpiarRegistro();
            estado.setText(guardada ? "Partida cargada: " + nombre : AYUDA);
            refrescar();
            if (!guardada) {
                anunciarInicio();
            }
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
        estado.setText(mensaje);
        panel.anotar(mensaje);
        JOptionPane.showMessageDialog(this, mensaje, "Fin de la partida", JOptionPane.INFORMATION_MESSAGE);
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
