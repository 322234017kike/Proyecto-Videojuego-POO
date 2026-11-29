package Proyecto.web;

import java.awt.Font;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

import Proyecto.Main;

/**
 * Punto de entrada de la version web. En el navegador solo se puede escribir en
 * /files, asi que copia ahi los datos que vienen dentro del .jar y abre el juego.
 * Las partidas guardadas permanecen en el navegador de cada jugador.
 */
public class MainWeb {
    private static final String[] DATOS = { "escenario.txt", "mapa.txt", "unidades.txt" };

    public static void main(String[] args) throws IOException {
        // Botones de los dialogos en espanol, sin depender del navegador.
        Locale.setDefault(Locale.forLanguageTag("es-MX"));
        // En el navegador no hay letras del sistema; buscarlas retrasa el arranque.
        System.setProperty("imperios.fuente", Font.SERIF);
        // Se puede indicar otra carpeta, por ejemplo para probar fuera del navegador.
        Path carpeta = Path.of(args.length > 0 ? args[0] : "/files/imperios");
        Files.createDirectories(carpeta);
        for (String archivo : DATOS) {
            try (InputStream origen = MainWeb.class.getResourceAsStream("/datos/" + archivo)) {
                if (origen == null) {
                    throw new IOException("Falta en el .jar el archivo " + archivo);
                }
                // Se reemplazan siempre para recibir los cambios de cada publicacion.
                Files.copy(origen, carpeta.resolve(archivo), StandardCopyOption.REPLACE_EXISTING);
            }
        }
        Main.main(new String[] { carpeta.toString() });
    }
}
