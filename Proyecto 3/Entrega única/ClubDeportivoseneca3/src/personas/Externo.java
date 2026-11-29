package personas;

public class Externo extends Registrado {

	//Constructor
	public Externo(String nombre, String login, String password, String correo) {
		super(nombre, login, password, correo);
	}

	@Override
	public Rol getRol() {
		return Rol.EXTERNO;
	}
}
