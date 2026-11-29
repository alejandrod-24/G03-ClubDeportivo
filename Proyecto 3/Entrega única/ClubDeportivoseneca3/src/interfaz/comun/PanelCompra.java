package interfaz.comun;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

import interfaz.principal.VentanaPrincipal;

/**
 * Compra en la tienda o en la cafeteria: catalogo, carrito, bono de torneo o codigo de descuento o puntos
 * (no son acumulables), propina en la cafeteria y aviso de alergenos. Al pagar muestra venta.generarDesglose().
 * El flujo es el de ConsolaBase.comprarEnTienda y comprarEnCafeteria.
 */
public class PanelCompra extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String AGREGAR = "agregar";
	private static final String QUITAR = "quitar";
	private static final String PAGAR = "pagar";

	//Atributos
	private final VentanaPrincipal ventana;
	private final boolean tienda;
	private final boolean permiteCodigo;
	// TODO paso 2.7: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelCompra(VentanaPrincipal ventana, boolean tienda, boolean permiteCodigo) {
		this.ventana = ventana;
		this.tienda = tienda;
		this.permiteCodigo = permiteCodigo;
		// TODO paso 2.7: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Agregar al carrito");
		//   boton.setActionCommand(AGREGAR);
		//   boton.addActionListener(this);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.7: catalogo con club.consultarCatalogoTienda() o club.consultarCatalogoCafeteria() segun 'tienda'
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(AGREGAR)) {
			// TODO paso 2.7: Agregar al carrito
			//   agregar el producto seleccionado del catalogo con la cantidad escogida (Map<String, Integer>)
		} else if (comando.equals(QUITAR)) {
			// TODO paso 2.7: Quitar del carrito
			//   quitar el producto seleccionado del carrito
		} else if (comando.equals(PAGAR)) {
			// TODO paso 2.7: Pagar
			//   club.consultarAlergenos(Map<String, Integer> productosCafeteria)  -> devuelve List<String>
			//   club.comprarEnTienda(Map<String, Integer> articulos, String codigoDescuento, long puntos, String bonoTorneo)  -> devuelve VentaTienda
			//   club.comprarEnCafeteria(Map<String, Integer> productosCafeteria, long puntos, int porcentajePropina, boolean aceptaAlergenos, String bonoTorneo)  -> devuelve VentaCafeteria
			//   club.consultarBonos()  -> devuelve List<BonoDescuento>
		}
	}
}
