package entidades;

import java.util.Arrays;

public class Alumno extends Persona {
	private String[] cursos;

	/**
	 * 
	 */
	public Alumno() {
		super();
	}

	/**
	 * @param nombre
	 * @param apellido
	 * @param documento
	 * @param fechaNacimiento
	 * @param cursos
	 */
	public Alumno(String nombre, String apellido, Dni documento, int edad, String[] cursos) {
		super(nombre, apellido, documento, edad);
		this.cursos = cursos;
	}

	@Override
	public String toString() {
		return "Alumno [toString()=" + super.toString() + ", cursos=" + Arrays.toString(cursos) + "]";
	}

	public String[] getCursos() {
		return cursos;
	}

	public void setCursos(String[] cursos) {
		this.cursos = cursos;
	}

	@Override
	public String mostrarTipoPersona() {
		return getNombre() + " " + getApellido() + " es Alumno";
	}

	@Override
	public void guardar() {
		System.out.println("Se ha guardado correctamente el Alumno");

	}

	@Override
	public void eliminar() {
		System.out.println("Se ha eliminado correctamente el Alumno");

	}

	@Override
	public void modificar() {
		System.out.println("Se ha modificado correctamente el Alumno");

	}
}

