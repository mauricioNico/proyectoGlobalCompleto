package entidades;

public interface Repo {
	//solo podré poner atributos de tipo static y final
	String codigoDeSeguridad="666";
public void guardar(); //metodo abstracto
public void eliminar();
public void modificar();
}
