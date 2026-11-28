package Proyecto.servicio;

/** Se lanza cuando una jugada no esta permitida. */
public class ReglaException extends Exception {
    private static final long serialVersionUID = 1L;

    public ReglaException(String mensaje) {
        super(mensaje);
    }
}
