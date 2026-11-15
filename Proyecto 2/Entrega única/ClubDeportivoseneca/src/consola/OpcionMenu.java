package consola;

/**
 * Una opcion de un menu: la seccion donde se muestra, el texto y lo que hace al elegirla.
 */
public class OpcionMenu {

	//Atributos
	private final String seccion;
	private final String texto;
	private final Runnable accion;

	//Constructor
	public OpcionMenu(String seccion, String texto, Runnable accion) {
		this.seccion = seccion;
		this.texto = texto;
		this.accion = accion;
	}

	//Getters
	public String getSeccion() {
		return seccion;
	}

	public String getTexto() {
		return texto;
	}

	public Runnable getAccion() {
		return accion;
	}
}
