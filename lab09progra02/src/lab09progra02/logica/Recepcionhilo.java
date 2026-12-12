package lab09progra02.logica;

public class Recepcionhilo extends Basehilo {
    private static final String[] NOMBRES = {
        "Carlos", "Maria", "Jose", "Ana", "Luis", "Sofia", "Pedro", "Lucia",
        "Jorge", "Elena", "Miguel", "Laura", "Andres", "Paula", "Diego", "Carmen"
    };
    private static final String[] APELLIDOS = {
        "Lopez", "Martinez", "Garcia", "Rodriguez", "Fernandez", "Sanchez",
        "Perez", "Gomez", "Diaz", "Torres", "Ramirez", "Flores"
    };
    private static final String[] CALLES = {
        "Carrer de Balmes", "Avinguda Diagonal", "Carrer de Mallorca", "Gran Via",
        "Carrer d'Arago", "Passeig de Gracia", "Rambla", "Carrer Gran"
    };

    public Recepcionhilo(Distribucioncentro centro) {
        super("Recepcion", centro);
    }

    @Override
    protected void trabajar() throws InterruptedException {
        control.dormir(entre(500, 1000));
        if (!control.isActivo()) {
            return;
        }
        Paqueteinfo p = generarPaquete();
        actual = p;
        centro.getEstadisticas().sumarGenerado();
        boolean espero = centro.getRecepcion().poner(p);
        if (espero) {
            registro.paquete(p, "espero espacio en Recepcion (zona llena)");
        }
        registro.paquete(p, "recibido (" + p.getPrioridad() + ", " + p.getCiudad() + ")");
        actual = null;
    }

    private Paqueteinfo generarPaquete() {
        String cliente = NOMBRES[AZAR.nextInt(NOMBRES.length)] + " " + APELLIDOS[AZAR.nextInt(APELLIDOS.length)];
        String direccion = CALLES[AZAR.nextInt(CALLES.length)] + " " + entre(1, 300);
        String zona = Rutasasignador.ZONAS[AZAR.nextInt(Rutasasignador.ZONAS.length)];
        double peso = Math.round((0.3 + AZAR.nextDouble() * 7.7) * 10) / 10.0;
        return new Paqueteinfo(centro.siguienteNumero(), cliente, direccion, zona, peso, prioridadAleatoria());
    }

    private Prioridadnivel prioridadAleatoria() {
        int r = AZAR.nextInt(100);
        if (r < 10) {
            return Prioridadnivel.URGENTE;
        } else if (r < 35) {
            return Prioridadnivel.ALTA;
        } else if (r < 80) {
            return Prioridadnivel.NORMAL;
        }
        return Prioridadnivel.BAJA;
    }
}
