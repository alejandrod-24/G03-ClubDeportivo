package interfaz.empleado;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import administracion.SolicitudCambioTurno;
import administracion.SugerenciaProducto;
import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;

/**
 * Turnos del empleado, solicitudes de cambio de turno y sugerencias de productos.
 * Al abrir la pantalla se muestran los turnos del empleado.
 */
public class PanelTurnosYSugerencias extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String MIS_TURNOS = "misTurnos";
	private static final String SOLICITAR_CAMBIO = "solicitarCambio";
	private static final String MIS_SOLICITUDES = "misSolicitudes";
	private static final String SUGERIR = "sugerir";
	private static final String MIS_SUGERENCIAS = "misSugerencias";

	//Atributos
	private final VentanaEmpleado ventana;
	private JTextArea areaResultados;
	private JTextField textoTurno;
	private JTextField textoInicio;
	private JTextField textoFin;
	private JTextField textoNombre;
	private JTextField textoCategoria;
	private JTextField textoPrecio;
	private JTextField textoAlergenos;

	//Constructor
	public PanelTurnosYSugerencias(VentanaEmpleado ventana) {
		this.ventana = ventana;
		areaResultados = Formulario.areaResultados();

		// Caja: Turnos
		textoTurno = new JTextField(12);
		textoInicio = new JTextField(12);
		textoFin = new JTextField(12);
		JPanel camposTurno = Formulario.campos();
		Formulario.agregar(camposTurno, "Id del turno (ej. T1)", textoTurno);
		Formulario.agregar(camposTurno, "Nueva hora de inicio", textoInicio);
		Formulario.agregar(camposTurno, "Nueva hora de fin", textoFin);
		JPanel cajaTurnos = Formulario.caja("Turnos", camposTurno,
				Formulario.boton("Mis turnos", MIS_TURNOS, this),
				Formulario.boton("Mis solicitudes", MIS_SOLICITUDES, this),
				Formulario.boton("Solicitar cambio", SOLICITAR_CAMBIO, this));

		// Caja: Sugerencias
		textoNombre = new JTextField(12);
		textoCategoria = new JTextField(12);
		textoPrecio = new JTextField(12);
		textoAlergenos = new JTextField(12);
		JPanel camposSugerencia = Formulario.campos();
		Formulario.agregar(camposSugerencia, "Nombre", textoNombre);
		Formulario.agregar(camposSugerencia, "Categoria (Snack/Bebida = cafeteria)", textoCategoria);
		Formulario.agregar(camposSugerencia, "Precio sugerido", textoPrecio);
		Formulario.agregar(camposSugerencia, "Alergenos (separados por coma)", textoAlergenos);
		JPanel cajaSugerencias = Formulario.caja("Sugerir un articulo o snack", camposSugerencia,
				Formulario.boton("Mis sugerencias", MIS_SUGERENCIAS, this),
				Formulario.boton("Sugerir", SUGERIR, this));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaTurnos, cajaSugerencias), BorderLayout.WEST);
		add(new JScrollPane(areaResultados), BorderLayout.CENTER);
	}

	@Override
	public void actualizar() {
		try {
			areaResultados.setText(Formulario.textoDe("Mis turnos:", ventana.getClub().consultarTurnos()));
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
			if (comando.equals(MIS_TURNOS)) {
				actualizar();
			} else if (comando.equals(SOLICITAR_CAMBIO)) {
				SolicitudCambioTurno solicitud = ventana.getClub().solicitarCambioTurno(textoTurno.getText().trim(),
						Formulario.leerHora(textoInicio.getText()), Formulario.leerHora(textoFin.getText()));
				ventana.guardar();
				ventana.mostrarMensaje("Solicitud creada: " + solicitud);
				mostrarSolicitudes();
			} else if (comando.equals(MIS_SOLICITUDES)) {
				mostrarSolicitudes();
			} else if (comando.equals(SUGERIR)) {
				SugerenciaProducto sugerencia = ventana.getClub().sugerirProducto(textoNombre.getText().trim(),
						textoCategoria.getText().trim(), Formulario.leerMonto(textoPrecio.getText(), "El precio"),
						Formulario.leerLista(textoAlergenos.getText()));
				ventana.guardar();
				ventana.mostrarMensaje("Sugerencia creada: " + sugerencia);
				mostrarSugerencias();
			} else if (comando.equals(MIS_SUGERENCIAS)) {
				mostrarSugerencias();
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private void mostrarSolicitudes() {
		areaResultados.setText(Formulario.textoDe("Mis solicitudes de cambio de turno:", ventana.getClub().consultarSolicitudes()));
	}

	private void mostrarSugerencias() {
		areaResultados.setText(Formulario.textoDe("Mis sugerencias:", ventana.getClub().consultarSugerencias()));
	}
}
