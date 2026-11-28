package Proyecto;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Scanner;

import Proyecto.consola.JuegoConsola;
import Proyecto.datos.GestorPartida;

/** Punto de entrada. Ejecutar desde la carpeta del proyecto (ProyectoPOO). */
public class Main {

    public static void main(String[] args) {
        Path datos = Path.of(args.length > 0 ? args[0] : "datos");
        try (Scanner entrada = new Scanner(System.in)) {
            new JuegoConsola(new GestorPartida(datos), entrada).iniciar();
        } catch (IOException e) {
            System.err.println("No se pudieron leer los datos en " + datos.toAbsolutePath());
            System.err.println(e);
        }
    }
}
