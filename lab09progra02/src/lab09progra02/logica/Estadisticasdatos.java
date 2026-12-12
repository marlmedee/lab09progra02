package lab09progra02.logica;

public class Estadisticasdatos {
    private int generados;
    private int entregados;
    private int devueltos;
    private int intentosFallidos;
    private long sumaTiemposMs;

    public synchronized void sumarGenerado() {
        generados++;
    }

    public synchronized void registrarEntrega(Paqueteinfo p) {
        entregados++;
        sumaTiemposMs += System.currentTimeMillis() - p.getCreadoEn();
    }

    public synchronized void sumarDevuelto() {
        devueltos++;
    }

    public synchronized void sumarIntentoFallido() {
        intentosFallidos++;
    }

    public synchronized int getGenerados() {
        return generados;
    }

    public synchronized int getEntregados() {
        return entregados;
    }

    public synchronized int getDevueltos() {
        return devueltos;
    }

    public synchronized int getIntentosFallidos() {
        return intentosFallidos;
    }

    public synchronized double getTiempoPromedioSeg() {
        if (entregados == 0) {
            return 0;
        }
        return (sumaTiemposMs / (double) entregados) / 1000.0;
    }

    public synchronized void reiniciar() {
        generados = 0;
        entregados = 0;
        devueltos = 0;
        intentosFallidos = 0;
        sumaTiemposMs = 0;
    }
}
