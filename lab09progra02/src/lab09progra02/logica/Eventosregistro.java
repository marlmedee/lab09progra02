package lab09progra02.logica;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.function.Consumer;

public class Eventosregistro {
    private static final DateTimeFormatter HORA = DateTimeFormatter.ofPattern("HH:mm:ss");

    private Consumer<String> oyente;
    private int totalEventos = 0;

    public void setOyente(Consumer<String> oyente) {
        this.oyente = oyente;
    }

    public synchronized void registrar(String mensaje) {
        totalEventos++;
        String linea = LocalTime.now().format(HORA) + " | " + mensaje;
        if (oyente != null) {
            oyente.accept(linea);
        } else {
            System.out.println(linea);
        }
    }

    public synchronized void paquete(Paqueteinfo p, String accion) {
        registrar(p.getCodigo() + " " + accion);
    }

    public synchronized int getTotalEventos() {
        return totalEventos;
    }

    public synchronized void reiniciar() {
        totalEventos = 0;
    }
}
