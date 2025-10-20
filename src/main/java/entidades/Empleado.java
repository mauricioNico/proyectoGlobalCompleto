package entidades;

import java.time.LocalDate;

public abstract class Empleado extends Persona {
	private LocalDate fechaCargo;
	private Float sueldo;

	public Empleado() {
		super();
	}

	/**
	 * @param nombre
	 * @param apellido
	 * @param documento
	 * @param fechaNacimiento
	 * @param fechaCargo
	 * @param sueldo
	 */
	public Empleado(String nombre, String apellido, Dni documento, int edad, LocalDate fechaCargo,
			Float sueldo) {
		super(nombre, apellido, documento, edad);
		this.fechaCargo = fechaCargo;
		this.sueldo = sueldo;
	}

	@Override
	public String toString() {
		return "Empleado [toString()=" + super.toString() + ", fechaCargo=" + fechaCargo + ", sueldo=" + sueldo + "]";
	}

	public LocalDate getFechaCargo() {
		return fechaCargo;
	}

	public void setFechaCargo(LocalDate fechaCargo) {
		this.fechaCargo = fechaCargo;
	}

	public Float getSueldo() {
		return sueldo;
	}

	public void setSueldo(Float sueldo) {
		this.sueldo = sueldo;
	}

}

