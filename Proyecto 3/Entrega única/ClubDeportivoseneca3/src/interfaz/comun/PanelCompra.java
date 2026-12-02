package interfaz.comun;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import comercio.Producto;
import comercio.Venta;
import interfaz.principal.Actualizable;
import interfaz.principal.VentanaPrincipal;
import torneos.BonoDescuento;

/**
 * Compra en la tienda o en la cafeteria: catalogo, carrito, bono de torneo o codigo de descuento o puntos
 * (no son acumulables), propina en la cafeteria y aviso de alergenos. Al pagar muestra venta.generarDesglose().
 * El flujo es el de ConsolaBase.comprarEnTienda y comprarEnCafeteria.
 *
 * Tres columnas: el catalogo, el carrito con las opciones de pago, y el recibo de la ultima compra.
 */
public class PanelCompra extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String AGREGAR = "agregar";
	private static final String QUITAR = "quitar";
	private static final String PAGAR = "pagar";

	//Primera opcion del combo de bonos
	private static final String SIN_BONO = "Sin bono";

	//Atributos
	private final VentanaPrincipal ventana;
	private final boolean tienda;
	private final boolean permiteCodigo;
	private DefaultListModel<Producto> modeloCatalogo;
	private JList<Producto> listaCatalogo;
	private JTextField textoCantidad;
	//El carrito: nombre del producto -> cantidad (es lo que reciben los metodos de compra del Club)
	private Map<String, Integer> carrito;
	private DefaultListModel<String> modeloCarrito;
	private JList<String> listaCarrito;
	private JComboBox<String> comboBono;
	private JTextField textoCodigo;
	private JTextField textoPuntos;
	private JTextField textoPropina;
	private JTextArea areaRecibo;

	//Constructor
	public PanelCompra(VentanaPrincipal ventana, boolean tienda, boolean permiteCodigo) {
		this.ventana = ventana;
		this.tienda = tienda;
		this.permiteCodigo = permiteCodigo;
		carrito = new LinkedHashMap<>();

		// Columna 1: catalogo y cantidad
		modeloCatalogo = new DefaultListModel<>();
		listaCatalogo = new JList<>(modeloCatalogo);
		listaCatalogo.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		textoCantidad = new JTextField("1", 8);
		JPanel camposCantidad = Formulario.campos();
		Formulario.agregar(camposCantidad, "Cantidad", textoCantidad);
		JPanel abajoCatalogo = Formulario.caja("Producto seleccionado", camposCantidad,
				Formulario.boton("Agregar al carrito", AGREGAR, this));
		JPanel columnaCatalogo = new JPanel(new BorderLayout());
		columnaCatalogo.setBorder(BorderFactory.createTitledBorder(tienda ? "Tienda" : "Cafeteria"));
		columnaCatalogo.add(new JScrollPane(listaCatalogo), BorderLayout.CENTER);
		columnaCatalogo.add(abajoCatalogo, BorderLayout.SOUTH);

		// Columna 2: carrito y opciones de pago
		modeloCarrito = new DefaultListModel<>();
		listaCarrito = new JList<>(modeloCarrito);
		listaCarrito.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		comboBono = new JComboBox<>();
		textoCodigo = new JTextField(8);
		textoPuntos = new JTextField("0", 8);
		textoPropina = new JTextField("10", 8);
		JPanel camposPago = Formulario.campos();
		Formulario.agregar(camposPago, "Bono", comboBono);
		if (permiteCodigo) {
			Formulario.agregar(camposPago, "Codigo empleado", textoCodigo);
		}
		Formulario.agregar(camposPago, "Puntos", textoPuntos);
		if (!tienda) {
			Formulario.agregar(camposPago, "Propina %", textoPropina);
		}
		//Bono, codigo y puntos no son acumulables: si se usan dos, el Club rechaza la compra y dice por que
		JPanel abajoCarrito = Formulario.caja("Pago", camposPago,
				Formulario.boton("Quitar del carrito", QUITAR, this),
				Formulario.boton("Pagar", PAGAR, this));
		JPanel columnaCarrito = new JPanel(new BorderLayout());
		columnaCarrito.setBorder(BorderFactory.createTitledBorder("Carrito"));
		columnaCarrito.add(new JScrollPane(listaCarrito), BorderLayout.CENTER);
		columnaCarrito.add(abajoCarrito, BorderLayout.SOUTH);

		// Columna 3: recibo
		areaRecibo = Formulario.areaResultados();
		JPanel columnaRecibo = new JPanel(new BorderLayout());
		columnaRecibo.setBorder(BorderFactory.createTitledBorder("Recibo"));
		columnaRecibo.add(new JScrollPane(areaRecibo), BorderLayout.CENTER);

		setLayout(new GridLayout(1, 3, 5, 5));
		add(columnaCatalogo);
		add(columnaCarrito);
		add(columnaRecibo);
	}

	//Catalogo (las existencias cambian con cada compra) y bonos disponibles del usuario
	@Override
	public void actualizar() {
		modeloCatalogo.clear();
		try {
			List<? extends Producto> catalogo = tienda ? ventana.getClub().consultarCatalogoTienda()
					: ventana.getClub().consultarCatalogoCafeteria();
			for (Producto p : catalogo) {
				modeloCatalogo.addElement(p);
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}

		comboBono.removeAllItems();
		comboBono.addItem(SIN_BONO);
		try {
			for (BonoDescuento b : ventana.getClub().consultarBonos()) {
				if (b.estaDisponible()) {
					comboBono.addItem(b.getCodigoTorneo());
				}
			}
		} catch (IllegalStateException ex) {
			//Este usuario no tiene bonos (por ejemplo un empleado sin torneos): solo queda "Sin bono"
		}
	}

	private void mostrarCarrito() {
		modeloCarrito.clear();
		for (String nombre : carrito.keySet()) {
			modeloCarrito.addElement(carrito.get(nombre) + " x " + nombre);
		}
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		try {
			if (comando.equals(AGREGAR)) {
				agregar();
			} else if (comando.equals(QUITAR)) {
				int indice = listaCarrito.getSelectedIndex();
				if (indice < 0) {
					throw new IllegalStateException("Seleccione un producto del carrito");
				}
				//El carrito se muestra en el mismo orden que el mapa
				String nombre = (String) carrito.keySet().toArray()[indice];
				carrito.remove(nombre);
				mostrarCarrito();
			} else if (comando.equals(PAGAR)) {
				pagar();
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private void agregar() {
		Producto producto = listaCatalogo.getSelectedValue();
		if (producto == null) {
			throw new IllegalStateException("Seleccione un producto del catalogo");
		}
		int cantidad = Formulario.leerEntero(textoCantidad.getText(), "La cantidad");
		if (cantidad <= 0) {
			throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
		}
		//Si ya estaba en el carrito se suma la cantidad
		int anterior = carrito.containsKey(producto.getNombre()) ? carrito.get(producto.getNombre()) : 0;
		carrito.put(producto.getNombre(), anterior + cantidad);
		mostrarCarrito();
	}

	private void pagar() {
		if (carrito.isEmpty()) {
			throw new IllegalStateException("El carrito esta vacio");
		}
		String bono = comboBono.getSelectedItem() == null || comboBono.getSelectedItem().equals(SIN_BONO) ? null
				: (String) comboBono.getSelectedItem();
		long puntos = Formulario.leerEntero(textoPuntos.getText(), "Los puntos", 0);
		Venta venta;
		if (tienda) {
			String codigo = permiteCodigo ? Formulario.textoONulo(textoCodigo.getText()) : null;
			venta = ventana.getClub().comprarEnTienda(carrito, codigo, puntos, bono);
		} else {
			//Antes de comprar se informan los alergenos y el comprador debe confirmar
			List<String> alergenos = ventana.getClub().consultarAlergenos(carrito);
			boolean acepta = true;
			if (!alergenos.isEmpty()) {
				int respuesta = JOptionPane.showConfirmDialog(this,
						Formulario.textoDe("Atencion, alergenos:", alergenos) + "\nConfirma que los conoce?",
						"Alergenos", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
				acepta = respuesta == JOptionPane.YES_OPTION;
			}
			int propina = Formulario.leerEntero(textoPropina.getText(), "La propina", 10);
			venta = ventana.getClub().comprarEnCafeteria(carrito, puntos, propina, acepta, bono);
		}

		ventana.guardar();
		areaRecibo.setText(venta.generarDesglose());
		carrito.clear();
		mostrarCarrito();
		textoCodigo.setText("");
		textoPuntos.setText("0");
		actualizar();
		ventana.mostrarMensaje("Compra registrada: total $" + venta.getTotal());
	}
}
