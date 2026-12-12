package lab09progra02.logica;

import java.util.Comparator;

public class Paqueteinfo {
    public static final Comparator<Paqueteinfo> POR_PRIORIDAD = (a, b) -> {
        int c = Integer.compare(a.prioridad.ordinal(), b.prioridad.ordinal());
        if (c != 0) {
            return c;
        }
        return Integer.compare(a.numero, b.numero);
    };

    private final int numero;
    private final String codigo;
    private final String cliente;
    private final String direccion;
    private final String ciudad;
    private final double peso;
    private final Prioridadnivel prioridad;
    private final long creadoEn;

    private Paqueteestado estado;
    private String ruta;
    private int intentos;

    public Paqueteinfo(int numero, String cliente, String direccion, String ciudad,
            double peso, Prioridadnivel prioridad) {
        this.numero = numero;
        this.codigo = String.format("PKG-%03d", numero);
        this.cliente = cliente;
        this.direccion = direccion;
        this.ciudad = ciudad;
        this.peso = peso;
        this.prioridad = prioridad;
        this.estado = Paqueteestado.RECIBIDO;
        this.ruta = "-";
        this.intentos = 0;
        this.creadoEn = System.currentTimeMillis();
    }

    public synchronized void cambiarEstado(Paqueteestado nuevo) {
        if (!estado.puedePasarA(nuevo)) {
            throw new IllegalStateException("Transicion invalida en " + codigo + ": " + estado + " -> " + nuevo);
        }
        estado = nuevo;
    }

    public int tiempoEmpaquetadoMs() {
        if (peso <= 2) {
            return 1000;
        } else if (peso <= 5) {
            return 2000;
        }
        return 3000;
    }

    public synchronized void sumarIntento() {
        intentos++;
    }

    public synchronized Paqueteestado getEstado() {
        return estado;
    }

    public synchronized int getIntentos() {
        return intentos;
    }

    public synchronized String getRuta() {
        return ruta;
    }

    public synchronized void setRuta(String ruta) {
        this.ruta = ruta;
    }

    public int getNumero() {
        return numero;
    }

    public String getCodigo() {
        return codigo;
    }

    public String getCliente() {
        return cliente;
    }

    public String getDireccion() {
        return direccion;
    }

    public String getCiudad() {
        return ciudad;
    }

    public double getPeso() {
        return peso;
    }

    public Prioridadnivel getPrioridad() {
        return prioridad;
    }

    public long getCreadoEn() {
        return creadoEn;
    }

    public String ficha() {
        return String.format(
                "Codigo:     %s%nCliente:    %s%nDireccion:  %s%nCiudad:     %s%nPeso:       %.1f kg%n"
                + "Prioridad:  %s%nEstado:     %s%nRuta:       %s%nIntentos:   %d",
                codigo, cliente, direccion, ciudad, peso, prioridad, getEstado(), getRuta(), getIntentos());
    }

    @Override
    public String toString() {
        return codigo;
    }
}
