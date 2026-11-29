package interfaz.principal;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

/**
 * Barra inferior con la fecha y hora del sistema (global.Reloj) y un boton para simularlas:
 * avanzar dias u horas, fijar una fecha o volver a la hora real, como en las consolas.
 * Se usa en la ventana de login y en las ventanas principales.
 */
public class PanelReloj extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones
	private static final String CAMBIAR = "cambiar";

	//Constructor
	public PanelReloj() {
		// TODO paso 2.10: etiqueta con Reloj.ahora() y boton "Cambiar fecha y hora (simulacion)"
	}

	// TODO paso 2.10: refrescar el texto de la etiqueta
	public void actualizar() {
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(CAMBIAR)) {
			// TODO paso 2.10: preguntar que cambio hacer (JOptionPane), aplicarlo con Reloj.avanzarDias,
			//   Reloj.avanzarHoras, Reloj.fijar o Reloj.restablecer, y luego actualizar()
		}
	}
}
