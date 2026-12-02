package interfaz.login;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import interfaz.comun.Formulario;
import personas.Persona;

/**
 * Registro de estudiantes y externos con su correo (HU-T05). No requiere sesion.
 * Al terminar le muestra al usuario el login que le asigno el Club.
 * Con correo de la universidad queda como estudiante; con cualquier otro, como externo.
 */
public class VentanaRegistro extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones
	private static final String REGISTRAR = "registrar";
	private static final String CANCELAR = "cancelar";

	//Atributos
	private final VentanaLogin ventanaLogin;
	private JTextField textoNombre;
	private JTextField textoCorreo;
	private JPasswordField textoContrasena;

	//Constructor
	public VentanaRegistro(VentanaLogin ventanaLogin) {
		this.ventanaLogin = ventanaLogin;

		textoNombre = new JTextField(15);
		textoCorreo = new JTextField(15);
		textoContrasena = new JPasswordField(15);
		JPanel campos = Formulario.campos();
		Formulario.agregar(campos, "Nombre", textoNombre);
		Formulario.agregar(campos, "Correo", textoCorreo);
		Formulario.agregar(campos, "Contrasena", textoContrasena);
		campos.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

		JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		filaBotones.add(Formulario.boton("Cancelar", CANCELAR, this));
		filaBotones.add(Formulario.boton("Registrarme", REGISTRAR, this));

		setLayout(new BorderLayout());
		add(campos, BorderLayout.CENTER);
		add(filaBotones, BorderLayout.SOUTH);

		setTitle("Registrarme con mi correo");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(420, 220);
		setLocationRelativeTo(ventanaLogin);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(REGISTRAR)) {
			//Si el Club lo rechaza se muestra el motivo y la ventana sigue abierta para corregir
			try {
				Persona persona = ventanaLogin.getClub().registrarseConCorreo(textoNombre.getText().trim(),
						textoCorreo.getText().trim(), new String(textoContrasena.getPassword()));
				ventanaLogin.guardar();
				JOptionPane.showMessageDialog(this, "Registro exitoso como " + persona.getRol()
						+ ".\nSu login es: " + persona.getLogin(), "Club Deportivo Séneca", JOptionPane.INFORMATION_MESSAGE);
				dispose();
			} catch (RuntimeException ex) {
				JOptionPane.showMessageDialog(this, ex.getMessage(), "No se pudo registrar", JOptionPane.ERROR_MESSAGE);
			}
		} else if (comando.equals(CANCELAR)) {
			dispose();
		}
	}
}
