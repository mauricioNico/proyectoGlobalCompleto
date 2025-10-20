package estructuras;

import java.util.LinkedList;

public class ListaSimple<T> {
    private final LinkedList<T> data = new LinkedList<>();

    public void insertarAlFinal(T elem) { data.addLast(elem); }
    public void insertarAlInicio(T elem) { data.addFirst(elem); }

    public T obtener(int index) { return data.get(index); }   // IndexOutOfBoundsException si no existe
    public int size() { return data.size(); }
    public boolean isEmpty() { return data.isEmpty(); }
    public boolean eliminar(T elem) { return data.remove(elem); }

    /** Recorre y muestra el contenido */
    public void mostrar() {
        for (T t : data) System.out.println(t);
    }
}
