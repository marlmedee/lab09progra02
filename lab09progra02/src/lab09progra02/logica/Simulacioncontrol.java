package lab09progra02.logica;

public class Simulacioncontrol {
    private volatile boolean activo = false;
    private volatile boolean pausado = false;

    public synchronized void arrancar() {
        activo = true;
        pausado = false;
        notifyAll();
    }

    public synchronized void pausar() {
        pausado = true;
    }

    public synchronized void reanudar() {
        pausado = false;
        notifyAll();
    }

    public synchronized void apagar() {
        activo = false;
        pausado = false;
        notifyAll();
    }

    public boolean isActivo() {
        return activo;
    }

    public boolean isPausado() {
        return pausado;
    }

    public synchronized void esperarSiPausado() throws InterruptedException {
        while (pausado && activo) {
            wait();
        }
    }

    public void dormir(long ms) throws InterruptedException {
        long restante = ms;
        while (restante > 0) {
            esperarSiPausado();
            long trozo = Math.min(100, restante);
            Thread.sleep(trozo);
            restante -= trozo;
        }
    }
}
