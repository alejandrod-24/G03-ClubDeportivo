package interfaz.comun;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

import interfaz.principal.VentanaPrincipal;
import torneos.Torneo;

/**
 * Pantalla de torneos internos (HU-T12, T13). La ven todos los usuarios: lista de torneos con filtro por
 * estado y, para el torneo seleccionado, el cuadro de llaves (PanelLlaves) y su historial.
 *
 * Los botones cambian segun quien entro: cada ventana le pone su panel de botones con setPanelBotones
 * (PanelBotonesTorneoJugador, PanelBotonesTorneoEntrenador o PanelBotonesTorneoAdmin), igual que en el
 * Taller 6 la ventana principal arma sus paneles.
 */
public class PanelTorneos extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos
	private static final String FILTRAR = "filtrar";

	//Atributos
	private final VentanaPrincipal ventana;
	private PanelLlaves pLlaves;
	// TODO paso 2.6: el combo del filtro (EstadoTorneo o "Todos"), la lista o tabla de torneos (con su modelo)
	//   y un area de texto para el historial

	//Constructor
	public PanelTorneos(VentanaPrincipal ventana) {
		this.ventana = ventana;
		pLlaves = new PanelLlaves();
		// TODO paso 2.6: armar el panel: arriba el filtro (comando FILTRAR), en el centro la lista de torneos,
		//   abajo pLlaves y el historial (por ejemplo en un JTabbedPane). Al seleccionar un torneo de la lista
		//   (ListSelectionListener, como PanelLista del Taller 6) llamar a mostrarTorneo.
	}

	//La ventana pone aqui los botones de su rol (por ejemplo en el sur del panel)
	public void setPanelBotones(JPanel botones) {
		// TODO paso 2.6
	}

	// TODO paso 2.6: llenar la lista con club.consultarTorneos(filtro) conservando la seleccion
	public void actualizar() {
	}

	// TODO paso 2.6: pLlaves.setTorneo(torneo) y el historial con torneo.generarHistorial()
	private void mostrarTorneo(Torneo torneo) {
	}

	// TODO paso 2.6: el torneo seleccionado en la lista (los paneles de botones lo usan)
	public Torneo getSeleccionado() {
		return null;
	}

	public PanelLlaves getLlaves() {
		return pLlaves;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(FILTRAR)) {
			actualizar();
		}
	}
}
