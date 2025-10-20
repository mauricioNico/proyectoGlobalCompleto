package estructuras;

public class Cola<T> {
    /**
 * Cola simple (FIFO) implementada con nodos enlazados.
 * - Inserta al final (enqueue)
 * - Elimina al inicio (dequeue)
 */
//Clase interna nodo:

private class Nodo {
        T dato;
        Nodo siguiente;
        Nodo(T d) { this.dato = d; 
        this.siguiente = null;
    }
}
// Referencias a inicio y fin
    private Nodo ini; //se elimina del inicio
    private Nodo fin; //van llegando elementos y se agregan al final
    private int tamanio; //cantidad de elementos en la cola

    // Constructor: cola vacía
 public Cola() {
        this.ini = null;
        this.fin = null;
        this.tamanio = 0;
    }
    // Encolar (enqueue): agrega al final o poner en cola
    public void enqueue(T dato) {
        Nodo nuevo = new Nodo(dato);
        if (isEmpty()) {
            ini = nuevo;   // si estaba vacía, ini y fin apuntan al mismo nodo
            fin = nuevo;
        } else {
            fin.siguiente = nuevo; // el último apunta al nuevo
            fin = nuevo;           // fin se actualiza al nuevo nodo
        }
        tamanio++;
    }

    // Decolar (dequeue): quita y retorna el primer elemento
    public T dequeue() {
        if (isEmpty()) {
            throw new IllegalStateException("No se puede desencolar de una cola vacía");
        }
        T dato = ini.dato;      // obtener el dato del nodo inicial
        ini = ini.siguiente;    // mover ini al siguiente nodo
        if (ini == null) {      // si la cola quedó vacía, actualizar fin
            fin = null;
        }
        tamanio--;
        return dato;            // retornar el dato removido
    }

  /** Devuelve el primer elemento sin eliminarlo */
    public T peek() {
        if (isEmpty()) {
            throw new IllegalStateException("No se puede ver el frente de una cola vacía");
        }
        return ini.dato; // retorna el dato del nodo inicial
    }
 /** Retorna true si la cola está vacía */
    public boolean isEmpty() {
        return ini == null;
    }
/** Cantidad de elementos */
    public int size() {
        return tamanio;
    }
/** Vacía la cola */
    public void clear() {
        ini = null;
        fin = null;
        tamanio = 0;
    }
/** Muestra los elementos de la cola desde el frente hasta el final */
    public void mostrar() {
        Nodo actual = ini;
        while (actual != null) {
            System.out.print(actual.dato + " -> ");
            actual = actual.siguiente;
        }
        System.out.println("null");
    }






}
