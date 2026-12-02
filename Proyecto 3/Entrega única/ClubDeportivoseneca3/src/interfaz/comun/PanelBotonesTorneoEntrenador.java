package interfaz.comun;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import deportes.DeporteConjunto;
import interfaz.principal.VentanaPrincipal;
import torneos.ParticipanteTorneo;
import torneos.Torneo;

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
	private JComboBox<String> comboDeporte;
	private JTextField textoEquipo;

	//Constructor
	public PanelBotonesTorneoEntrenador(VentanaPrincipal ventana, PanelTorneos pTorneos) {
		this.ventana = ventana;
		this.pTorneos = pTorneos;

		comboDeporte = new JComboBox<>();
		for (DeporteConjunto d : ventana.getClub().getDeportesConjunto()) {
			comboDeporte.addItem(d.getNombre());
		}
		textoEquipo = new JTextField(12);

		setLayout(new FlowLayout(FlowLayout.LEFT));
		add(new JLabel("Equipo:"));
		add(comboDeporte);
		add(textoEquipo);
		add(Formulario.boton("Inscribir equipo", INSCRIBIR_EQUIPO, this));
		add(Formulario.boton("Retirar equipo", RETIRAR_EQUIPO, this));
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		String deporte = (String) comboDeporte.getSelectedItem();
		String equipo = textoEquipo.getText().trim();
		try {
			Torneo torneo = pTorneos.getSeleccionado();
			if (comando.equals(INSCRIBIR_EQUIPO)) {
				ParticipanteTorneo p = ventana.getClub().inscribirEquipoEnTorneo(torneo.getCodigo(), deporte, equipo);
				terminar("Equipo inscrito en " + torneo.getCodigo() + ": " + p);
			} else if (comando.equals(RETIRAR_EQUIPO)) {
				ventana.getClub().retirarEquipoDeTorneo(torneo.getCodigo(), deporte, equipo);
				terminar(equipo + " salio del torneo " + torneo.getCodigo());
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
