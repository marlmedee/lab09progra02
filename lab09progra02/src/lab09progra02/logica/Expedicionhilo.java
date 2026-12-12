package lab09progra02.logica;

public class Expedicionhilo extends Basehilo {
    public Expedicionhilo(Distribucioncentro centro) {
        super("Expedicion", centro);
    }

    @Override
    protected void trabajar() throws InterruptedException {
        Paqueteinfo p = centro.getEmpaquetado().tomar();
        if (p == null) {
            return;
        }
        actual = p;
        control.dormir(500);
        p.cambiarEstado(Paqueteestado.EN_EXPEDICION);
        boolean espero = centro.getExpedicion().poner(p);
        if (espero) {
            registro.paquete(p, "espero espacio en Expedicion (zona llena)");
        }
        registro.paquete(p, "en expedicion -> " + Rutasasignador.nombreRuta(p.getRuta()));
        actual = null;
    }
}
