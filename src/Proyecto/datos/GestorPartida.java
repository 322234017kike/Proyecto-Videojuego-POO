package Proyecto.datos;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Stream;

import Proyecto.modelo.Arma;
import Proyecto.modelo.Bando;
import Proyecto.modelo.Castillo;
import Proyecto.modelo.Edificio;
import Proyecto.modelo.Jugador;
import Proyecto.modelo.Mapa;
import Proyecto.modelo.Mina;
import Proyecto.modelo.Partida;
import Proyecto.modelo.Posicion;
import Proyecto.modelo.TipoUnidad;
import Proyecto.modelo.Unidad;

/** Carga y guarda las partidas en la carpeta de datos. */
public class GestorPartida {
    public static final int LARGO_MAXIMO = 30;
    private static final String EXTENSION = ".txt";
    /** Solo letras; Windows ademas reserva algunos nombres de archivo. */
    private static final Pattern NOMBRE = Pattern.compile("\\p{L}{1," + LARGO_MAXIMO + "}");
    private static final Set<String> RESERVADOS = Set.of("CON", "PRN", "AUX", "NUL");

    private final Path carpeta;
    private final Map<String, TipoUnidad> tipos;
    private final Random azar = new Random();

    public GestorPartida(Path carpeta) throws IOException {
        this.carpeta = carpeta;
        this.tipos = new Repositorio<>(carpeta.resolve("unidades.txt"),
                GestorPartida::leerTipo, TipoUnidad::codigo).cargar();
    }

    public Map<String, TipoUnidad> getTipos() {
        return Collections.unmodifiableMap(tipos);
    }

    private static TipoUnidad leerTipo(String[] c) {
        return new TipoUnidad(c[0], c[1], entero(c[2]), entero(c[3]), entero(c[4]), entero(c[5]),
                entero(c[6]), entero(c[7]), new Arma(c[8], entero(c[9])), siNo(c[10]));
    }

    private static boolean siNo(String texto) {
        if (!texto.equalsIgnoreCase("SI") && !texto.equalsIgnoreCase("NO")) {
            throw new IllegalArgumentException("Se esperaba SI o NO: " + texto);
        }
        return texto.equalsIgnoreCase("SI");
    }

    /** Partida nueva en la que se sortea que reino juega primero. */
    public Partida nueva() throws IOException {
        return nueva(Bando.values()[azar.nextInt(Bando.values().length)]);
    }

    /** Partida nueva en la que empieza el reino indicado. */
    public Partida nueva(Bando primero) throws IOException {
        Partida partida = leer(carpeta.resolve("escenario.txt"));
        if (partida.getGanador() != null) {
            throw new IOException("escenario.txt necesita un castillo para cada reino");
        }
        partida.comenzarCon(primero);
        return partida;
    }

    public static boolean esNombreValido(String nombre) {
        return NOMBRE.matcher(nombre).matches() && !RESERVADOS.contains(nombre.toUpperCase(Locale.ROOT));
    }

    /** Nombres de las partidas guardadas, en orden alfabetico. */
    public List<String> listarGuardadas() throws IOException {
        Path guardadas = carpeta.resolve("partidas");
        if (!Files.isDirectory(guardadas)) {
            return List.of();
        }
        try (Stream<Path> archivos = Files.list(guardadas)) {
            return archivos.map(a -> a.getFileName().toString())
                    .filter(a -> a.endsWith(EXTENSION))
                    .map(a -> a.substring(0, a.length() - EXTENSION.length()))
                    .filter(GestorPartida::esNombreValido)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        }
    }

    public boolean existe(String nombre) {
        return esNombreValido(nombre) && Files.exists(rutaDe(nombre));
    }

    public Partida cargar(String nombre) throws IOException {
        if (!existe(nombre)) {
            throw new IOException("No hay una partida guardada con el nombre " + nombre);
        }
        return leer(rutaDe(nombre));
    }

    private Path rutaDe(String nombre) {
        return carpeta.resolve("partidas").resolve(nombre + EXTENSION);
    }

