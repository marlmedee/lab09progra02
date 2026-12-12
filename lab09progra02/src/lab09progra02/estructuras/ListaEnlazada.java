package lab09progra02.estructuras;

import java.util.Comparator;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class ListaEnlazada<T> {
    private Nodo<T> cabeza;
    private Nodo<T> cola;
    private int tamano;

    public ListaEnlazada() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }

    public void agregar(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        if (estaVacia()) {
            cabeza = nuevo;
            cola = nuevo;
        } else {
            cola.setSiguiente(nuevo);
            cola = nuevo;
        }
        tamano++;
    }

    public void agregarAlInicio(T dato) {
        Nodo<T> nuevo = new Nodo<>(dato);
        nuevo.setSiguiente(cabeza);
        cabeza = nuevo;
        if (cola == null) {
            cola = nuevo;
        }
        tamano++;
    }

    public boolean eliminar(T dato) {
        Nodo<T> anterior = null;
        Nodo<T> actual = cabeza;
        while (actual != null) {
            if (actual.getDato() == dato || (actual.getDato() != null && actual.getDato().equals(dato))) {
                desenlazar(anterior, actual);
                return true;
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        return false;
    }

    public T eliminarEn(int indice) {
        validarIndice(indice);
        Nodo<T> anterior = null;
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            anterior = actual;
            actual = actual.getSiguiente();
        }
        desenlazar(anterior, actual);
        return actual.getDato();
    }

    public T eliminarPrimero() {
        if (estaVacia()) {
            return null;
        }
        return eliminarEn(0);
    }

    public T buscar(Predicate<T> condicion) {
        Nodo<T> actual = cabeza;
        while (actual != null) {
            if (condicion.test(actual.getDato())) {
                return actual.getDato();
            }
            actual = actual.getSiguiente();
        }
        return null;
    }

    public T obtener(int indice) {
        validarIndice(indice);
        Nodo<T> actual = cabeza;
        for (int i = 0; i < indice; i++) {
            actual = actual.getSiguiente();
        }
        return actual.getDato();
    }

    public void recorrer(Consumer<T> accion) {
        Nodo<T> actual = cabeza;
        while (actual != null) {
            accion.accept(actual.getDato());
            actual = actual.getSiguiente();
        }
    }

    public int contar(Predicate<T> condicion) {
        int c = 0;
        Nodo<T> actual = cabeza;
        while (actual != null) {
            if (condicion.test(actual.getDato())) {
                c++;
            }
            actual = actual.getSiguiente();
        }
        return c;
    }

    public T extraerMejor(Comparator<T> comparador, Predicate<T> filtro) {
        Nodo<T> anteriorMejor = null;
        Nodo<T> mejor = null;
        Nodo<T> anterior = null;
        Nodo<T> actual = cabeza;
        while (actual != null) {
            T d = actual.getDato();
            if (filtro == null || filtro.test(d)) {
                if (mejor == null || comparador.compare(d, mejor.getDato()) < 0) {
                    mejor = actual;
                    anteriorMejor = anterior;
                }
            }
            anterior = actual;
            actual = actual.getSiguiente();
        }
        if (mejor == null) {
            return null;
        }
        desenlazar(anteriorMejor, mejor);
        return mejor.getDato();
    }

    public ListaEnlazada<T> copia() {
        ListaEnlazada<T> nueva = new ListaEnlazada<>();
        recorrer(nueva::agregar);
        return nueva;
    }

    public int tamano() {
        return tamano;
    }

    public boolean estaVacia() {
        return tamano == 0;
    }

    public void limpiar() {
        cabeza = null;
        cola = null;
        tamano = 0;
    }

    private void desenlazar(Nodo<T> anterior, Nodo<T> actual) {
        if (anterior == null) {
            cabeza = actual.getSiguiente();
        } else {
            anterior.setSiguiente(actual.getSiguiente());
        }
        if (actual == cola) {
            cola = anterior;
        }
        actual.setSiguiente(null);
        tamano--;
    }

    private void validarIndice(int indice) {
        if (indice < 0 || indice >= tamano) {
            throw new IndexOutOfBoundsException("Indice " + indice + " fuera de rango (tamano " + tamano + ")");
        }
    }
}
