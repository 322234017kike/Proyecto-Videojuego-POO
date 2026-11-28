package Proyecto.modelo;

/** Todo lo que puede recibir un ataque: unidades y edificios. */
public interface Atacable {
    Bando getBando();

    Posicion getPosicion();

    int getVida();

    int getDefensa();

    String getDescripcion();

    void recibirDano(int dano);

    default boolean estaDestruido() {
        return getVida() <= 0;
    }
}
