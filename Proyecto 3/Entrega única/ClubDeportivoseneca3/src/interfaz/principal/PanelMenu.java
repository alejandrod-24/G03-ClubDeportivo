package interfaz.principal;

import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;

public class PanelMenu extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Atributos
	private final VentanaPrincipal ventana;

	//Constructor
	public PanelMenu(VentanaPrincipal ventana) {
		this.ventana = ventana;

		setLayout(new GridLayout(0,1));
	}

	public void agregarSeccion(String nombre) {
		JPanel filaNombre = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filaNombre.add(new JLabel(nombre));
		add(filaNombre);
		
	}

	public void agregarBoton(String nombrePantalla) {
		JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		JButton btnName = new JButton(nombrePantalla);
		filaBotones.add(btnName);
		btnName.setActionCommand(nombrePantalla);
		btnName.addActionListener(this);
		add(filaBotones);
		
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		ventana.mostrarPanel(e.getActionCommand());
	}
}
