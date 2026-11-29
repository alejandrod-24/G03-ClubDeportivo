package interfaz.principal;

import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

import personas.Persona;
import personas.Rol;


public class PanelEncabezado extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones
	private static final String CERRAR_SESION = "cerrarSesion";

	//Atributos
	private final VentanaPrincipal ventana;
	
	private JButton btnLogout;

	//Constructor
	public PanelEncabezado(VentanaPrincipal ventana, String nombre) {
		this.ventana = ventana;

		JPanel filaPrincipal = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filaPrincipal.add(new JLabel(nombre));
		
		Persona persona = ventana.getUsuario();
		Rol rol = persona.getRol();
		String nombreUsuario = persona.getNombre();
		String usuario = nombreUsuario + " " + "(" + rol + ")";
		
		filaPrincipal.add(new JLabel(usuario));
		
		btnLogout = new JButton("Cerrar sesion");
		filaPrincipal.add(btnLogout);
		btnLogout.setActionCommand(CERRAR_SESION);
		btnLogout.addActionListener(this);
		
		setLayout(new GridLayout(1,1));
		add(filaPrincipal);
		
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(CERRAR_SESION)) {
			ventana.cerrarSesion();
		}
	}
}
