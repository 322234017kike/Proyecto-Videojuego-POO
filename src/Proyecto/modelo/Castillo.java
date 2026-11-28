package Proyecto.modelo;

/** Si cae el castillo, su bando pierde. */
public class Castillo extends Edificio {
    public static final String CODIGO = "CASTILLO";
    private static final int INGRESO = 20;
    private static final int DEFENSA = 5;

    public Castillo(Bando bando, Posicion posicion, int vida) {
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
        return 'C';
    }
}
