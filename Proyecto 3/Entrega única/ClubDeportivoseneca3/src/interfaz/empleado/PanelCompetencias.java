package interfaz.empleado;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Competencias externas (ASCUN y Torneo de los Cerros): inscripcion, nomina y partidos (solo entrenadores).
 */
public class PanelCompetencias extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String INSCRIBIR_EQUIPO = "inscribirEquipo";
	private static final String DEFINIR_NOMINA = "definirNomina";
	private static final String PROGRAMAR_PARTIDO = "programarPartido";
	private static final String REGISTRAR_PARTIDO = "registrarPartido";

	//Atributos
	private final VentanaEmpleado ventana;
	// TODO paso 2.8: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelCompetencias(VentanaEmpleado ventana) {
		this.ventana = ventana;
		// TODO paso 2.8: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Inscribir equipo en competencia");
		//   boton.setActionCommand(INSCRIBIR_EQUIPO);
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
		if (comando.equals(INSCRIBIR_EQUIPO)) {
			// TODO paso 2.8: Inscribir equipo en competencia
			//   club.inscribirEquipoEnCompetencia(String competencia, int temporada, String deporte, String nombreEquipo)
		} else if (comando.equals(DEFINIR_NOMINA)) {
			// TODO paso 2.8: Definir nomina
			//   club.definirNomina(String competencia, int temporada, String nombreEquipo, List<String> logins)
		} else if (comando.equals(PROGRAMAR_PARTIDO)) {
			// TODO paso 2.8: Programar partido de competencia
			//   club.programarPartidoCompetencia(String competencia, int temporada, String nombreEquipo, String rival, String escenario, LocalDate fecha, Fase fase)  -> devuelve PartidoCompetencia
		} else if (comando.equals(REGISTRAR_PARTIDO)) {
			// TODO paso 2.8: Registrar partido de competencia
			//   club.registrarPartidoCompetencia(String idPartido, List<String> alineacion, int marcadorClub, int marcadorRival, List<EstadisticaPartido> estadisticas)
		}
	}
}