    private Partida leer(Path ruta) throws IOException {
        Mapa mapa;
        try {
            mapa = new Mapa(leerMapa());
        } catch (IllegalArgumentException e) {
            throw new IOException("mapa.txt: " + e.getMessage(), e);
        }
        Partida partida = null;
        for (String linea : ArchivoTxt.leer(ruta)) {
            String[] c = ArchivoTxt.campos(linea);
            try {
                if (c[0].equals("TURNO")) {
                    // El cuarto campo (quien empezo) no esta en escenario.txt.
                    Bando primero = c.length > 3 ? Bando.valueOf(c[3]) : Bando.AZUL;
                    partida = new Partida(mapa, minimo("turno", entero(c[1]), 1), Bando.valueOf(c[2]), primero);
                    continue;
                }
                if (partida == null) {
                    throw new IllegalArgumentException("La primera linea debe ser TURNO");
                }
                switch (c[0]) {
                    case "JUGADOR" -> partida.agregar(
                            new Jugador(Bando.valueOf(c[1]), minimo("oro", entero(c[2]), 0)));
                    case "EDIFICIO" -> partida.agregar(leerEdificio(c));
                    case "UNIDAD" -> partida.agregar(leerUnidad(c));
                    default -> throw new IllegalArgumentException("Registro desconocido: " + c[0]);
                }
            } catch (RuntimeException e) {
                throw new IOException("Linea incorrecta en " + ruta + ": " + linea + "\n"
                        + ArchivoTxt.motivo(e), e);
            }
        }
        if (partida == null || partida.getJugador(Bando.AZUL) == null
                || partida.getJugador(Bando.ROJO) == null) {
            throw new IOException("Faltan el turno o los jugadores en " + ruta);
        }
        // Una partida terminada conserva un solo castillo; sin ninguno no tiene sentido.
        if (partida.getEdificios().stream().noneMatch(e -> e instanceof Castillo)) {
            throw new IOException("No hay ningun castillo en " + ruta);
        }
        return partida;
    }

    /** El mapa usa '#' solo en comentarios, por eso sirve el mismo lector. */
    private List<String> leerMapa() throws IOException {
        return ArchivoTxt.leer(carpeta.resolve("mapa.txt"));
    }

    private Edificio leerEdificio(String[] c) {
        Bando bando = Bando.valueOf(c[2]);
        Posicion posicion = new Posicion(entero(c[3]), entero(c[4]));
        int vida = minimo("vida", entero(c[5]), 1);
        return switch (c[1]) {
            case Castillo.CODIGO -> new Castillo(bando, posicion, vida);
            case Mina.CODIGO -> new Mina(bando, posicion, vida);
            default -> throw new IllegalArgumentException("Edificio desconocido: " + c[1]);
        };
    }

    private Unidad leerUnidad(String[] c) {
        TipoUnidad tipo = tipos.get(c[2]);
        if (tipo == null) {
            throw new IllegalArgumentException("Tipo de unidad desconocido: " + c[2]);
        }
        int vida = minimo("vida", entero(c[6]), 1);
        if (vida > tipo.vidaMaxima()) {
            throw new IllegalArgumentException("La vida " + vida + " supera la maxima " + tipo.vidaMaxima());
        }
        return new Unidad(entero(c[1]), tipo, Bando.valueOf(c[3]),
                new Posicion(entero(c[4]), entero(c[5])), vida,
                Boolean.parseBoolean(c[7]), Boolean.parseBoolean(c[8]));
    }

    /** Guarda con ese nombre; si ya existia, la reemplaza. */
    public void guardar(Partida partida, String nombre) throws IOException {
        if (!esNombreValido(nombre)) {
            throw new IOException("El nombre solo puede tener letras (maximo " + LARGO_MAXIMO + ")");
        }
        List<String> lineas = new ArrayList<>();
        lineas.add(ArchivoTxt.unir("TURNO", partida.getTurno(), partida.getBandoActual(),
                partida.getPrimerBando()));
        for (Bando bando : Bando.values()) {
            lineas.add(ArchivoTxt.unir("JUGADOR", bando, partida.getJugador(bando).getOro()));
        }
        for (Edificio e : partida.getEdificios()) {
            lineas.add(ArchivoTxt.unir("EDIFICIO", e.getCodigo(), e.getBando(),
                    e.getPosicion().x(), e.getPosicion().y(), e.getVida()));
        }
        for (Unidad u : partida.getUnidades()) {
            lineas.add(ArchivoTxt.unir("UNIDAD", u.getId(), u.getTipo().codigo(), u.getBando(),
                    u.getPosicion().x(), u.getPosicion().y(), u.getVida(), u.haMovido(), u.haAtacado()));
        }
        Files.createDirectories(carpeta.resolve("partidas"));
        ArchivoTxt.escribir(rutaDe(nombre), lineas);
    }

    public void registrar(String evento) throws IOException {
        ArchivoTxt.agregar(carpeta.resolve("historial.txt"), evento);
    }

    private static int minimo(String campo, int valor, int minimo) {
        if (valor < minimo) {
            throw new IllegalArgumentException("El valor de " + campo + " no puede ser menor que " + minimo);
        }
        return valor;
    }

    private static int entero(String texto) {
        return Integer.parseInt(texto.strip());
    }
}
