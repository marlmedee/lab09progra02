package lab09progra02.logica;

import java.awt.Color;

public enum Prioridadnivel {
    URGENTE(new Color(220, 53, 69)),
    ALTA(new Color(253, 126, 20)),
    NORMAL(new Color(214, 160, 0)),
    BAJA(new Color(40, 167, 69));

    private final Color color;

    Prioridadnivel(Color color) {
        this.color = color;
    }

    public Color getColor() {
        return color;
    }
}
