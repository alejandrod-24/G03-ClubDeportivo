package personas;

/**
 * Persona que se registra con su correo para participar en los torneos internos:
 * estudiantes de la universidad o personas externas al club.
 */
public abstract class Registrado extends Persona {

	public static final String DOMINIO_UNIVERSIDAD = "uniandes.edu.co";

	//Atributos
	private final String correo;

	//Constructor
	protected Registrado(String nombre, String login, String password, String correo) {
		super(nombre, login, password);
		if (!esCorreoValido(correo)) {
			throw new IllegalArgumentException("El correo '" + correo + "' no tiene formato usuario@dominio");
		}
		this.correo = correo.toLowerCase();
	}

	//Getters
	public String getCorreo() {
		return correo;
	}

	//Metodos
	//usuario@dominio.algo, sin espacios, sin ';' y con una sola @
	public static boolean esCorreoValido(String correo) {
		return correo != null && correo.matches("[^@\\s;]+@[^@\\s;]+\\.[^@\\s;]+");
	}

	public static boolean esCorreoUniversidad(String correo) {
		return correo.toLowerCase().endsWith("@" + DOMINIO_UNIVERSIDAD);
	}
}
