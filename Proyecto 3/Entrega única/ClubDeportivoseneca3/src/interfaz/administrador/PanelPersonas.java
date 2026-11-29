package interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import personas.Persona;

/**
 * Personas del club: lista de todas, crear socios, entrenadores y fisioterapeutas, dar de baja y restablecer contrasenas.
 */
public class PanelPersonas extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String CREAR_SOCIO = "crearSocio";
	private static final String CREAR_ENTRENADOR = "crearEntrenador";
	private static final String CREAR_FISIOTERAPEUTA = "crearFisioterapeuta";
	private static final String DAR_DE_BAJA = "darDeBaja";
	private static final String RESTABLECER_CONTRASENA = "restablecerContrasena";

	//Atributos
	private final VentanaAdministrador ventana;
	// TODO paso 2.9: los campos, listas o tablas que necesite este panel
	private JTextField textoNombre;
	private JTextField textoLogin;
	private JTextField textoContrasena;
	private JTextField textoFechaNacimiento;

	//Constructor
	public PanelPersonas(VentanaAdministrador ventana) {
		this.ventana = ventana;
		// TODO paso 2.9: los demas formularios de este panel (cada uno en su caja, con el mismo molde)

		// 1. Los campos
		textoNombre = new JTextField(15);
		textoLogin = new JTextField(15);
		textoContrasena = new JTextField(15);
		textoFechaNacimiento = new JTextField(15);

		// 2. La cuadricula: etiqueta | campo (2 columnas, 5 px de separacion)
		JPanel campos = new JPanel(new GridLayout(0, 2, 5, 5));
		campos.add(new JLabel("Nombre:", SwingConstants.RIGHT));
		campos.add(textoNombre);
		campos.add(new JLabel("Login:", SwingConstants.RIGHT));
		campos.add(textoLogin);
		campos.add(new JLabel("Password:", SwingConstants.RIGHT));
		campos.add(textoContrasena);
		campos.add(new JLabel("Fecha de nacimiento (AAAA-MM-DD):", SwingConstants.RIGHT));
		campos.add(textoFechaNacimiento);

		JButton btnCrearSocio = new JButton("Crear socio");
		btnCrearSocio.setActionCommand(CREAR_SOCIO);
		btnCrearSocio.addActionListener(this);
		JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		filaBotones.add(btnCrearSocio);

		JPanel cajaCrearSocio = new JPanel(new BorderLayout());
		cajaCrearSocio.setBorder(BorderFactory.createTitledBorder("Crear socio"));
		cajaCrearSocio.add(campos, BorderLayout.CENTER);
		cajaCrearSocio.add(filaBotones, BorderLayout.SOUTH);

		setLayout(new BorderLayout());
		add(cajaCrearSocio, BorderLayout.NORTH);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.9: lista de todas las personas con club.getPersonas() (Ver todas las personas)
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(CREAR_SOCIO)) {
			
			String nombre = textoNombre.getText();
			String login = textoLogin.getText();
			String contrasena = textoContrasena.getText();
			String fechaNacimiento = textoFechaNacimiento.getText();

			try {
				LocalDate dateFecha = LocalDate.parse(fechaNacimiento);
				Persona nuevoSocio = ventana.getClub().crearSocio(nombre, login, contrasena, dateFecha);
				ventana.guardar();
				ventana.mostrarMensaje("Creado: " + nuevoSocio);
			} catch (RuntimeException ex) {
				ventana.mostrarError(ex.getMessage());
			}
			
		} else if (comando.equals(CREAR_ENTRENADOR)) {
			// TODO paso 2.9: Crear entrenador
			//   club.crearEntrenador(String nombre, String login, String password)  -> devuelve Entrenador
		} else if (comando.equals(CREAR_FISIOTERAPEUTA)) {
			// TODO paso 2.9: Crear fisioterapeuta
			//   club.crearFisioterapeuta(String nombre, String login, String password)  -> devuelve Fisioterapeuta
		} else if (comando.equals(DAR_DE_BAJA)) {
			// TODO paso 2.9: Dar de baja a una persona
			//   club.darDeBajaPersona(String login)
		} else if (comando.equals(RESTABLECER_CONTRASENA)) {
			// TODO paso 2.9: Restablecer contrasena
			//   club.restablecerPassword(String login, String nuevaPassword)
		}
	}
}
