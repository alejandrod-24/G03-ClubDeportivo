package interfaz.empleado;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Partidos internos y resultados de partidos de practica (solo entrenadores).
 */
public class PanelPartidos extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String PROGRAMAR_INTERNO = "programarInterno";
	private static final String RESULTADO_INTERNO = "resultadoInterno";
	private static final String ESTADISTICA = "estadistica";
	private static final String NO_JUGADO = "noJugado";
	private static final String SANCIONES = "sanciones";
	private static final String RESULTADO_PRACTICA = "resultadoPractica";

	//Atributos
	private final VentanaEmpleado ventana;
	// TODO paso 2.8: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelPartidos(VentanaEmpleado ventana) {
		this.ventana = ventana;
		// TODO paso 2.8: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Programar partido interno");
		//   boton.setActionCommand(PROGRAMAR_INTERNO);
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
		if (comando.equals(PROGRAMAR_INTERNO)) {
			// TODO paso 2.8: Programar partido interno
			//   club.programarPartidoInterno(String deporte, String local, String visitante, LocalDate fecha)  -> devuelve PartidoInterno
		} else if (comando.equals(RESULTADO_INTERNO)) {
			// TODO paso 2.8: Registrar alineacion y marcador de un partido interno
			//   club.registrarResultadoInterno(String idPartido, List<String> alineacionLocal, List<String> alineacionVisitante, int marcadorLocal, int marcadorVisitante)
		} else if (comando.equals(ESTADISTICA)) {
			// TODO paso 2.8: Registrar estadisticas y tarjetas de un jugador (cualquier partido)
			//   club.registrarEstadistica(String idPartido, EstadisticaPartido estadistica)
			//   la estadistica depende del deporte: ver ConsolaEmpleado.leerEstadistica
		} else if (comando.equals(NO_JUGADO)) {
			// TODO paso 2.8: Declarar partido no jugado
			//   club.declararNoJugado(String idPartido)
		} else if (comando.equals(SANCIONES)) {
			// TODO paso 2.8: Consultar sanciones de un equipo
			//   club.consultarSanciones(String deporte, String nombreEquipo)  -> devuelve List<String>
		} else if (comando.equals(RESULTADO_PRACTICA)) {
			// TODO paso 2.8: Registrar resultado de un partido de practica
			//   club.registrarResultadoPractica(String idPartido, int setsA, int setsB, List<EstadisticaPartido> estadisticas)
		}
	}
}
