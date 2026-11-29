package interfaz.administrador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Equipos, instalaciones y competencias externas.
 */
public class PanelDeportesEInstalaciones extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String CREAR_EQUIPO = "crearEquipo";
	private static final String BAJA_EQUIPO = "bajaEquipo";
	private static final String CREAR_INSTALACION = "crearInstalacion";
	private static final String EDITAR_INSTALACION = "editarInstalacion";
	private static final String DESACTIVAR_INSTALACION = "desactivarInstalacion";
	private static final String CREAR_COMPETENCIA = "crearCompetencia";
	private static final String FINALIZAR_COMPETENCIA = "finalizarCompetencia";

	//Atributos
	private final VentanaAdministrador ventana;
	// TODO paso 2.9: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelDeportesEInstalaciones(VentanaAdministrador ventana) {
		this.ventana = ventana;
		// TODO paso 2.9: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Crear equipo");
		//   boton.setActionCommand(CREAR_EQUIPO);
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
		if (comando.equals(CREAR_EQUIPO)) {
			// TODO paso 2.9: Crear equipo
			//   club.crearEquipo(String deporte, String nombre, Categoria categoria, int cupoMaximo)  -> devuelve Equipo
		} else if (comando.equals(BAJA_EQUIPO)) {
			// TODO paso 2.9: Dar de baja un equipo
			//   club.darDeBajaEquipo(String deporte, String nombre)
		} else if (comando.equals(CREAR_INSTALACION)) {
			// TODO paso 2.9: Crear instalacion
			//   club.crearInstalacionIndividual(String codigo, String nombre, String deporte, int capacidad, boolean techada)  -> devuelve InstalacionIndividual
			//   club.crearInstalacionConjunto(String codigo, String nombre, String deporte, int capacidad)  -> devuelve InstalacionConjunto
			//   depende de si el deporte es DeporteIndividual
		} else if (comando.equals(EDITAR_INSTALACION)) {
			// TODO paso 2.9: Editar instalacion
			//   club.editarInstalacion(String codigo, String nuevoNombre, int nuevaCapacidad)
		} else if (comando.equals(DESACTIVAR_INSTALACION)) {
			// TODO paso 2.9: Desactivar instalacion
			//   club.desactivarInstalacion(String codigo)
		} else if (comando.equals(CREAR_COMPETENCIA)) {
			// TODO paso 2.9: Crear competencia
			//   club.crearCompetenciaAscun(String nombre, int temporada, String deporte, Categoria categoria, List<String> instituciones)  -> devuelve Competencia
			//   club.crearCompetenciaCerros(String nombre, int temporada, String deporte, Categoria categoria, List<String> instituciones)  -> devuelve Competencia
		} else if (comando.equals(FINALIZAR_COMPETENCIA)) {
			// TODO paso 2.9: Finalizar competencia
			//   club.finalizarCompetencia(String nombre, int temporada)
		}
	}
}
