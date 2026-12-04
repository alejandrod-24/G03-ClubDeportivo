package interfaz.principal;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.HashMap;
import java.util.Map;

import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import global.Club;
import interfaz.login.VentanaLogin;
import personas.Persona;

public abstract class VentanaPrincipal extends JFrame {

	private static final long serialVersionUID = 1L;

	//Atributos
	protected final Club club;
	protected final Persona usuario;
	private final VentanaLogin ventanaLogin;
	private PanelEncabezado pEncabezado;
	private PanelMenu pMenu;
	private JPanel pContenido;
	private PanelReloj pReloj;
	private CardLayout carta;
	private String primerPanel;
	private String panelActual;
	//Cada pantalla por su nombre, para poder actualizarla al mostrarla
	private Map<String, JPanel> paneles;

	//Constructor
	protected VentanaPrincipal(VentanaLogin ventanaLogin, String nombre) {
		this.ventanaLogin = ventanaLogin;
		this.club = ventanaLogin.getClub();
		this.usuario = club.getUsuarioActual();
		setLayout(new BorderLayout());

		pEncabezado = new PanelEncabezado(this, nombre);
		add(pEncabezado, BorderLayout.NORTH);
		pMenu = new PanelMenu(this);
		add(pMenu, BorderLayout.WEST);
		
		carta = new CardLayout();
		pContenido = new JPanel(carta);
		paneles = new HashMap<>();
		add(pContenido, BorderLayout.CENTER);
		
		pReloj = new PanelReloj(this);
		add(pReloj, BorderLayout.SOUTH);

		setTitle("Club Deportivo Séneca — " + nombre);
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		
		addWindowListener(new WindowAdapter() {
			@Override
			public void windowClosing(WindowEvent e) {
				guardar();
				System.exit(0);
			}
		});
		
		setSize(1100, 720);
		setLocationRelativeTo(null);
	}

	// ============================================================
	// Lo que define cada ventana
	// ============================================================

	//Cada ventana agrega aqui sus pantallas con agregarSeccion y agregarPanel (como armarMenu en las consolas)
	protected abstract void armarPaneles();

	//Se llama despues del constructor: no se llama a armarPaneles desde el constructor de esta clase porque
	//la subclase todavia no habria terminado de construirse
	public void iniciar() {
		armarPaneles();
		
		mostrarPanel(primerPanel);
		
		setVisible(true);
	}

	// ============================================================
	// Pantallas
	// ============================================================

	protected void agregarSeccion(String nombre) {
		pMenu.agregarSeccion(nombre);
	}

	protected void agregarPanel(String nombre, JPanel panel) {
		pContenido.add(nombre, panel);
		paneles.put(nombre, panel);
		pMenu.agregarBoton(nombre);
	
		if (primerPanel == null) {
			primerPanel = nombre;
		}
	}

	//Si el panel es Actualizable, primero le pide los datos frescos al club
	public void mostrarPanel(String nombre) {
		JPanel panel = paneles.get(nombre);
		if (panel instanceof Actualizable) {
			((Actualizable) panel).actualizar();
		}
		carta.show(pContenido, nombre);
		panelActual = nombre;
		pReloj.actualizar();
	}

	public void actualizarPanelActual() {
		if (panelActual != null) {
			mostrarPanel(panelActual);
		}
	}

	// ============================================================
	// Servicios para los paneles
	// ============================================================

	public Club getClub() {
		return club;
	}

	public Persona getUsuario() {
		return usuario;
	}

	public void guardar() {
		ventanaLogin.guardar();
	}

	public void cerrarSesion() {
		club.cerrarSesion();
		
		guardar();
		
		dispose();
		
		ventanaLogin.volver();
	}

	public void mostrarMensaje(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "Club Deportivo Séneca", JOptionPane.INFORMATION_MESSAGE);
	}

	public void mostrarError(String mensaje) {
		JOptionPane.showMessageDialog(this, mensaje, "No se pudo completar", JOptionPane.ERROR_MESSAGE);
	}

	//Para que los paneles no queden sin usar mientras se llena el esqueleto
	protected PanelReloj getReloj() {
		return pReloj;
	}

	protected JPanel getContenido() {
		return pContenido;
	}

	protected PanelEncabezado getEncabezado() {
		return pEncabezado;
	}
}
