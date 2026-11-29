package interfaz.comun;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

import interfaz.principal.VentanaPrincipal;

/**
 * Puntos de fidelidad, compras, bonos de descuento, codigo de descuento del empleado y la bebida caliente.
 * Cada ventana muestra solo los botones que le aplican (por ejemplo, el codigo solo para empleados).
 */
public class PanelPuntosYBonos extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String PUNTOS = "puntos";
	private static final String BONOS = "bonos";
	private static final String CODIGO_DESCUENTO = "codigoDescuento";
	private static final String TERMINE_BEBIDA = "termineBebida";

	//Atributos
	private final VentanaPrincipal ventana;
	// TODO paso 2.7: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelPuntosYBonos(VentanaPrincipal ventana) {
		this.ventana = ventana;
		// TODO paso 2.7: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Mis puntos y compras");
		//   boton.setActionCommand(PUNTOS);
		//   boton.addActionListener(this);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.7: refrescar listas o combos si el panel tiene
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(PUNTOS)) {
			// TODO paso 2.7: Mis puntos y compras
			//   club.consultarPuntos()  -> devuelve String
		} else if (comando.equals(BONOS)) {
			// TODO paso 2.7: Mis bonos de descuento
			//   club.consultarBonos()  -> devuelve List<BonoDescuento>
		} else if (comando.equals(CODIGO_DESCUENTO)) {
			// TODO paso 2.7: Mi codigo de descuento (empleados)
			//   club.consultarCodigoDescuento()  -> devuelve String
		} else if (comando.equals(TERMINE_BEBIDA)) {
			// TODO paso 2.7: Ya termine mi bebida caliente (socios)
			//   club.declararFinBebidaCaliente()
		}
	}
}
