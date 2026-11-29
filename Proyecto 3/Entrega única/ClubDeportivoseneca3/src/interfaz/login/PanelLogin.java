package interfaz.login;

import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

/**
 * Campos de login y contrasena, y los botones para entrar y para registrarse.
 * Muestra tambien los usuarios de ejemplo (admin/admin123, carlos/carlos123, ana/1234...).
 */
public class PanelLogin extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones
	private static final String ENTRAR = "entrar";
	private static final String REGISTRARSE = "registrarse";

	//Atributos
	private final VentanaLogin ventana;

	private JTextField textoLogin;
	private JPasswordField contrasena;
	
	private JButton btnLogin;
	private JButton btnRegistro;
	

	//Constructor
	public PanelLogin(VentanaLogin ventana) {
		this.ventana = ventana;
	
		textoLogin = new JTextField(15);
		textoLogin.setBounds(79, 5, 190, 26);
		JPanel filaLogin = new JPanel();
		filaLogin.setBounds(0, 0, 450, 45);
		filaLogin.setLayout(null);
		JLabel label = new JLabel("Login: ");
		label.setBounds(5, 10, 43, 16);
		filaLogin.add(label);
		filaLogin.add(textoLogin);
		
		contrasena = new JPasswordField(15);
		JPanel filaPassword = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filaPassword.setBounds(0, 45, 450, 36);
		filaPassword.add(new JLabel("Password: "));
		filaPassword.add(contrasena);
		
		
		btnLogin = new JButton("Login");
		JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.CENTER));
		filaBotones.setBounds(0, 84, 335, 36);
		filaBotones.add(btnLogin);
		btnLogin.setActionCommand(ENTRAR);
		btnLogin.addActionListener(this);
		
		btnRegistro = new JButton("Registrarse");
		filaBotones.add(btnRegistro);
		btnRegistro.setActionCommand(REGISTRARSE);
		btnRegistro.addActionListener(this);
		setLayout(null);
		add(filaLogin);
		add(filaPassword);
		add(filaBotones);
		
		setPreferredSize(new Dimension(350, 120));
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(ENTRAR)) {
			
			String compararLogin = textoLogin.getText();
			char[] compararPass = contrasena.getPassword();
			
			String contrasenaFinal = new String(compararPass);
			
			ventana.iniciarSesion(compararLogin, contrasenaFinal);
			
		} else if (comando.equals(REGISTRARSE)) {
			ventana.mostrarVentanaRegistro();
		}
	}
}
