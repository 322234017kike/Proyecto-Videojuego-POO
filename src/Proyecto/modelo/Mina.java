package Proyecto.modelo;

/** Produce oro cada turno. */
public class Mina extends Edificio {
    public static final String CODIGO = "MINA";
    private static final int INGRESO = 30;
    private static final int DEFENSA = 2;

    public Mina(Bando bando, Posicion posicion, int vida) {
        super(bando, posicion, vida);
    }

    @Override
    public String getCodigo() {
        return CODIGO;
    }

    @Override
    public int getIngreso() {
        return INGRESO;
    }

    @Override
    public int getDefensa() {
        return DEFENSA;
    }

    @Override
    public char getSimbolo() {
        return 'O';
    }
}
