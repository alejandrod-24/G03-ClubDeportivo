package interfaz.empleado;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Turnos del empleado, solicitudes de cambio de turno y sugerencias de productos.
 */
public class PanelTurnosYSugerencias extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String MIS_TURNOS = "misTurnos";
	private static final String SOLICITAR_CAMBIO = "solicitarCambio";
	private static final String MIS_SOLICITUDES = "misSolicitudes";
	private static final String SUGERIR = "sugerir";
	private static final String MIS_SUGERENCIAS = "misSugerencias";

	//Atributos
	private final VentanaEmpleado ventana;
	// TODO paso 2.8: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelTurnosYSugerencias(VentanaEmpleado ventana) {
		this.ventana = ventana;
		// TODO paso 2.8: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Mis turnos");
		//   boton.setActionCommand(MIS_TURNOS);
		//   boton.addActionListener(this);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.8: refrescar listas o combos si el panel tiene
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(MIS_TURNOS)) {
			// TODO paso 2.8: Mis turnos
			//   club.consultarTurnos()  -> devuelve List<Turno>
		} else if (comando.equals(SOLICITAR_CAMBIO)) {
			// TODO paso 2.8: Solicitar cambio de turno
			//   club.solicitarCambioTurno(String idTurno, LocalTime nuevaHoraInicio, LocalTime nuevaHoraFin)  -> devuelve SolicitudCambioTurno
		} else if (comando.equals(MIS_SOLICITUDES)) {
			// TODO paso 2.8: Mis solicitudes de cambio de turno
			//   club.consultarSolicitudes()  -> devuelve List<SolicitudCambioTurno>
		} else if (comando.equals(SUGERIR)) {
			// TODO paso 2.8: Sugerir un articulo o snack
			//   club.sugerirProducto(String nombre, String categoria, long precioSugerido, List<String> alergenos)  -> devuelve SugerenciaProducto
		} else if (comando.equals(MIS_SUGERENCIAS)) {
			// TODO paso 2.8: Mis sugerencias
			//   club.consultarSugerencias()  -> devuelve List<SugerenciaProducto>
		}
	}
}
