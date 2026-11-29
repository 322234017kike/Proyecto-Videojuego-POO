package Proyecto.datos;

import java.io.IOException;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Clase generica que carga objetos de cualquier tipo desde un .txt
 * y los guarda en un diccionario por clave.
 */
public class Repositorio<T> {
    private final Path ruta;
    private final Function<String[], T> lector;
    private final Function<T, String> clave;

    public Repositorio(Path ruta, Function<String[], T> lector, Function<T, String> clave) {
        this.ruta = ruta;
        this.lector = lector;
        this.clave = clave;
    }

    public Map<String, T> cargar() throws IOException {
        Map<String, T> elementos = new LinkedHashMap<>();
        for (String linea : ArchivoTxt.leer(ruta)) {
            T elemento;
            try {
                elemento = lector.apply(ArchivoTxt.campos(linea));
            } catch (RuntimeException e) {
                throw new IOException("Linea incorrecta en " + ruta + ": " + linea + "\n"
                        + ArchivoTxt.motivo(e), e);
            }
            if (elementos.put(clave.apply(elemento), elemento) != null) {
                throw new IOException("Clave repetida en " + ruta + ": " + linea);
            }
        }
        return elementos;
    }
}
