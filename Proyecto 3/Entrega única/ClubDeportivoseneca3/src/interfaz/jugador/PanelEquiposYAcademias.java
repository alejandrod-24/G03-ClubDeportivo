package interfaz.jugador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Inscribirse o retirarse de equipos (deportes de conjunto) y de academias (deportes de raqueta).
 */
public class PanelEquiposYAcademias extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String INSCRIBIRSE_EQUIPO = "inscribirseEquipo";
	private static final String RETIRARSE_EQUIPO = "retirarseEquipo";
	private static final String INSCRIBIRSE_ACADEMIA = "inscribirseAcademia";
	private static final String RETIRARSE_ACADEMIA = "retirarseAcademia";

	//Atributos
	private final VentanaJugador ventana;
	// TODO paso 2.5: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelEquiposYAcademias(VentanaJugador ventana) {
		this.ventana = ventana;
		// TODO paso 2.5: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Inscribirme a un equipo");
		//   boton.setActionCommand(INSCRIBIRSE_EQUIPO);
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
		if (comando.equals(INSCRIBIRSE_EQUIPO)) {
			// TODO paso 2.5: Inscribirme a un equipo
			//   club.inscribirseEnEquipo(String deporte, String nombreEquipo, String posicion, int numeroCamiseta)
		} else if (comando.equals(RETIRARSE_EQUIPO)) {
			// TODO paso 2.5: Retirarme de un equipo
			//   club.retirarseDeEquipo(String deporte, String nombreEquipo)
		} else if (comando.equals(INSCRIBIRSE_ACADEMIA)) {
			// TODO paso 2.5: Inscribirme a una academia
			//   club.inscribirseEnAcademia(String deporte, Nivel nivel, int eloInicial)  -> devuelve InscripcionAcademia
		} else if (comando.equals(RETIRARSE_ACADEMIA)) {
			// TODO paso 2.5: Retirarme de una academia
			//   club.retirarseDeAcademia(String deporte)
		}
	}
}
