package interfaz.graficas;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

import interfaz.principal.VentanaPrincipal;

/**
 * Graficas para el administrador (requisito del Proyecto 3), siempre con los datos actuales del Club
 * y con filtros (jugador, equipo, tipo de competencia...):
 * - Pastel: victorias / derrotas / empates de un equipo o de un jugador individual en la temporada.
 * - Barras: una estadistica entre los jugadores de un equipo, o ingresos de tienda, cafeteria y mensualidades
 *   en 5 dias (sin impuestos).
 * - Lineas: evolucion del ranking de un jugador individual, o asistencia de un equipo a entrenamientos, por semanas.
 * - Una grafica adicional propuesta por el grupo.
 *
 * TODO paso 2.11: decidir si se dibujan con Java2D (una clase PanelGraficaX extends JPanel por tipo, como
 * PanelLlaves) o con una libreria compatible con Swing (JFreeChart, XChart; no JavaFX). La decision va en el
 * documento de diseno.
 */
public class PanelGraficas extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos
	private static final String PASTEL = "pastel";
	private static final String BARRAS = "barras";
	private static final String LINEAS = "lineas";
	private static final String ADICIONAL = "adicional";

	//Atributos
	private final VentanaPrincipal ventana;
	// TODO paso 2.11: combos de filtros y el panel donde se dibuja la grafica escogida

	//Constructor
	public PanelGraficas(VentanaPrincipal ventana) {
		this.ventana = ventana;
		// TODO paso 2.11: botones o combo para escoger la grafica (comandos de arriba), filtros y area de dibujo
	}

	public void actualizar() {
		// TODO paso 2.11: volver a calcular la grafica que se esta viendo con los datos del club
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(PASTEL)) {
			// TODO paso 2.11: resultados de partidos (club.historialPartidos o lo que haga falta agregar al Club)
		} else if (comando.equals(BARRAS)) {
			// TODO paso 2.11: estadisticas de un equipo, o ventas por tipo en 5 dias (club.getVentas, club.getPagos)
		} else if (comando.equals(LINEAS)) {
			// TODO paso 2.11: ranking de un jugador o asistencia de un equipo por semanas
		} else if (comando.equals(ADICIONAL)) {
			// TODO paso 2.11: la grafica propuesta por el grupo
		}
	}
}
