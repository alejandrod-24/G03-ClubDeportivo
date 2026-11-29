package interfaz.jugador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Instalaciones y partidos de practica: disponibilidad, reservas, practicas e ingreso y salida.
 */
public class PanelInstalaciones extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String DISPONIBILIDAD = "disponibilidad";
	private static final String RESERVAR = "reservar";
	private static final String CANCELAR_RESERVA = "cancelarReserva";
	private static final String PROGRAMAR_PRACTICA = "programarPractica";
	private static final String CANCELAR_PRACTICA = "cancelarPractica";
	private static final String REGISTRAR_INGRESO = "registrarIngreso";
	private static final String REGISTRAR_SALIDA = "registrarSalida";

	//Atributos
	private final VentanaJugador ventana;
	// TODO paso 2.5: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelInstalaciones(VentanaJugador ventana) {
		this.ventana = ventana;
		// TODO paso 2.5: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Consultar disponibilidad de instalaciones");
		//   boton.setActionCommand(DISPONIBILIDAD);
		//   boton.addActionListener(this);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.5: refrescar listas o combos si el panel tiene
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(DISPONIBILIDAD)) {
			// TODO paso 2.5: Consultar disponibilidad de instalaciones
			//   club.consultarDisponibilidad(String deporte, LocalDateTime bloque)  -> devuelve List<String>
		} else if (comando.equals(RESERVAR)) {
			// TODO paso 2.5: Reservar una instalacion
			//   club.reservarInstalacion(String deporte, String codigoInstalacion, LocalDateTime bloque, int numeroJugadores, Modalidad modalidad)  -> devuelve Reserva
		} else if (comando.equals(CANCELAR_RESERVA)) {
			// TODO paso 2.5: Cancelar una reserva
			//   club.cancelarReserva(String id)
		} else if (comando.equals(PROGRAMAR_PRACTICA)) {
			// TODO paso 2.5: Programar un partido de practica
			//   club.programarPartidoPractica(String deporte, String codigoInstalacion, LocalDateTime bloque, List<String> otrosParticipantes)  -> devuelve PartidoPractica
		} else if (comando.equals(CANCELAR_PRACTICA)) {
			// TODO paso 2.5: Cancelar un partido de practica
			//   club.cancelarPartidoPractica(String id)
		} else if (comando.equals(REGISTRAR_INGRESO)) {
			// TODO paso 2.5: Registrar ingreso a una instalacion
			//   club.registrarIngreso(String codigoInstalacion)  -> devuelve RegistroIngreso
		} else if (comando.equals(REGISTRAR_SALIDA)) {
			// TODO paso 2.5: Registrar salida de la instalacion
			//   club.registrarSalida()
		}
	}
}
