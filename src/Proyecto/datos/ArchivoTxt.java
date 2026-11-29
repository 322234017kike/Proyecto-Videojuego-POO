package Proyecto.datos;

import java.io.IOException;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.Arrays;
import java.util.List;

/** Operaciones basicas sobre los archivos de texto. */
public final class ArchivoTxt {
    public static final String SEPARADOR = "|";
    private static final String BOM = "\uFEFF";

    private ArchivoTxt() {
    }

    /** Lineas utiles: sin vacias ni comentarios (#). */
    public static List<String> leer(Path ruta) throws IOException {
        return contenido(ruta).lines()
                .map(String::strip)
                .filter(linea -> !linea.isEmpty() && !linea.startsWith("#"))
                .toList();
    }

    /**
     * Lee en UTF-8, quitando la marca BOM que agregan algunos editores. Si el
     * archivo no es UTF-8 se interpreta como ANSI de Windows.
     */
    private static String contenido(Path ruta) throws IOException {
        String texto;
        try {
            texto = Files.readString(ruta, StandardCharsets.UTF_8);
        } catch (CharacterCodingException e) {
            texto = Files.readString(ruta, Charset.forName("windows-1252"));
        }
        return texto.startsWith(BOM) ? texto.substring(BOM.length()) : texto;
    }

    public static void escribir(Path ruta, List<String> lineas) throws IOException {
        Files.write(ruta, lineas, StandardCharsets.UTF_8);
    }

    public static void agregar(Path ruta, String linea) throws IOException {
        Files.writeString(ruta, linea + System.lineSeparator(), StandardCharsets.UTF_8,
                StandardOpenOption.CREATE, StandardOpenOption.APPEND);
    }

    /** Separa una linea en campos; ignora espacios y tabuladores usados para alinear. */
    public static String[] campos(String linea) {
        return Arrays.stream(linea.split("\\" + SEPARADOR, -1))
                .map(String::strip)
                .toArray(String[]::new);
    }

    /** Explica por que no se pudo interpretar una linea. */
    static String motivo(RuntimeException e) {
        if (e instanceof IndexOutOfBoundsException) {
            return "Faltan campos en la linea";
        }
        if (e instanceof NumberFormatException) {
            return "Se esperaba un numero entero. " + e.getMessage();
        }
        return e.getMessage();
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
