package Proyecto.modelo;

/** Recursos de un bando. */
public class Jugador {
    private final Bando bando;
    private int oro;

    public Jugador(Bando bando, int oro) {
        this.bando = bando;
        this.oro = oro;
    }

    public Bando getBando() {
        return bando;
    }

    public int getOro() {
        return oro;
    }

    public void ganarOro(int cantidad) {
        oro += cantidad;
    }

    public void gastarOro(int cantidad) {
        if (cantidad > oro) {
            throw new IllegalStateException("Oro insuficiente");
        }
        oro -= cantidad;
    }
}
