package interfaz.comun;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import interfaz.principal.VentanaPrincipal;
import torneos.ParticipanteTorneo;
import torneos.Torneo;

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

	//Constructor
	public PanelBotonesTorneoJugador(VentanaPrincipal ventana, PanelTorneos pTorneos) {
		this.ventana = ventana;
		this.pTorneos = pTorneos;

		setLayout(new FlowLayout(FlowLayout.LEFT));
		add(Formulario.boton("Inscribirme", INSCRIBIRSE, this));
		add(Formulario.boton("Inscribirme en pareja (dobles)", INSCRIBIR_PAREJA, this));
		add(Formulario.boton("Salirme del torneo", SALIRSE, this));
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		try {
			Torneo torneo = pTorneos.getSeleccionado();
			if (comando.equals(INSCRIBIRSE)) {
				ParticipanteTorneo p = ventana.getClub().inscribirseEnTorneo(torneo.getCodigo());
				terminar("Inscrito en " + torneo.getCodigo() + ": " + p);
			} else if (comando.equals(INSCRIBIR_PAREJA)) {
				String companero = JOptionPane.showInputDialog(this, "Login de su companero(a) de dobles:");
				if (companero != null) {
					ParticipanteTorneo p = ventana.getClub().inscribirParejaEnTorneo(torneo.getCodigo(), companero.trim());
					terminar("Pareja inscrita en " + torneo.getCodigo() + ": " + p);
				}
			} else if (comando.equals(SALIRSE)) {
				ventana.getClub().salirseDeTorneo(torneo.getCodigo());
				terminar("Salio del torneo " + torneo.getCodigo());
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private void terminar(String mensaje) {
		ventana.guardar();
		pTorneos.actualizar();
		ventana.mostrarMensaje(mensaje);
	}
}
