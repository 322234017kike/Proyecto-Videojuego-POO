package Proyecto.modelo;

/** Clase abstracta para las construcciones: no se mueven y pueden dar oro. */
public abstract class Edificio implements Atacable {
    private final Bando bando;
    private final Posicion posicion;
    private int vida;

    protected Edificio(Bando bando, Posicion posicion, int vida) {
        this.bando = bando;
        this.posicion = posicion;
        this.vida = vida;
    }

    /** Codigo usado en los archivos .txt. */
    public abstract String getCodigo();

    /** Oro que entrega al inicio de cada turno de su bando. */
    public abstract int getIngreso();

    public abstract char getSimbolo();

    @Override
    public Bando getBando() {
        return bando;
    }

    @Override
    public Posicion getPosicion() {
        return posicion;
    }

    @Override
    public int getVida() {
        return vida;
    }

    @Override
    public void recibirDano(int dano) {
        vida = Math.max(0, vida - dano);
    }

    @Override
    public String getDescripcion() {
        return getCodigo() + " " + bando;
    }
}
