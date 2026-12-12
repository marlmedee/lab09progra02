package lab09progra02.logica;

public class Clasificadorhilo extends Basehilo {
    private final int numero;

    public Clasificadorhilo(int numero, Distribucioncentro centro) {
        super("Clasificador-" + numero, centro);
        this.numero = numero;
    }

    @Override
    protected void trabajar() throws InterruptedException {
        Paqueteinfo p = centro.getAlmacen().tomar();
        if (p == null) {
            return;
        }
        actual = p;
        p.cambiarEstado(Paqueteestado.CLASIFICANDO);
        registro.paquete(p, "tomado por " + getName());
        control.dormir(entre(1500, 2500));

        String ruta = Rutasasignador.rutaPara(p.getCiudad());
        p.setRuta(ruta);
        p.cambiarEstado(Paqueteestado.CLASIFICADO);
        boolean espero = centro.getClasificacion().poner(p);
        if (espero) {
            registro.paquete(p, "espero espacio en Clasificacion (zona llena)");
        }
        registro.paquete(p, "clasificado -> " + Rutasasignador.nombreRuta(ruta));
        actual = null;
    }

    public int getNumero() {
        return numero;
    }
}
