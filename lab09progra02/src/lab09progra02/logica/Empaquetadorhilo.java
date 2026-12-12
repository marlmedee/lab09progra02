package lab09progra02.logica;

public class Empaquetadorhilo extends Basehilo {
    private final int numero;

    public Empaquetadorhilo(int numero, Distribucioncentro centro) {
        super("Empaquetador-" + numero, centro);
        this.numero = numero;
    }

    @Override
    protected void trabajar() throws InterruptedException {
        Paqueteinfo p = centro.getClasificacion().tomar();
        if (p == null) {
            return;
        }
        actual = p;
        p.cambiarEstado(Paqueteestado.EMPAQUETANDO);
        registro.paquete(p, "empaquetando en " + getName() + " (" + p.getPeso() + " kg)");
        control.dormir(p.tiempoEmpaquetadoMs());

        p.cambiarEstado(Paqueteestado.EMPAQUETADO);
        boolean espero = centro.getEmpaquetado().poner(p);
        if (espero) {
            registro.paquete(p, "espero espacio en Empaquetado (zona llena)");
        }
        registro.paquete(p, "empaquetado");
        actual = null;
    }

    public int getNumero() {
        return numero;
    }
}
