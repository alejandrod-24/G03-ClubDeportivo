package interfaz.empleado;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Analiticas de desempeno de un jugador o de un equipo o academia (solo entrenadores).
 */
public class PanelAnaliticas extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String ANALITICAS_JUGADOR = "analiticasJugador";
	private static final String ANALITICAS_GRUPO = "analiticasGrupo";

	//Atributos
	private final VentanaEmpleado ventana;
	// TODO paso 2.8: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelAnaliticas(VentanaEmpleado ventana) {
		this.ventana = ventana;
		// TODO paso 2.8: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Analiticas de un jugador");
		//   boton.setActionCommand(ANALITICAS_JUGADOR);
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
		if (comando.equals(ANALITICAS_JUGADOR)) {
			// TODO paso 2.8: Analiticas de un jugador
			//   club.consultarAnaliticasJugador(String login, LocalDate desde, LocalDate hasta)  -> devuelve String
		} else if (comando.equals(ANALITICAS_GRUPO)) {
			// TODO paso 2.8: Analiticas de un equipo o academia
			//   club.consultarAnaliticasGrupo(String deporte, String nombreEquipo, LocalDate desde, LocalDate hasta)  -> devuelve String
		}
	}
}
