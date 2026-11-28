package Proyecto.modelo;

/** Tipos de casilla. La defensa extra protege a quien este parado ahi. */
public enum Terreno {
    LLANO('.', true, 0),
    BOSQUE('*', true, 4),
    MONTANA('^', true, 8),
    AGUA('~', false, 0);

    private final char simbolo;
    private final boolean transitable;
    private final int defensaExtra;

    Terreno(char simbolo, boolean transitable, int defensaExtra) {
        this.simbolo = simbolo;
        this.transitable = transitable;
        this.defensaExtra = defensaExtra;
    }

    public char getSimbolo() {
        return simbolo;
    }

    public boolean esTransitable() {
        return transitable;
    }

    public int getDefensaExtra() {
        return defensaExtra;
    }

    public static Terreno desdeSimbolo(char simbolo) {
        for (Terreno terreno : values()) {
            if (terreno.simbolo == simbolo) {
                return terreno;
            }
        }
        throw new IllegalArgumentException("Terreno desconocido: " + simbolo);
    }
}
