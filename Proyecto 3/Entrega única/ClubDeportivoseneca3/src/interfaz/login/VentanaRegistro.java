package interfaz.login;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;

/**
 * Registro de estudiantes y externos con su correo (HU-T05). No requiere sesion.
 * Al terminar le muestra al usuario el login que le asigno el Club.
 */
public class VentanaRegistro extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones
	private static final String REGISTRAR = "registrar";
	private static final String CANCELAR = "cancelar";

	//Atributos
	private final VentanaLogin ventanaLogin;
	// TODO paso 2.5: campos de nombre, correo y contrasena

	//Constructor
	public VentanaRegistro(VentanaLogin ventanaLogin) {
		this.ventanaLogin = ventanaLogin;
		// TODO paso 2.5: armar la ventana con los campos y los botones Registrarme y Cancelar
		setTitle("Registrarme con mi correo");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(420, 260);
		setLocationRelativeTo(ventanaLogin);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(REGISTRAR)) {
			// TODO paso 2.5: ventanaLogin.getClub().registrarseConCorreo(nombre, correo, password);
			//   mostrar el login asignado (persona.getLogin()), guardar (ventanaLogin.guardar()) y cerrar.
			//   Si el Club lanza una excepcion, mostrar el mensaje y no cerrar.
		} else if (comando.equals(CANCELAR)) {
			dispose();
		}
	}
}
