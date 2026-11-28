package Proyecto.datos;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.List;

/** Operaciones basicas sobre los archivos de texto. */
public final class ArchivoTxt {
    public static final String SEPARADOR = "|";

    private ArchivoTxt() {
    }

    /** Lineas utiles: sin vacias ni comentarios (#). */
    public static List<String> leer(Path ruta) throws IOException {
        return Files.readAllLines(ruta, StandardCharsets.UTF_8).stream()
                .map(String::strip)
                .filter(linea -> !linea.isEmpty() && !linea.startsWith("#"))
                .toList();
    }

    public static void escribir(Path ruta, List<String> lineas) throws IOException {
        Files.write(ruta, lineas, StandardCharsets.UTF_8);
    }

    public static void agregar(Path ruta, String linea) throws IOException {
        Files.writeString(ruta, linea + System.lineSeparator(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    public static String[] campos(String linea) {
        return linea.split("\\" + SEPARADOR, -1);
    }

    public static String unir(Object... campos) {
        StringBuilder linea = new StringBuilder();
        for (Object campo : campos) {
            if (!linea.isEmpty()) {
                linea.append(SEPARADOR);
            }
            linea.append(campo);
        }
        return linea.toString();
    }
}
