package lab09progra02.logica;

public class Rutasasignador {
    public static final String[] ZONAS = {
        "Barcelona Centro", "Eixample", "Gracia", "Les Corts",
        "Sant Marti", "Poblenou", "Badalona", "L'Hospitalet"
    };

    private static final String[] RUTA_DE_ZONA = {
        "R1", "R1", "R2", "R2",
        "R3", "R3", "R4", "R4"
    };

    public static final String[] RUTAS = {"R1", "R2", "R3", "R4"};

    public static String rutaPara(String zona) {
        for (int i = 0; i < ZONAS.length; i++) {
            if (ZONAS[i].equalsIgnoreCase(zona)) {
                return RUTA_DE_ZONA[i];
            }
        }
        return "R1";
    }

    public static String nombreRuta(String ruta) {
        return "Ruta " + ruta.substring(1);
    }

    private Rutasasignador() {
    }
}
