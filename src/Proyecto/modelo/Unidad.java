package Proyecto.modelo;

/** Soldado que se mueve y ataca. */
public class Unidad implements Atacable {
    private final int id;
    private final TipoUnidad tipo;
    private final Bando bando;
    private Posicion posicion;
    private int vida;
    private boolean haMovido;
    private boolean haAtacado;

    /** Unidad nueva, con la vida completa. */
    public Unidad(int id, TipoUnidad tipo, Bando bando, Posicion posicion) {
        this(id, tipo, bando, posicion, tipo.vidaMaxima(), false, false);
    }

    /** Unidad con un estado concreto (por ejemplo, al cargar una partida). */
    public Unidad(int id, TipoUnidad tipo, Bando bando, Posicion posicion, int vida,
            boolean haMovido, boolean haAtacado) {
        this.id = id;
        this.tipo = tipo;
        this.bando = bando;
        this.posicion = posicion;
        this.vida = vida;
        this.haMovido = haMovido;
        this.haAtacado = haAtacado;
    }

    /** Constructor de copia: cambiar la copia no afecta a la original. */
    public Unidad(Unidad otra) {
        this(otra.id, otra.tipo, otra.bando, otra.posicion, otra.vida, otra.haMovido, otra.haAtacado);
    }

    public int getId() {
        return id;
    }

    public TipoUnidad getTipo() {
        return tipo;
    }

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
    public int getDefensa() {
        return tipo.defensa();
    }

    /** Ataque base mas el dano del arma. */
    public int getPoder() {
        return tipo.ataque() + tipo.arma().dano();
    }

    public boolean haMovido() {
        return haMovido;
    }

    public boolean haAtacado() {
        return haAtacado;
    }

    public void mover(Posicion destino) {
        posicion = destino;
        haMovido = true;
    }

    /** Sobrecarga de mover usando coordenadas sueltas. */
    public void mover(int x, int y) {
        mover(new Posicion(x, y));
    }

    public void marcarAtaque() {
        haAtacado = true;
    }

    /** Deja a la unidad sin acciones durante el turno actual. */
    public void agotar() {
        haMovido = true;
        haAtacado = true;
    }

    public void reiniciarAcciones() {
        haMovido = false;
        haAtacado = false;
    }

    @Override
    public void recibirDano(int dano) {
        vida = Math.max(0, vida - dano);
    }

    @Override
    public String getDescripcion() {
        return tipo.nombre() + " #" + id + " " + bando;
    }
}
