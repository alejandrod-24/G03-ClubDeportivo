package interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;
import personas.Persona;

/**
 * Personas del club: lista de todas, crear socios, entrenadores y fisioterapeutas, dar de baja y restablecer contrasenas.
 * Al hacer clic en una persona de la lista su login pasa a la caja "Cuenta existente".
 */
public class PanelPersonas extends JPanel implements ActionListener, ListSelectionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String CREAR_SOCIO = "crearSocio";
	private static final String CREAR_ENTRENADOR = "crearEntrenador";
	private static final String CREAR_FISIOTERAPEUTA = "crearFisioterapeuta";
	private static final String DAR_DE_BAJA = "darDeBaja";
	private static final String RESTABLECER_CONTRASENA = "restablecerContrasena";

	//Atributos
	private final VentanaAdministrador ventana;
	private JTextField textoNombre;
	private JTextField textoLogin;
	private JTextField textoContrasena;
	private JTextField textoFechaNacimiento;
	private JTextField textoNombreEmpleado;
	private JTextField textoLoginEmpleado;
	private JTextField textoContrasenaEmpleado;
	private JTextField textoLoginCuenta;
	private JTextField textoNuevaContrasena;
	private DefaultListModel<Persona> modeloPersonas;
	private JList<Persona> listaPersonas;

	//Constructor
	public PanelPersonas(VentanaAdministrador ventana) {
		this.ventana = ventana;

		// Caja: Crear socio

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

		// Caja: Crear empleado (el codigo de descuento lo genera el Club)
		textoNombreEmpleado = new JTextField(15);
		textoLoginEmpleado = new JTextField(15);
		textoContrasenaEmpleado = new JTextField(15);
		JPanel camposEmpleado = Formulario.campos();
		Formulario.agregar(camposEmpleado, "Nombre", textoNombreEmpleado);
		Formulario.agregar(camposEmpleado, "Login", textoLoginEmpleado);
		Formulario.agregar(camposEmpleado, "Password", textoContrasenaEmpleado);
		JPanel cajaCrearEmpleado = Formulario.caja("Crear empleado", camposEmpleado,
				Formulario.boton("Crear fisioterapeuta", CREAR_FISIOTERAPEUTA, this),
				Formulario.boton("Crear entrenador", CREAR_ENTRENADOR, this));

		// Caja: Cuenta existente
		textoLoginCuenta = new JTextField(15);
		textoNuevaContrasena = new JTextField(15);
		JPanel camposCuenta = Formulario.campos();
		Formulario.agregar(camposCuenta, "Login (o clic en la lista)", textoLoginCuenta);
		Formulario.agregar(camposCuenta, "Nueva password", textoNuevaContrasena);
		JPanel cajaCuenta = Formulario.caja("Cuenta existente", camposCuenta,
				Formulario.boton("Dar de baja", DAR_DE_BAJA, this),
				Formulario.boton("Restablecer password", RESTABLECER_CONTRASENA, this));

		// Al centro: la lista de todas las personas
		modeloPersonas = new DefaultListModel<>();
		listaPersonas = new JList<>(modeloPersonas);
		listaPersonas.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listaPersonas.addListSelectionListener(this);
		JPanel cajaLista = new JPanel(new BorderLayout());
		cajaLista.setBorder(BorderFactory.createTitledBorder("Personas del club"));
		cajaLista.add(new JScrollPane(listaPersonas), BorderLayout.CENTER);

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaCrearSocio, cajaCrearEmpleado, cajaCuenta), BorderLayout.WEST);
		add(cajaLista, BorderLayout.CENTER);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	@Override
	public void actualizar() {
		modeloPersonas.clear();
		for (Persona p : ventana.getClub().getPersonas()) {
			modeloPersonas.addElement(p);
		}
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		String loginCuenta = textoLoginCuenta.getText().trim();
		try {
			if (comando.equals(CREAR_SOCIO)) {
				LocalDate fecha = Formulario.leerFecha(textoFechaNacimiento.getText());
				Persona nuevoSocio = ventana.getClub().crearSocio(textoNombre.getText(), textoLogin.getText(),
						textoContrasena.getText(), fecha);
				terminar("Creado: " + nuevoSocio);
			} else if (comando.equals(CREAR_ENTRENADOR)) {
				Persona entrenador = ventana.getClub().crearEntrenador(textoNombreEmpleado.getText(),
						textoLoginEmpleado.getText(), textoContrasenaEmpleado.getText());
				terminar("Creado: " + entrenador);
			} else if (comando.equals(CREAR_FISIOTERAPEUTA)) {
				Persona fisio = ventana.getClub().crearFisioterapeuta(textoNombreEmpleado.getText(),
						textoLoginEmpleado.getText(), textoContrasenaEmpleado.getText());
				terminar("Creado: " + fisio);
			} else if (comando.equals(DAR_DE_BAJA)) {
				int respuesta = JOptionPane.showConfirmDialog(this, "Dar de baja a " + loginCuenta
						+ "? Ya no podra iniciar sesion (su historial se conserva).", "Dar de baja", JOptionPane.YES_NO_OPTION);
				if (respuesta == JOptionPane.YES_OPTION) {
					ventana.getClub().darDeBajaPersona(loginCuenta);
					terminar(loginCuenta + " quedo dado de baja");
				}
			} else if (comando.equals(RESTABLECER_CONTRASENA)) {
				ventana.getClub().restablecerPassword(loginCuenta, textoNuevaContrasena.getText());
				textoNuevaContrasena.setText("");
				terminar("Password de " + loginCuenta + " restablecida");
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private void terminar(String mensaje) {
		ventana.guardar();
		actualizar();
		ventana.mostrarMensaje(mensaje);
	}

	//Al escoger a alguien de la lista, su login queda listo para darlo de baja o cambiarle la contrasena
	@Override
	public void valueChanged(ListSelectionEvent e) {
		Persona seleccionada = listaPersonas.getSelectedValue();
		if (!e.getValueIsAdjusting() && seleccionada != null) {
			textoLoginCuenta.setText(seleccionada.getLogin());
		}
	}
}
