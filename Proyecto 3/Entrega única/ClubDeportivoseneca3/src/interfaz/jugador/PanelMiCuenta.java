package interfaz.jugador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Lo del socio sobre si mismo: perfil, calendario, mensualidad, desempeno en entrenamientos y partidos de practica.
 */
public class PanelMiCuenta extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String PERFIL = "perfil";
	private static final String CALENDARIO = "calendario";
	private static final String PAGAR_MENSUALIDAD = "pagarMensualidad";
	private static final String PRACTICAS_Y_RANKING = "practicasYRanking";
	private static final String DESEMPENO = "desempeno";

	//Atributos
	private final VentanaJugador ventana;
	// TODO paso 2.5: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelMiCuenta(VentanaJugador ventana) {
		this.ventana = ventana;
		// TODO paso 2.5: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Ver mi perfil");
		//   boton.setActionCommand(PERFIL);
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
		if (comando.equals(PERFIL)) {
			// TODO paso 2.5: Ver mi perfil
			//   club.consultarPerfil()  -> devuelve String
		} else if (comando.equals(CALENDARIO)) {
			// TODO paso 2.5: Mi calendario
			//   club.consultarCalendario()  -> devuelve List<String>
		} else if (comando.equals(PAGAR_MENSUALIDAD)) {
			// TODO paso 2.5: Pagar la mensualidad del mes
			//   club.pagarMensualidad()  -> devuelve PagoMensualidad
		} else if (comando.equals(PRACTICAS_Y_RANKING)) {
			// TODO paso 2.5: Mis partidos de practica y ranking
			//   club.consultarPartidosYRanking()  -> devuelve String
		} else if (comando.equals(DESEMPENO)) {
			// TODO paso 2.5: Mi desempeno en entrenamientos
			//   club.consultarDesempeno()  -> devuelve String
		}
	}
}
