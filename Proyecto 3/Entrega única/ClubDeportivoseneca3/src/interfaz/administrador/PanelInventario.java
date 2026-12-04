package interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import administracion.EstadoSolicitud;
import administracion.SugerenciaProducto;
import comercio.Producto;
import global.Club;
import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;

/**
 * Catalogo de la tienda y la cafeteria, inventario por ubicacion y sugerencias de los empleados.
 */
public class PanelInventario extends JPanel implements ActionListener, Actualizable {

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

	private JTextField textoNombreArticulo;
	private JTextField textoCategoriaArticulo;
	private JTextField textoPrecioArticulo;

	private JTextField textoNombreCafeteria;
	private JTextField textoPrecioCafeteria;
	private JCheckBox checkBebidaCaliente;
	private JTextField textoAlergenos;

	private JTextField textoProducto;
	private JTextField textoNuevoPrecio;

	private JTextField textoArticuloExistencias;
	private JTextField textoCantidad;
	private JTextField textoOrigen;
	private JTextField textoDestino;

	private JTextArea areaInventario;
	private DefaultListModel<SugerenciaProducto> modeloSugerencias;
	private JList<SugerenciaProducto> listaSugerencias;

	//Constructor
	public PanelInventario(VentanaAdministrador ventana) {
		this.ventana = ventana;

		// Caja: Crear articulo de la tienda
		textoNombreArticulo = new JTextField(15);
		textoCategoriaArticulo = new JTextField(15);
		textoPrecioArticulo = new JTextField(15);
		JPanel camposArticulo = Formulario.campos();
		Formulario.agregar(camposArticulo, "Nombre", textoNombreArticulo);
		Formulario.agregar(camposArticulo, "Categoría (ej. Balones)", textoCategoriaArticulo);
		Formulario.agregar(camposArticulo, "Precio", textoPrecioArticulo);
		JPanel cajaArticulo = Formulario.caja("Nuevo artículo de la tienda", camposArticulo,
				Formulario.boton("Crear artículo", CREAR_ARTICULO, this));

		// Caja: Crear producto de la cafeteria
		textoNombreCafeteria = new JTextField(15);
		textoPrecioCafeteria = new JTextField(15);
		checkBebidaCaliente = new JCheckBox("Es bebida caliente");
		textoAlergenos = new JTextField(15);
		JPanel camposCafeteria = Formulario.campos();
		Formulario.agregar(camposCafeteria, "Nombre", textoNombreCafeteria);
		Formulario.agregar(camposCafeteria, "Precio", textoPrecioCafeteria);
		camposCafeteria.add(new JLabel());
		camposCafeteria.add(checkBebidaCaliente);
		Formulario.agregar(camposCafeteria, "Alérgenos (separados por coma)", textoAlergenos);
		JPanel cajaCafeteria = Formulario.caja("Nuevo producto de la cafetería", camposCafeteria,
				Formulario.boton("Crear producto", CREAR_PRODUCTO_CAFETERIA, this));

		// Caja: Producto existente (tienda o cafeteria)
		textoProducto = new JTextField(15);
		textoNuevoPrecio = new JTextField(15);
		JPanel camposProducto = Formulario.campos();
		Formulario.agregar(camposProducto, "Producto", textoProducto);
		Formulario.agregar(camposProducto, "Nuevo precio", textoNuevoPrecio);
		JPanel cajaProducto = Formulario.caja("Producto existente", camposProducto,
				Formulario.boton("Desactivar", DESACTIVAR_PRODUCTO, this),
				Formulario.boton("Cambiar precio", CAMBIAR_PRECIO, this));

		// Caja: Existencias de un articulo
		textoArticuloExistencias = new JTextField(15);
		textoCantidad = new JTextField(15);
		textoOrigen = new JTextField("Bodega", 15);
		textoDestino = new JTextField("Tienda", 15);
		JPanel camposExistencias = Formulario.campos();
		Formulario.agregar(camposExistencias, "Artículo", textoArticuloExistencias);
		Formulario.agregar(camposExistencias, "Cantidad", textoCantidad);
		Formulario.agregar(camposExistencias, "Origen (solo para mover)", textoOrigen);
		Formulario.agregar(camposExistencias, "Destino (solo para mover)", textoDestino);
		JPanel cajaExistencias = Formulario.caja("Existencias", camposExistencias,
				Formulario.boton("Mover", MOVER, this),
				Formulario.boton("Reabastecer la tienda", REABASTECER, this));

		// A la derecha: inventario arriba y sugerencias abajo
		areaInventario = Formulario.areaResultados();
		JScrollPane scrollInventario = new JScrollPane(areaInventario);
		scrollInventario.setBorder(BorderFactory.createTitledBorder("Catálogo e inventario"));

		modeloSugerencias = new DefaultListModel<>();
		listaSugerencias = new JList<>(modeloSugerencias);
		listaSugerencias.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JPanel cajaSugerencias = Formulario.caja("Sugerencias pendientes de los empleados (escoja una)", null,
				Formulario.boton("Rechazar", RECHAZAR_SUGERENCIA, this),
				Formulario.boton("Aprobar", APROBAR_SUGERENCIA, this));
		cajaSugerencias.add(new JScrollPane(listaSugerencias), BorderLayout.CENTER);

		JPanel derecha = new JPanel(new GridLayout(2, 1, 5, 5));
		derecha.add(scrollInventario);
		derecha.add(cajaSugerencias);

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaArticulo, cajaCafeteria, cajaProducto, cajaExistencias), BorderLayout.WEST);
		add(derecha, BorderLayout.CENTER);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	@Override
	public void actualizar() {
		Club club = ventana.getClub();
		//consultarInventario ya trae las lineas formateadas (ubicaciones, articulos e instalaciones), como en la consola
		areaInventario.setText(String.join("\n", club.consultarInventario()));
		areaInventario.setCaretPosition(0);

		modeloSugerencias.clear();
		for (SugerenciaProducto s : club.getSugerencias()) {
			if (s.getEstado() == EstadoSolicitud.PENDIENTE) {
				modeloSugerencias.addElement(s);
			}
		}
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		Club club = ventana.getClub();
		try {
			if (comando.equals(CREAR_ARTICULO)) {
				Producto articulo = club.crearArticulo(textoNombreArticulo.getText().trim(),
						textoCategoriaArticulo.getText().trim(), Formulario.leerMonto(textoPrecioArticulo.getText(), "El precio"));
				terminar("Creado: " + articulo);

			} else if (comando.equals(CREAR_PRODUCTO_CAFETERIA)) {
				Producto producto = club.crearProductoCafeteria(textoNombreCafeteria.getText().trim(),
						Formulario.leerMonto(textoPrecioCafeteria.getText(), "El precio"), checkBebidaCaliente.isSelected(),
						Formulario.leerLista(textoAlergenos.getText()));
				terminar("Creado: " + producto);

			} else if (comando.equals(CAMBIAR_PRECIO)) {
				String nombre = textoProducto.getText().trim();
				club.cambiarPrecioProducto(nombre, Formulario.leerMonto(textoNuevoPrecio.getText(), "El nuevo precio"));
				terminar("Precio de " + nombre + " actualizado");

			} else if (comando.equals(DESACTIVAR_PRODUCTO)) {
				String nombre = textoProducto.getText().trim();
				club.desactivarProducto(nombre);
				terminar(nombre + " ya no se vende");

			} else if (comando.equals(REABASTECER)) {
				String articulo = textoArticuloExistencias.getText().trim();
				club.reabastecerTienda(articulo, Formulario.leerEntero(textoCantidad.getText(), "La cantidad"));
				terminar("Tienda reabastecida con " + articulo);

			} else if (comando.equals(MOVER)) {
				String articulo = textoArticuloExistencias.getText().trim();
				club.moverArticulo(articulo, textoOrigen.getText().trim(), textoDestino.getText().trim(),
						Formulario.leerEntero(textoCantidad.getText(), "La cantidad"));
				terminar(articulo + " movido de " + textoOrigen.getText().trim() + " a " + textoDestino.getText().trim());

			} else if (comando.equals(APROBAR_SUGERENCIA)) {
				Producto producto = club.aprobarSugerencia(sugerenciaEscogida().getId());
				terminar("Agregado al catálogo: " + producto);

			} else if (comando.equals(RECHAZAR_SUGERENCIA)) {
				SugerenciaProducto sugerencia = sugerenciaEscogida();
				club.rechazarSugerencia(sugerencia.getId());
				terminar("Sugerencia " + sugerencia.getId() + " rechazada");
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private SugerenciaProducto sugerenciaEscogida() {
		SugerenciaProducto sugerencia = listaSugerencias.getSelectedValue();
		if (sugerencia == null) {
			throw new IllegalArgumentException("Escoja una sugerencia de la lista");
		}
		return sugerencia;
	}

	private void terminar(String mensaje) {
		ventana.guardar();
		actualizar();
		ventana.mostrarMensaje(mensaje);
	}
}
