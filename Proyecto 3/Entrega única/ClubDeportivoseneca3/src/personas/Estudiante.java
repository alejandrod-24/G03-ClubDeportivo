package personas;

public class Estudiante extends Registrado {

	//Constructor
	public Estudiante(String nombre, String login, String password, String correo) {
		super(nombre, login, password, correo);
	}

	@Override
	public Rol getRol() {
		return Rol.ESTUDIANTE;
	}
}
