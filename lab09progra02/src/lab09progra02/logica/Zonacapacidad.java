package lab09progra02.logica;

import java.util.function.Predicate;
import lab09progra02.estructuras.ListaEnlazada;

public class Zonacapacidad {
    public static final int SIN_LIMITE = -1;

    private final String nombre;
    private final int capacidad;
    private final ListaEnlazada<Paqueteinfo> paquetes = new ListaEnlazada<>();
    private final Simulacioncontrol control;

    public Zonacapacidad(String nombre, int capacidad, Simulacioncontrol control) {
        this.nombre = nombre;
        this.capacidad = capacidad;
        this.control = control;
    }

    private boolean llena() {
        return capacidad != SIN_LIMITE && paquetes.tamano() >= capacidad;
    }

    public synchronized boolean poner(Paqueteinfo p) throws InterruptedException {
        boolean espero = false;
        while (llena() && control.isActivo()) {
            espero = true;
            wait(300);
        }
        paquetes.agregar(p);
        notifyAll();
        return espero;
    }

    public synchronized void ponerForzado(Paqueteinfo p) {
        paquetes.agregar(p);
        notifyAll();
    }

    public synchronized Paqueteinfo tomar() throws InterruptedException {
        while (paquetes.estaVacia()) {
            if (!control.isActivo()) {
                return null;
            }
            wait(300);
        }
        Paqueteinfo p = paquetes.extraerMejor(Paqueteinfo.POR_PRIORIDAD, null);
        notifyAll();
        return p;
    }

    public synchronized int tomarDeRuta(String ruta, int maximo, ListaEnlazada<Paqueteinfo> destino,
            boolean esperar) throws InterruptedException {
        Predicate<Paqueteinfo> deMiRuta = p -> ruta.equals(p.getRuta());
        if (esperar) {
            while (paquetes.contar(deMiRuta) == 0) {
                if (!control.isActivo()) {
                    return 0;
                }
                wait(300);
            }
        }
        int tomados = 0;
        while (tomados < maximo) {
            Paqueteinfo p = paquetes.extraerMejor(Paqueteinfo.POR_PRIORIDAD, deMiRuta);
            if (p == null) {
                break;
            }
            destino.agregar(p);
            tomados++;
        }
        if (tomados > 0) {
            notifyAll();
        }
        return tomados;
    }

    public synchronized boolean quitar(Paqueteinfo p) {
        boolean ok = paquetes.eliminar(p);
        notifyAll();
        return ok;
    }

    public synchronized Paqueteinfo buscarPorCodigo(String codigo) {
        return paquetes.buscar(p -> p.getCodigo().equalsIgnoreCase(codigo));
    }

    public synchronized ListaEnlazada<Paqueteinfo> copia() {
        return paquetes.copia();
    }

    public synchronized int tamano() {
        return paquetes.tamano();
    }

    public synchronized void limpiar() {
        paquetes.limpiar();
        notifyAll();
    }

    public String getNombre() {
        return nombre;
    }

    public int getCapacidad() {
        return capacidad;
    }
}
