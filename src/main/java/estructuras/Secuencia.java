package estructuras;

import java.util.ArrayList;
import java.util.List;

public class Secuencia<T> {
    private final List<T> datos = new ArrayList<>();

    public void agregar(T elem) { datos.add(elem); }
    public T obtener(int i) { return datos.get(i); }      // IndexOutOfBoundsException si no existe
    public int size() { return datos.size(); }
    public boolean isEmpty() { return datos.isEmpty(); }
    public void limpiar() { datos.clear(); }

    /** Recorre y muestra el contenido */
    public void mostrar() {
        for (T t : datos) System.out.println(t);
    }
}

