package interfaz.comun;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import interfaz.principal.Actualizable;
import interfaz.principal.VentanaPrincipal;
import personas.Empleado;
import personas.Persona;
import personas.Socio;

/**
 * Puntos de fidelidad, compras, bonos de descuento, codigo de descuento del empleado y la bebida caliente.
 * Cada ventana muestra solo los botones que le aplican (por ejemplo, el codigo solo para empleados).
 */
public class PanelPuntosYBonos extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String PUNTOS = "puntos";
	private static final String BONOS = "bonos";
	private static final String CODIGO_DESCUENTO = "codigoDescuento";
	private static final String TERMINE_BEBIDA = "termineBebida";

	//Atributos
	private final VentanaPrincipal ventana;
	private JTextArea areaResultados;

	//Constructor
	public PanelPuntosYBonos(VentanaPrincipal ventana) {
		this.ventana = ventana;
		areaResultados = Formulario.areaResultados();
		Persona usuario = ventana.getUsuario();

		JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filaBotones.add(Formulario.boton("Mis puntos y compras", PUNTOS, this));
		filaBotones.add(Formulario.boton("Mis bonos de descuento", BONOS, this));
		if (usuario instanceof Empleado) {
			filaBotones.add(Formulario.boton("Mi codigo de descuento", CODIGO_DESCUENTO, this));
		}
		if (usuario instanceof Socio) {
			filaBotones.add(Formulario.boton("Ya termine mi bebida caliente", TERMINE_BEBIDA, this));
		}

		setLayout(new BorderLayout());
		add(filaBotones, BorderLayout.NORTH);
		add(new JScrollPane(areaResultados), BorderLayout.CENTER);
	}

	//Al abrir la pantalla se muestran los puntos
	@Override
	public void actualizar() {
		try {
			areaResultados.setText(ventana.getClub().consultarPuntos());
		} catch (RuntimeException ex) {
			areaResultados.setText(ex.getMessage());
		}
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		try {
			if (comando.equals(PUNTOS)) {
				areaResultados.setText(ventana.getClub().consultarPuntos());
			} else if (comando.equals(BONOS)) {
				areaResultados.setText(Formulario.textoDe("Mis bonos de descuento:", ventana.getClub().consultarBonos()));
			} else if (comando.equals(CODIGO_DESCUENTO)) {
				areaResultados.setText("Su codigo de descuento: " + ventana.getClub().consultarCodigoDescuento()
						+ "\nDa 8% a los socios que lo usen en la tienda; usted tiene 15% automatico.");
			} else if (comando.equals(TERMINE_BEBIDA)) {
				ventana.getClub().declararFinBebidaCaliente();
				ventana.guardar();
				ventana.mostrarMensaje("Listo: ya puede entrar a las instalaciones techadas de padel y tenis de mesa");
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}
}
