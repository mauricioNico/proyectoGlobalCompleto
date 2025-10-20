package entidades;
/**
 * Para generar atributos de tipo DNI en la clase Persona
 */
public final class Dni {
	private String tipoDocumento;
	private int numeroDocumento;

	/**
	 * Constructor con parámetros 
	 * @param tipoDocumento (DNI, LC, LE)
	 * @param numeroDocumento es el entero que representa el documento del usuario
	 */
	public Dni(String tipoDocumento, int numeroDocumento) {
		super();
		this.tipoDocumento = tipoDocumento;
		this.numeroDocumento = numeroDocumento;
	}
/**
 * getter
 * @return el atributo tipo de documento
 */
	public String getTipoDocumento() {
		return tipoDocumento;
	}
/**
 * 
 * @param tipoDocumento
 */
	public void setTipoDocumento(String tipoDocumento) {
		this.tipoDocumento = tipoDocumento;
	}
/**
 * getter
 * @return número de documento
 */
	public int getNumeroDocumento() {
		return numeroDocumento;
	}
/**
 * 
 * @param numeroDocumento
 */
	public void setNumeroDocumento(int numeroDocumento) {
		this.numeroDocumento = numeroDocumento;
	}
}
