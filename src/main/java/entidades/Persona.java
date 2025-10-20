package entidades;
import java.util.Random;
/**
 * Clase que genera objetos genéricos Persona
 */
public abstract class Persona implements Repo {
	private String id="00";
	private String nombre, apellido;
	private Dni dni;
	private byte edad; //-128 y 127
	private static int contador = 0; //pero podría inicializarse con la última entrada de un almacenamiento persistente
/**
 * constructor vacío
 */
	public Persona() {
		contador++;
		this.id+=contador;
	}
/**
 * 
 * @param nombre
 * @param apellido
 * @param dni
 * @param edad
 */
	public Persona(String nombre, String apellido, Dni dni, int edad) {
		contador++;
		this.id+=contador;
		this.nombre = nombre;
		this.apellido = apellido;
		this.dni = dni;
		this.edad = (byte) edad; //transformar de un tipo más grande a otro más chico
	}
	/**
	 * 
	 * @param nombre
	 * @param apellido
	 * @param dni
	 */
	public Persona(String nombre, String apellido, Dni dni) {
		contador++;
		this.id+=contador;
		this.nombre = nombre;
		this.apellido = apellido;
		this.dni = dni;
		this.edad=asignarEdad();
	}
	
	/**
	 * 
	 * @return una edad de tipo valor aleatorio
	 */
	
	
private byte asignarEdad() {
	Random aleatorio = new Random();
	return (byte) (aleatorio.nextInt(4,128)); //número entre 0 y 109
	}
/**
 * 
 * @return edad
 */
	public int getEdad() {
		return edad;
	}
/**
 * 
 * @param edad
 */
	public void setEdad(int edad) {
		this.edad = (byte) edad;
	}

	public String getNombre() {
		return nombre;
	}

	public void setNombre(String nombre) {
		this.nombre = nombre;
	}

	public String getApellido() {
		return apellido;
	}

	public void setApellido(String apellido) {
		this.apellido = apellido;
	}

	public Dni getDni() {
		return dni;
	}

	public void setDni(Dni dni) {
		this.dni = dni;
	}

	@Override
	//final si se incluye no permite sobreescritura de este método en Profesor
	public String toString() {
		return "id= "+id+", nombre=" + nombre + ", apellido=" + apellido + ", dni=" + dni.getTipoDocumento() + "-"
				+ dni.getNumeroDocumento() + ", edad=" + edad + " y es "
				+ (mayorEdad() ? "mayor de edad" : "menor de edad");
	}

	private boolean mayorEdad() {
		return edad >= 18;
	}
	public abstract String mostrarTipoPersona(); 

}
