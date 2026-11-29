package interfaz.comun;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

import interfaz.principal.VentanaPrincipal;

/**
 * Botones de la pantalla de torneos para quien juega: socios, estudiantes, externos y empleados (HU-T06, T07, T09, T11).
 * Actuan sobre el torneo seleccionado en el PanelTorneos.
 */
public class PanelBotonesTorneoJugador extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String INSCRIBIRSE = "inscribirse";
	private static final String INSCRIBIR_PAREJA = "inscribirPareja";
	private static final String SALIRSE = "salirse";

	//Atributos
	private final VentanaPrincipal ventana;
	private final PanelTorneos pTorneos;
	// TODO paso 2.6: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelBotonesTorneoJugador(VentanaPrincipal ventana, PanelTorneos pTorneos) {
		this.ventana = ventana;
		this.pTorneos = pTorneos;
		// TODO paso 2.6: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Inscribirme en un torneo individual");
		//   boton.setActionCommand(INSCRIBIRSE);
		//   boton.addActionListener(this);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.6: refrescar listas o combos si el panel tiene
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(INSCRIBIRSE)) {
			// TODO paso 2.6: Inscribirme en un torneo individual
			//   club.inscribirseEnTorneo(String codigo)  -> devuelve ParticipanteTorneo
		} else if (comando.equals(INSCRIBIR_PAREJA)) {
			// TODO paso 2.6: Inscribirme en pareja en un torneo de dobles
			//   club.inscribirParejaEnTorneo(String codigo, String loginCompanero)  -> devuelve ParticipanteTorneo
			//   el login del companero se puede pedir con JOptionPane.showInputDialog
		} else if (comando.equals(SALIRSE)) {
			// TODO paso 2.6: Salirme de un torneo
			//   club.salirseDeTorneo(String codigo)
		}
	}
}
