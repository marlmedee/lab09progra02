package lab09progra02.logica;

import java.util.Random;
import lab09progra02.estructuras.ListaEnlazada;

public class Repartidorhilo implements Runnable {
    private static final Random AZAR = new Random();
    private static final double PROB_AUSENTE = 0.20;
    private static final double PROB_AVERIA = 0.07;
    public static final int MAX_INTENTOS = 3;

    private final int id;
    private final String nombre;
    private final int capacidad;
    private final String ruta;
    private final Distribucioncentro centro;

    private final ListaEnlazada<Paqueteinfo> carga = new ListaEnlazada<>();
    private volatile Repartidorestado estado = Repartidorestado.DISPONIBLE;
    private volatile int entregados = 0;
    private volatile String detalle = "";
    private Thread hilo;

    public Repartidorhilo(int id, String nombre, int capacidad, String ruta, Distribucioncentro centro) {
        this.id = id;
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.ruta = ruta;
        this.centro = centro;
    }

    public void arrancarHilo() {
        hilo = new Thread(this, "Repartidor-" + id);
        hilo.setDaemon(true);
        hilo.start();
    }

    public Thread getHilo() {
        return hilo;
    }

    @Override
    public void run() {
        Simulacioncontrol control = centro.getControl();
        try {
            while (control.isActivo()) {
                control.esperarSiPausado();
                if (cargaVacia()) {
                    cargar(control);
                }
                if (!cargaVacia() && control.isActivo()) {
                    repartir(control);
                }
            }
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IllegalStateException e) {
            centro.getRegistro().registrar("ERROR en " + nombre + ": " + e.getMessage());
        } finally {
            if (cargaVacia()) {
                cambiar(Repartidorestado.DISPONIBLE, "");
            }
        }
    }

    private void cargar(Simulacioncontrol control) throws InterruptedException {
        cambiar(Repartidorestado.DISPONIBLE, "esperando paquetes de " + Rutasasignador.nombreRuta(ruta));
        ListaEnlazada<Paqueteinfo> nuevos = new ListaEnlazada<>();

        int n = centro.getExpedicion().tomarDeRuta(ruta, capacidad, nuevos, true);
        if (n == 0) {
            return;
        }
        cambiar(Repartidorestado.CARGANDO, "cargando...");
        subirAlVehiculo(nuevos);

        control.dormir(1500);
        int faltan = capacidad - cargaActual();
        if (faltan > 0) {
            centro.getExpedicion().tomarDeRuta(ruta, faltan, nuevos, false);
            subirAlVehiculo(nuevos);
        }
    }

    private void subirAlVehiculo(ListaEnlazada<Paqueteinfo> nuevos) {
        while (!nuevos.estaVacia()) {
            Paqueteinfo p = nuevos.eliminarPrimero();
            p.cambiarEstado(Paqueteestado.EN_REPARTO);
            synchronized (carga) {
                carga.agregar(p);
            }
            centro.getReparto().ponerForzado(p);
            centro.getRegistro().paquete(p, "asignado a " + nombre);
        }
    }

    private void repartir(Simulacioncontrol control) throws InterruptedException {
        cambiar(Repartidorestado.EN_RUTA, "en camino a " + Rutasasignador.nombreRuta(ruta));
        control.dormir(2000 + AZAR.nextInt(1500));

        while (!cargaVacia()) {
            if (!control.isActivo()) {
                return;
            }
            Paqueteinfo p;
            synchronized (carga) {
                p = carga.extraerMejor(Paqueteinfo.POR_PRIORIDAD, null);
            }
            cambiar(Repartidorestado.ENTREGANDO, "entregando " + p.getCodigo());
            control.dormir(1000 + AZAR.nextInt(800));
            centro.getReparto().quitar(p);

            if (AZAR.nextDouble() < PROB_AUSENTE) {
                clienteAusente(p);
            } else {
                p.cambiarEstado(Paqueteestado.ENTREGADO);
                centro.getEntregados().ponerForzado(p);
                centro.getEstadisticas().registrarEntrega(p);
                entregados++;
                centro.getRegistro().paquete(p, "entregado por " + nombre);
            }
        }

        cambiar(Repartidorestado.REGRESANDO, "volviendo al centro");
        control.dormir(1500 + AZAR.nextInt(1000));

        if (AZAR.nextDouble() < PROB_AVERIA) {
            cambiar(Repartidorestado.FUERA_DE_SERVICIO, "vehiculo en revision");
            centro.getRegistro().registrar(nombre + " FUERA DE SERVICIO (revision del vehiculo)");
            control.dormir(4000);
            centro.getRegistro().registrar(nombre + " vuelve a estar disponible");
        }
    }

    private void clienteAusente(Paqueteinfo p) {
        p.sumarIntento();
        centro.getEstadisticas().sumarIntentoFallido();
        centro.getRegistro().paquete(p, "Intento " + p.getIntentos() + " -> Cliente ausente");
        if (p.getIntentos() >= MAX_INTENTOS) {
            p.cambiarEstado(Paqueteestado.DEVUELTO);
            centro.getDevueltos().ponerForzado(p);
            centro.getEstadisticas().sumarDevuelto();
            centro.getRegistro().paquete(p, "DEVUELTO (3 intentos fallidos)");
        } else {
            p.cambiarEstado(Paqueteestado.NUEVO_INTENTO);

            centro.getExpedicion().ponerForzado(p);
        }
    }

    private boolean cargaVacia() {
        synchronized (carga) {
            return carga.estaVacia();
        }
    }

    private void cambiar(Repartidorestado nuevo, String detalle) {
        this.estado = nuevo;
        this.detalle = detalle;
    }

    public ListaEnlazada<Paqueteinfo> copiaCarga() {
        synchronized (carga) {
            return carga.copia();
        }
    }

    public int cargaActual() {
        synchronized (carga) {
            return carga.tamano();
        }
    }

    public void reiniciar() {
        synchronized (carga) {
            carga.limpiar();
        }
        entregados = 0;
        estado = Repartidorestado.DISPONIBLE;
        detalle = "";
    }

    public int getId() {
        return id;
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }

    public String getRuta() {
        return ruta;
    }

    public Repartidorestado getEstado() {
        return estado;
    }

    public int getEntregados() {
        return entregados;
    }

    public String getDetalle() {
        return detalle;
    }
}
