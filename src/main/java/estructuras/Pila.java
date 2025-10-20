package estructuras;

import java.util.ArrayDeque;
import java.util.Deque;

public class Pila<T> {
    private final Deque<T> data = new ArrayDeque<>();

    public void push(T elem) { data.push(elem); }
    public T pop() { return data.pop(); }             // lanza NoSuchElementException si está vacía
    public T peek() { return data.peek(); }           // null si está vacía
    public boolean isEmpty() { return data.isEmpty(); }
    public int size() { return data.size(); }

    /** Recorre y muestra sin modificar el contenido */
    public void mostrar() {
        for (T t : data) System.out.println(t);
    }
}
