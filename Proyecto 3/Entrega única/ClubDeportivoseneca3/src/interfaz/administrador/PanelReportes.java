package interfaz.administrador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Historiales con filtros y reportes por periodo.
 */
public class PanelReportes extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String HISTORIAL_RESERVAS = "historialReservas";
	private static final String HISTORIAL_PARTIDOS = "historialPartidos";
	private static final String HISTORIAL_SESIONES = "historialSesiones";
	private static final String REPORTE_VENTAS = "reporteVentas";
	private static final String REPORTE_ASISTENCIAS = "reporteAsistencias";
	private static final String REPORTE_RESULTADOS = "reporteResultados";
	private static final String REPORTE_RANKINGS = "reporteRankings";

	//Atributos
	private final VentanaAdministrador ventana;
	// TODO paso 2.9: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelReportes(VentanaAdministrador ventana) {
		this.ventana = ventana;
		// TODO paso 2.9: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Historial de reservas");
		//   boton.setActionCommand(HISTORIAL_RESERVAS);
		//   boton.addActionListener(this);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.9: refrescar listas o combos si el panel tiene
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(HISTORIAL_RESERVAS)) {
			// TODO paso 2.9: Historial de reservas
			//   club.historialReservas(String deporte, LocalDate desde, LocalDate hasta, String codigoInstalacion, String login)  -> devuelve List<Reserva>
		} else if (comando.equals(HISTORIAL_PARTIDOS)) {
			// TODO paso 2.9: Historial de partidos
			//   club.historialPartidos(String deporte, LocalDate desde, LocalDate hasta, String login)  -> devuelve List<Partido>
		} else if (comando.equals(HISTORIAL_SESIONES)) {
			// TODO paso 2.9: Historial de sesiones de entrenamiento
			//   club.historialSesiones(String deporte, LocalDate desde, LocalDate hasta, String codigoInstalacion, String login)  -> devuelve List<String>
		} else if (comando.equals(REPORTE_VENTAS)) {
			// TODO paso 2.9: Reporte de ventas
			//   club.reporteVentas(LocalDate desde, LocalDate hasta, TipoPeriodo tipo)  -> devuelve String
		} else if (comando.equals(REPORTE_ASISTENCIAS)) {
			// TODO paso 2.9: Reporte de asistencias
			//   club.reporteAsistencias(LocalDate desde, LocalDate hasta)  -> devuelve String
		} else if (comando.equals(REPORTE_RESULTADOS)) {
			// TODO paso 2.9: Reporte de resultados de partidos
			//   club.reporteResultados(LocalDate desde, LocalDate hasta)  -> devuelve String
		} else if (comando.equals(REPORTE_RANKINGS)) {
			// TODO paso 2.9: Reporte de evolucion de rankings
			//   club.reporteRankings(LocalDate desde, LocalDate hasta)  -> devuelve String
		}
	}
}
