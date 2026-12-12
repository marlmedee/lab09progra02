package lab09progra02.logica;

import java.util.Random;

public abstract class Basehilo extends Thread {
    protected static final Random AZAR = new Random();

    protected final Distribucioncentro centro;
    protected final Simulacioncontrol control;
    protected final Eventosregistro registro;

    protected volatile Paqueteinfo actual;

    public Basehilo(String nombre, Distribucioncentro centro) {
        super(nombre);
        this.centro = centro;
        this.control = centro.getControl();
        this.registro = centro.getRegistro();
        setDaemon(true);
    }

    @Override
    public final void run() {
        try {
            while (control.isActivo()) {
                control.esperarSiPausado();
                if (!control.isActivo()) {
                    break;
                }
                trabajar();
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IllegalStateException e) {
            registro.registrar("ERROR en " + getName() + ": " + e.getMessage());
        } finally {
            actual = null;
        }
    }

    protected abstract void trabajar() throws InterruptedException;

    protected int entre(int min, int max) {
        return min + AZAR.nextInt(max - min + 1);
    }

    public Paqueteinfo getActual() {
        return actual;
    }
}
