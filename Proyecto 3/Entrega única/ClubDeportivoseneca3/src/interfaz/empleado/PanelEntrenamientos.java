package interfaz.empleado;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Sesiones de entrenamiento, asistencia, evaluaciones, niveles de academia y agenda (solo entrenadores).
 */
public class PanelEntrenamientos extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String PLANIFICAR = "planificar";
	private static final String MODIFICAR = "modificar";
	private static final String CANCELAR = "cancelar";
	private static final String ASISTENCIA = "asistencia";
	private static final String EVALUACION = "evaluacion";
	private static final String ASIGNAR_NIVEL = "asignarNivel";
	private static final String AGENDA = "agenda";

	//Atributos
	private final VentanaEmpleado ventana;
	// TODO paso 2.8: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelEntrenamientos(VentanaEmpleado ventana) {
		this.ventana = ventana;
		// TODO paso 2.8: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Planificar sesion");
		//   boton.setActionCommand(PLANIFICAR);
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
		if (comando.equals(PLANIFICAR)) {
			// TODO paso 2.8: Planificar sesion
			//   club.planificarSesion(String codigoInstalacion, LocalDateTime inicio, int duracionMinutos, List<String> convocados)  -> devuelve SesionEntrenamiento
		} else if (comando.equals(MODIFICAR)) {
			// TODO paso 2.8: Modificar sesion
			//   club.modificarSesion(String id, String codigoInstalacion, LocalDateTime inicio, int duracionMinutos, List<String> convocados)
		} else if (comando.equals(CANCELAR)) {
			// TODO paso 2.8: Cancelar sesion
			//   club.cancelarSesion(String id)
		} else if (comando.equals(ASISTENCIA)) {
			// TODO paso 2.8: Registrar asistencia
			//   club.registrarAsistencia(String idSesion, String login, Asistencia asistencia)
		} else if (comando.equals(EVALUACION)) {
			// TODO paso 2.8: Registrar evaluacion
			//   club.registrarEvaluacion(String idSesion, String login, int nota, String comentario)
		} else if (comando.equals(ASIGNAR_NIVEL)) {
			// TODO paso 2.8: Asignar nivel a un socio
			//   club.asignarNivel(String deporte, String login, Nivel nuevoNivel)
		} else if (comando.equals(AGENDA)) {
			// TODO paso 2.8: Mi agenda
			//   club.consultarAgenda()  -> devuelve List<String>
		}
	}
}
