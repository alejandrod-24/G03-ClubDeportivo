package interfaz.administrador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Catalogo de la tienda y la cafeteria, inventario por ubicacion y sugerencias de los empleados.
 */
public class PanelInventario extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String CREAR_ARTICULO = "crearArticulo";
	private static final String CREAR_PRODUCTO_CAFETERIA = "crearProductoCafeteria";
	private static final String CAMBIAR_PRECIO = "cambiarPrecio";
	private static final String DESACTIVAR_PRODUCTO = "desactivarProducto";
	private static final String REABASTECER = "reabastecer";
	private static final String MOVER = "mover";
	private static final String APROBAR_SUGERENCIA = "aprobarSugerencia";
	private static final String RECHAZAR_SUGERENCIA = "rechazarSugerencia";

	//Atributos
	private final VentanaAdministrador ventana;
	// TODO paso 2.9: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelInventario(VentanaAdministrador ventana) {
		this.ventana = ventana;
		// TODO paso 2.9: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Crear articulo de la tienda");
		//   boton.setActionCommand(CREAR_ARTICULO);
		//   boton.addActionListener(this);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.9: inventario con club.consultarInventario() y sugerencias con club.getSugerencias()
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(CREAR_ARTICULO)) {
			// TODO paso 2.9: Crear articulo de la tienda
			//   club.crearArticulo(String nombre, String categoria, long precio)  -> devuelve ArticuloDeportivo
		} else if (comando.equals(CREAR_PRODUCTO_CAFETERIA)) {
			// TODO paso 2.9: Crear producto de la cafeteria
			//   club.crearProductoCafeteria(String nombre, long precio, boolean bebidaCaliente, List<String> alergenos)  -> devuelve ProductoCafeteria
		} else if (comando.equals(CAMBIAR_PRECIO)) {
			// TODO paso 2.9: Cambiar precio de un producto
			//   club.cambiarPrecioProducto(String nombre, long nuevoPrecio)
		} else if (comando.equals(DESACTIVAR_PRODUCTO)) {
			// TODO paso 2.9: Desactivar producto
			//   club.desactivarProducto(String nombre)
		} else if (comando.equals(REABASTECER)) {
			// TODO paso 2.9: Reabastecer la tienda
			//   club.reabastecerTienda(String articulo, int cantidad)
		} else if (comando.equals(MOVER)) {
			// TODO paso 2.9: Mover articulos entre ubicaciones
			//   club.moverArticulo(String articulo, String origen, String destino, int cantidad)
		} else if (comando.equals(APROBAR_SUGERENCIA)) {
			// TODO paso 2.9: Aprobar la sugerencia seleccionada
			//   club.aprobarSugerencia(String id)  -> devuelve Producto
		} else if (comando.equals(RECHAZAR_SUGERENCIA)) {
			// TODO paso 2.9: Rechazar la sugerencia seleccionada
			//   club.rechazarSugerencia(String id)
		}
	}
}
