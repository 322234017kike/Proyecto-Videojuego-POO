package Proyecto.modelo;

/** Los dos reinos que se enfrentan. */
public enum Bando {
    AZUL, ROJO;

    public Bando rival() {
        return this == AZUL ? ROJO : AZUL;
    }

    /** AZUL se dibuja en mayusculas y ROJO en minusculas. */
    public char marcar(char simbolo) {
        return this == AZUL ? Character.toUpperCase(simbolo) : Character.toLowerCase(simbolo);
    }
}
