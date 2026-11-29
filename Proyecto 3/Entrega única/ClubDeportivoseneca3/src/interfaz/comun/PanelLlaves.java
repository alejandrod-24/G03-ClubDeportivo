package interfaz.comun;

import java.awt.Graphics;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;

import javax.swing.JPanel;

import torneos.Encuentro;
import torneos.Torneo;

/**
 * Dibuja con Java2D el cuadro de eliminacion directa de un torneo (como el PanelMapaVisualizar del Taller 6):
 * una columna por ronda, cada encuentro en un rectangulo con los dos rivales y lineas hacia el encuentro de la
 * ronda siguiente. El tercer puesto va debajo de la final.
 * Al hacer clic en un encuentro queda seleccionado (el administrador lo usa para registrar el resultado).
 * Solo lee el Torneo, nunca lo modifica.
 */
public class PanelLlaves extends JPanel implements MouseListener {

	private static final long serialVersionUID = 1L;

	//Atributos
	private Torneo torneo;
	private Encuentro seleccionado;

	//Constructor
	public PanelLlaves() {
		addMouseListener(this);
	}

	//Metodos
	public void setTorneo(Torneo torneo) {
		this.torneo = torneo;
		this.seleccionado = null;
		repaint();
	}

	public Torneo getTorneo() {
		return torneo;
	}

	public Encuentro getSeleccionado() {
		return seleccionado;
	}

	// TODO paso 2.6: torneo.getEncuentros() viene ordenado por ronda y encuentro.getRonda() dice la columna.
	//   Dibujar cada encuentro (nombres, ganador resaltado, marcador) y las lineas entre rondas.
	//   Si el torneo no ha empezado (no hay encuentros), escribir un mensaje en vez del cuadro.
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
	}

	// TODO paso 2.9: buscar el encuentro cuyo rectangulo contiene (e.getX(), e.getY()), guardarlo en
	//   seleccionado y repaint() para resaltarlo
	@Override
	public void mouseClicked(MouseEvent e) {
	}

	@Override
	public void mousePressed(MouseEvent e) {
	}

	@Override
	public void mouseReleased(MouseEvent e) {
	}

	@Override
	public void mouseEntered(MouseEvent e) {
	}

	@Override
	public void mouseExited(MouseEvent e) {
	}
}
