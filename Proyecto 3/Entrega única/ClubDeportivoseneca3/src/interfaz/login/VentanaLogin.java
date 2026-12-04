package interfaz.login;

import java.awt.BorderLayout;

import javax.swing.JFrame;
import javax.swing.JOptionPane;

import global.Club;
import interfaz.administrador.VentanaAdministrador;
import interfaz.empleado.VentanaEmpleado;
import interfaz.jugador.VentanaJugador;
import interfaz.principal.PanelReloj;
import persistencia.Persistencia;
import personas.Administrador;
import personas.Empleado;
import personas.Persona;
import personas.Registrado;
import personas.Socio;

/**
 * Primera ventana de la aplicacion y punto de entrada (main). Tiene el mundo (el Club) y la persistencia.
 * Cuando alguien inicia sesion, abre la ventana que corresponde a su rol y se esconde;
 * cuando esa ventana cierra sesion, esta ventana vuelve a aparecer.
 *
 * Ejecutar desde la carpeta del proyecto (para que encuentre datos/):  java -cp bin interfaz.login.VentanaLogin
 */
public class VentanaLogin extends JFrame {

	private static final long serialVersionUID = 1L;

	//Atributos
	private final Club club;
	private final Persistencia persistencia;
	private PanelLogin pLogin;
	private PanelReloj pReloj;
	private VentanaRegistro ventanaRegistro;

	//Constructor
	public VentanaLogin(Club club, Persistencia persistencia) {
		this.club = club;
		this.persistencia = persistencia;
		setLayout(new BorderLayout());

		pLogin = new PanelLogin(this);
		add(pLogin, BorderLayout.CENTER);
		pReloj = new PanelReloj(this);
		add(pReloj, BorderLayout.SOUTH);

		setTitle("Club Deportivo Séneca — Iniciar sesión");
		setDefaultCloseOperation(EXIT_ON_CLOSE);
		pack();
		setLocationRelativeTo(null);
	}

	//Metodos

	public void iniciarSesion(String login, String password) {
	    try {
	        Persona usuario = club.iniciarSesion(login, password);
	        abrirVentanaDelRol(usuario);
	        setVisible(false);
	    } catch (RuntimeException e) {
	        JOptionPane.showMessageDialog(this, e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
	    }
	}
		
		

	private void abrirVentanaDelRol(Persona usuario) {
	    if (usuario instanceof Administrador) {
	        VentanaAdministrador ventana = new VentanaAdministrador(this);
	        ventana.iniciar();
	    } else if (usuario instanceof Empleado) {
	        VentanaEmpleado ventana = new VentanaEmpleado(this);
	        ventana.iniciar();
	    } else if (usuario instanceof Socio || usuario instanceof Registrado) {
	        VentanaJugador ventana = new VentanaJugador(this);
	        ventana.iniciar();
	    }
	}

	//Si la ventana de registro ya esta abierta solo la trae al frente (como mostrarVetanaNuevoRestaurante del Taller 6)
	public void mostrarVentanaRegistro() {
		if (ventanaRegistro == null || !ventanaRegistro.isDisplayable()) {
			ventanaRegistro = new VentanaRegistro(this);
		}
		ventanaRegistro.setVisible(true);
		ventanaRegistro.toFront();
	}

	public void volver() {
		pReloj.actualizar();
		setVisible(true);
	}

	public void guardar() {
		try {
			persistencia.salvar(club);
		} catch (RuntimeException e) {
			JOptionPane.showMessageDialog(this, e.getMessage(), "No se pudo guardar", JOptionPane.ERROR_MESSAGE);
		}
	}

	public Club getClub() {
		return club;
	}

	public Persistencia getPersistencia() {
		return persistencia;
	}

	public static void main(String[] args) {
		Persistencia persistencia = new Persistencia();
		Club club = persistencia.cargarOCrear();
		new VentanaLogin(club, persistencia).setVisible(true);
	}
}
