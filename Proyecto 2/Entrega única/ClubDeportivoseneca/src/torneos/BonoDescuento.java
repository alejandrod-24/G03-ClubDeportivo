package torneos;

import personas.Persona;

/**
 * Bono que gana el campeon de un torneo recreativo. Se usa una sola vez en la tienda o la cafeteria
 * y no es acumulable con otros descuentos.
 */
public class BonoDescuento {

	//Atributos
	private final String codigoTorneo;
	private final Persona titular;
	private final int porcentaje;
	private boolean usado;

	//Constructor
	public BonoDescuento(String codigoTorneo, Persona titular, int porcentaje) {
		this.codigoTorneo = codigoTorneo;
		this.titular = titular;
		this.porcentaje = porcentaje;
		this.usado = false;
	}

	//Getters
	public String getCodigoTorneo() {
		return codigoTorneo;
	}

	public Persona getTitular() {
		return titular;
	}

	public int getPorcentaje() {
		return porcentaje;
	}

	public boolean estaDisponible() {
		return !usado;
	}

	//Metodos
	public void usar() {
		if (usado) {
			throw new IllegalStateException("El bono del torneo " + codigoTorneo + " ya fue usado");
		}
		usado = true;
	}

	@Override
	public String toString() {
		return "Bono del " + porcentaje + "% ganado en " + codigoTorneo + " - " + (usado ? "usado" : "disponible");
	}
}
