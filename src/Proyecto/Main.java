package Proyecto;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import Proyecto.consola.JuegoConsola;
import Proyecto.datos.GestorPartida;
import Proyecto.interfaz.MenuPrincipal;

/**
 * Punto de entrada. Ejecutar desde la carpeta del proyecto (ProyectoPOO).
 * Abre el menu principal; con el argumento --consola se juega en texto.
 */
public class Main {
    private static final String OPCION_CONSOLA = "--consola";

    public static void main(String[] args) {
        boolean consola = false;
        Path datos = Path.of("datos");
        for (String argumento : args) {
            if (argumento.equals(OPCION_CONSOLA)) {
                consola = true;
            } else {
                datos = Path.of(argumento);
            }
        }
        if (consola) {
            iniciarConsola(datos);
        } else {
            Path carpeta = datos;
            SwingUtilities.invokeLater(() -> iniciarVentana(carpeta));
        }
    }

    private static void iniciarConsola(Path datos) {
        try (Scanner entrada = new Scanner(System.in)) {
            new JuegoConsola(new GestorPartida(datos), entrada).iniciar();
        } catch (IOException e) {
            System.err.println(mensajeDeError(datos, e));
        }
    }

    private static void iniciarVentana(Path datos) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (ReflectiveOperationException | javax.swing.UnsupportedLookAndFeelException e) {
            // Si falla, Swing usa su apariencia por defecto.
            System.err.println("No se pudo usar la apariencia del sistema: " + e.getMessage());
        }
        try {
            new MenuPrincipal(new GestorPartida(datos)).setVisible(true);
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, mensajeDeError(datos, e), "Imperios",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private static String mensajeDeError(Path datos, IOException e) {
        return "No se pudieron leer los datos en " + datos.toAbsolutePath() + "\n" + e.getMessage();
    }
}
