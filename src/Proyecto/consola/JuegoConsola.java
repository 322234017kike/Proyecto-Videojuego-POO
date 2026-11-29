package Proyecto.consola;

import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import Proyecto.datos.GestorPartida;
import Proyecto.modelo.Bando;
import Proyecto.modelo.Posicion;
import Proyecto.servicio.ReglaException;
import Proyecto.servicio.ServicioJuego;

/** Ciclo del juego: lee comandos y los entrega al servicio. */
public class JuegoConsola {
    private final GestorPartida gestor;
    private final VistaConsola vista = new VistaConsola();
    private final Scanner entrada;
    private ServicioJuego juego;

    public JuegoConsola(GestorPartida gestor, Scanner entrada) {
        this.gestor = gestor;
        this.entrada = entrada;
    }

    public void iniciar() throws IOException {
        juego = new ServicioJuego(gestor.nueva());
        System.out.println("=== IMPERIOS ===");
        System.out.println(vista.ayuda());
        mostrar();
        while (true) {
            System.out.print(juego.getPartida().getBandoActual() + "> ");
            if (!entrada.hasNextLine()) {
                return;
            }
            String[] palabras = entrada.nextLine().strip().split("\\s+");
            String comando = palabras[0].toLowerCase(Locale.ROOT);
            if (comando.equals("salir")) {
                return;
            }
            try {
                ejecutar(comando, palabras);
            } catch (ReglaException e) {
                System.out.println("No se puede: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("ID, X e Y deben ser numeros enteros");
            } catch (IOException e) {
                System.out.println("Error de archivo: " + e.getMessage());
            }
        }
    }

    private void ejecutar(String comando, String[] p) throws ReglaException, IOException {
        switch (comando) {
            case "" -> {
            }
            case "mover" -> {
                exigirArgumentos(p, 3);
                anunciar(juego.mover(entero(p[1]), new Posicion(entero(p[2]), entero(p[3]))));
            }
            case "atacar" -> {
                exigirArgumentos(p, 3);
                anunciar(juego.atacar(entero(p[1]), new Posicion(entero(p[2]), entero(p[3]))));
            }
            case "entrenar" -> {
                exigirArgumentos(p, 1);
                anunciar(juego.entrenar(gestor.getTipos().get(p[1].toUpperCase(Locale.ROOT))));
            }
            case "fin" -> anunciar(juego.terminarTurno());
            case "tipos" -> System.out.println(vista.tipos(gestor.getTipos().values()));
            case "ayuda" -> System.out.println(vista.ayuda());
            case "guardar" -> {
                exigirArgumentos(p, 1);
                gestor.guardar(juego.getPartida(), p[1]);
                System.out.println("Partida guardada como " + p[1]);
            }
            case "cargar" -> {
                exigirArgumentos(p, 1);
                juego = new ServicioJuego(gestor.cargar(p[1]));
                mostrar();
            }
            case "partidas" -> {
                List<String> nombres = gestor.listarGuardadas();
                System.out.println(nombres.isEmpty() ? "No hay partidas guardadas"
                        : "Partidas guardadas: " + String.join(", ", nombres));
            }
            case "nueva" -> {
                juego = new ServicioJuego(gestor.nueva());
                mostrar();
            }
            default -> System.out.println("Comando desconocido. Escribe ayuda");
        }
    }

    /** Escribe el resultado en pantalla y en el historial. */
    private void anunciar(String evento) throws IOException {
        mostrar();
        System.out.println(evento);
        gestor.registrar("Turno " + juego.getPartida().getTurno() + " | " + evento);
        Bando ganador = juego.getPartida().getGanador();
        if (ganador != null) {
            String mensaje = "Victoria del reino " + ganador;
            System.out.println("*** " + mensaje + " *** (escribe nueva o salir)");
            gestor.registrar(mensaje);
        }
    }

    private void mostrar() {
        System.out.println(vista.dibujar(juego.getPartida()));
        System.out.println(vista.resumen(juego.getPartida()));
    }

    private static void exigirArgumentos(String[] palabras, int cantidad) throws ReglaException {
        if (palabras.length != cantidad + 1) {
            throw new ReglaException("Ese comando necesita " + cantidad + " dato(s). Escribe ayuda");
        }
    }

    private static int entero(String texto) {
        return Integer.parseInt(texto);
    }
}
