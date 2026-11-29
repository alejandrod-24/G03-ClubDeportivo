package interfaz.comun;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

import interfaz.principal.VentanaPrincipal;

/**
 * Botones de la pantalla de torneos para el entrenador: inscribir y retirar equipos (HU-T08, T10).
 * Actuan sobre el torneo seleccionado en el PanelTorneos.
 */
public class PanelBotonesTorneoEntrenador extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String INSCRIBIR_EQUIPO = "inscribirEquipo";
	private static final String RETIRAR_EQUIPO = "retirarEquipo";

	//Atributos
	private final VentanaPrincipal ventana;
	private final PanelTorneos pTorneos;
	// TODO paso 2.8: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelBotonesTorneoEntrenador(VentanaPrincipal ventana, PanelTorneos pTorneos) {
		this.ventana = ventana;
		this.pTorneos = pTorneos;
		// TODO paso 2.8: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Inscribir un equipo en un torneo");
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
			// TODO paso 2.8: Inscribir un equipo en un torneo
			//   club.inscribirEquipoEnTorneo(String codigo, String deporte, String nombreEquipo)  -> devuelve ParticipanteTorneo
		} else if (comando.equals(RETIRAR_EQUIPO)) {
			// TODO paso 2.8: Retirar un equipo de un torneo
			//   club.retirarEquipoDeTorneo(String codigo, String deporte, String nombreEquipo)
		}
	}
}
