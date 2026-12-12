package lab09progra02.logica;

public class Almacenhilo extends Basehilo {
    public Almacenhilo(Distribucioncentro centro) {
        super("Almacenero", centro);
    }

    @Override
    protected void trabajar() throws InterruptedException {
        Paqueteinfo p = centro.getRecepcion().tomar();
        if (p == null) {
            return;
        }
        actual = p;
        control.dormir(600);
        p.cambiarEstado(Paqueteestado.ALMACENADO);
        boolean espero = centro.getAlmacen().poner(p);
        if (espero) {
            registro.paquete(p, "espero espacio en Almacen (zona llena)");
        }
        registro.paquete(p, "almacenado");
        actual = null;
    }
}
