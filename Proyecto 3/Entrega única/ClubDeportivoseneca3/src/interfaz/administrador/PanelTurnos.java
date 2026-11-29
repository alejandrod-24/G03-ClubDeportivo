package interfaz.administrador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Turnos de los empleados y solicitudes de cambio de turno.
 */
public class PanelTurnos extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String ASIGNAR_TURNO = "asignarTurno";
	private static final String APROBAR_SOLICITUD = "aprobarSolicitud";
	private static final String RECHAZAR_SOLICITUD = "rechazarSolicitud";

	//Atributos
	private final VentanaAdministrador ventana;
	// TODO paso 2.9: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelTurnos(VentanaAdministrador ventana) {
		this.ventana = ventana;
		// TODO paso 2.9: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Asignar turno");
		//   boton.setActionCommand(ASIGNAR_TURNO);
		//   boton.addActionListener(this);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.9: turnos con club.getTurnos() y solicitudes con club.getSolicitudes()
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(ASIGNAR_TURNO)) {
			// TODO paso 2.9: Asignar turno
			//   club.asignarTurno(String login, DayOfWeek dia, LocalTime horaInicio, LocalTime horaFin)  -> devuelve Turno
		} else if (comando.equals(APROBAR_SOLICITUD)) {
			// TODO paso 2.9: Aprobar la solicitud seleccionada
			//   club.aprobarSolicitudCambioTurno(String id)
		} else if (comando.equals(RECHAZAR_SOLICITUD)) {
			// TODO paso 2.9: Rechazar la solicitud seleccionada
			//   club.rechazarSolicitudCambioTurno(String id)
		}
	}
}
