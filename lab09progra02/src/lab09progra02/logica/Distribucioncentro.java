package lab09progra02.logica;

public class Distribucioncentro {
    public static final int NUM_CLASIFICADORES = 3;
    public static final int NUM_EMPAQUETADORES = 2;

    private final Simulacioncontrol control = new Simulacioncontrol();
    private final Eventosregistro registro = new Eventosregistro();
    private final Estadisticasdatos estadisticas = new Estadisticasdatos();

    private final Zonacapacidad recepcion = new Zonacapacidad("RECEPCION", 10, control);
    private final Zonacapacidad almacen = new Zonacapacidad("ALMACEN", 20, control);
    private final Zonacapacidad clasificacion = new Zonacapacidad("CLASIFICACION", 10, control);
    private final Zonacapacidad empaquetado = new Zonacapacidad("EMPAQUETADO", 8, control);
    private final Zonacapacidad expedicion = new Zonacapacidad("EXPEDICION", 15, control);
    private final Zonacapacidad reparto = new Zonacapacidad("REPARTO", Zonacapacidad.SIN_LIMITE, control);
    private final Zonacapacidad entregados = new Zonacapacidad("ENTREGADOS", Zonacapacidad.SIN_LIMITE, control);
    private final Zonacapacidad devueltos = new Zonacapacidad("DEVUELTOS", Zonacapacidad.SIN_LIMITE, control);

    private final Repartidorhilo[] repartidores;

    private Recepcionhilo recepcionHilo;
    private Almacenhilo almacenHilo;
    private Clasificadorhilo[] clasificadores = new Clasificadorhilo[0];
    private Empaquetadorhilo[] empaquetadores = new Empaquetadorhilo[0];
    private Expedicionhilo expedicionHilo;

    private int contadorPaquetes = 0;

    public Distribucioncentro() {
        repartidores = new Repartidorhilo[]{
            new Repartidorhilo(1, "Repartidor-1", 5, "R1", this),
            new Repartidorhilo(2, "Repartidor-2", 4, "R2", this),
            new Repartidorhilo(3, "Repartidor-3", 6, "R3", this),
            new Repartidorhilo(4, "Repartidor-4", 5, "R4", this)
        };
    }

    public synchronized boolean iniciar() {
        if (control.isActivo()) {
            return false;
        }
        control.arrancar();

        recepcionHilo = new Recepcionhilo(this);
        almacenHilo = new Almacenhilo(this);
        clasificadores = new Clasificadorhilo[NUM_CLASIFICADORES];
        for (int i = 0; i < clasificadores.length; i++) {
            clasificadores[i] = new Clasificadorhilo(i + 1, this);
        }
        empaquetadores = new Empaquetadorhilo[NUM_EMPAQUETADORES];
        for (int i = 0; i < empaquetadores.length; i++) {
            empaquetadores[i] = new Empaquetadorhilo(i + 1, this);
        }
        expedicionHilo = new Expedicionhilo(this);

        recepcionHilo.start();
        almacenHilo.start();
        for (Clasificadorhilo c : clasificadores) {
            c.start();
        }
        for (Empaquetadorhilo e : empaquetadores) {
            e.start();
        }
        expedicionHilo.start();
        for (Repartidorhilo r : repartidores) {
            r.arrancarHilo();
        }
        registro.registrar("=== Simulacion INICIADA ===");
        return true;
    }

    public void pausar() {
        if (control.isActivo() && !control.isPausado()) {
            control.pausar();
            registro.registrar("=== Simulacion PAUSADA ===");
        }
    }

    public void reanudar() {
        if (control.isActivo() && control.isPausado()) {
            control.reanudar();
            registro.registrar("=== Simulacion REANUDADA ===");
        }
    }

    public void detener() {
        if (!control.isActivo()) {
            return;
        }
        registro.registrar("=== Deteniendo simulacion... ===");
        control.apagar();
        esperar(recepcionHilo);
        esperar(almacenHilo);
        for (Clasificadorhilo c : clasificadores) {
            esperar(c);
        }
        for (Empaquetadorhilo e : empaquetadores) {
            esperar(e);
        }
        esperar(expedicionHilo);
        for (Repartidorhilo r : repartidores) {
            esperar(r.getHilo());
        }
        registro.registrar("=== Simulacion DETENIDA ===");
    }

    public void reiniciar() {
        detener();
        recepcion.limpiar();
        almacen.limpiar();
        clasificacion.limpiar();
        empaquetado.limpiar();
        expedicion.limpiar();
        reparto.limpiar();
        entregados.limpiar();
        devueltos.limpiar();
        for (Repartidorhilo r : repartidores) {
            r.reiniciar();
        }
        estadisticas.reiniciar();
        registro.reiniciar();
        synchronized (this) {
            contadorPaquetes = 0;
        }
        iniciar();
    }

    private void esperar(Thread t) {
        if (t == null) {
            return;
        }
        try {
            t.join(8000);
            if (t.isAlive()) {
                t.interrupt();
                t.join(1000);
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
    }

    public synchronized int siguienteNumero() {
        return ++contadorPaquetes;
    }

    public int getPendientes() {
        return recepcion.tamano() + almacen.tamano();
    }

    public int getEnProceso() {
        int enProceso = estadisticas.getGenerados() - estadisticas.getEntregados()
                - estadisticas.getDevueltos() - getPendientes();
        return Math.max(0, enProceso);
    }

    public Paqueteinfo buscar(String codigo) {
        Zonacapacidad[] zonas = {recepcion, almacen, clasificacion, empaquetado,
            expedicion, reparto, entregados, devueltos};
        for (Zonacapacidad z : zonas) {
            Paqueteinfo p = z.buscarPorCodigo(codigo);
            if (p != null) {
                return p;
            }
        }
        Basehilo[] trabajadores = getTrabajadores();
        for (Basehilo b : trabajadores) {
            Paqueteinfo p = b == null ? null : b.getActual();
            if (p != null && p.getCodigo().equalsIgnoreCase(codigo)) {
                return p;
            }
        }
        return null;
    }

    private Basehilo[] getTrabajadores() {
        Basehilo[] t = new Basehilo[3 + clasificadores.length + empaquetadores.length];
        int i = 0;
        t[i++] = recepcionHilo;
        t[i++] = almacenHilo;
        t[i++] = expedicionHilo;
        for (Clasificadorhilo c : clasificadores) {
            t[i++] = c;
        }
        for (Empaquetadorhilo e : empaquetadores) {
            t[i++] = e;
        }
        return t;
    }

    public Simulacioncontrol getControl() {
        return control;
    }

    public Eventosregistro getRegistro() {
        return registro;
    }

    public Estadisticasdatos getEstadisticas() {
        return estadisticas;
    }

    public Zonacapacidad getRecepcion() {
        return recepcion;
    }

    public Zonacapacidad getAlmacen() {
        return almacen;
    }

    public Zonacapacidad getClasificacion() {
        return clasificacion;
    }

    public Zonacapacidad getEmpaquetado() {
        return empaquetado;
    }

    public Zonacapacidad getExpedicion() {
        return expedicion;
    }

    public Zonacapacidad getReparto() {
        return reparto;
    }

    public Zonacapacidad getEntregados() {
        return entregados;
    }

    public Zonacapacidad getDevueltos() {
        return devueltos;
    }

    public Repartidorhilo[] getRepartidores() {
        return repartidores;
    }

    public Clasificadorhilo[] getClasificadores() {
        return clasificadores;
    }

    public Empaquetadorhilo[] getEmpaquetadores() {
        return empaquetadores;
    }
}
