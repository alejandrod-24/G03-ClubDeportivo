package interfaz.comun;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.util.ArrayList;
import java.util.List;

import javax.swing.JPanel;

import torneos.Encuentro;
import torneos.ParticipanteTorneo;
import torneos.Ronda;
import torneos.Torneo;

/**
 * Dibuja con Java2D el cuadro de eliminacion directa de un torneo (como el PanelMapaVisualizar del Taller 6):
 * una columna por ronda, cada encuentro en un rectangulo con los dos rivales y lineas hacia el encuentro de la
 * ronda siguiente. El tercer puesto va debajo de la final.
 * Al hacer clic en un encuentro queda seleccionado (el administrador lo usa para registrar el resultado).
 * Solo lee el Torneo, nunca lo modifica.
 *
 * Como se ubican los rectangulos: en la primera ronda van uno debajo del otro. En cada ronda siguiente,
 * el encuentro i queda a la mitad (en altura) de los encuentros 2i y 2i+1 de la ronda anterior, que son
 * los que lo alimentan.
 */
public class PanelLlaves extends JPanel implements MouseListener {

	private static final long serialVersionUID = 1L;

	//Medidas del dibujo, en pixeles
	private static final int MARGEN = 20;
	private static final int ANCHO = 190;
	private static final int ALTO = 44;
	private static final int ESPACIO_HORIZONTAL = 50;
	private static final int ESPACIO_VERTICAL = 20;
	private static final int ALTO_TITULO = 20;

	//Atributos
	private Torneo torneo;
	private Encuentro seleccionado;
	//Los encuentros dibujados y su rectangulo (misma posicion en las dos listas), para saber donde se hizo clic
	private List<Encuentro> dibujados;
	private List<Rectangle> rectangulos;

	//Constructor
	public PanelLlaves() {
		dibujados = new ArrayList<>();
		rectangulos = new ArrayList<>();
		setBackground(Color.WHITE);
		addMouseListener(this);
	}

	//Metodos
	public void setTorneo(Torneo torneo) {
		this.torneo = torneo;
		this.seleccionado = null;
		calcularPosiciones();
		repaint();
	}

	public Torneo getTorneo() {
		return torneo;
	}

	public Encuentro getSeleccionado() {
		return seleccionado;
	}

	// ============================================================
	// Posiciones de los rectangulos
	// ============================================================

	//Llena dibujados y rectangulos, y ajusta el tamano del panel para que el scroll funcione
	private void calcularPosiciones() {
		dibujados.clear();
		rectangulos.clear();
		if (torneo == null || torneo.getEncuentros().isEmpty()) {
			setPreferredSize(new Dimension(400, 100));
			revalidate();
			return;
		}

		//Las rondas en orden (sin el tercer puesto) y los encuentros de cada una
		List<Ronda> rondas = new ArrayList<>();
		List<List<Encuentro>> columnas = new ArrayList<>();
		Encuentro tercerPuesto = null;
		for (Encuentro e : torneo.getEncuentros()) {
			if (e.getRonda() == Ronda.TERCER_PUESTO) {
				tercerPuesto = e;
			} else {
				if (!rondas.contains(e.getRonda())) {
					rondas.add(e.getRonda());
					columnas.add(new ArrayList<>());
				}
				columnas.get(rondas.indexOf(e.getRonda())).add(e);
			}
		}

		int ancho = MARGEN;
		int alto = 0;
		List<Integer> alturasAnteriores = new ArrayList<>();
		for (int c = 0; c < columnas.size(); c++) {
			int x = MARGEN + c * (ANCHO + ESPACIO_HORIZONTAL);
			List<Integer> alturas = new ArrayList<>();
			List<Encuentro> columna = columnas.get(c);
			for (int i = 0; i < columna.size(); i++) {
				int y;
				if (c == 0) {
					y = MARGEN + ALTO_TITULO + i * (ALTO + ESPACIO_VERTICAL);
				} else {
					y = (alturasAnteriores.get(2 * i) + alturasAnteriores.get(2 * i + 1)) / 2;
				}
				alturas.add(y);
				dibujados.add(columna.get(i));
				rectangulos.add(new Rectangle(x, y, ANCHO, ALTO));
				alto = Math.max(alto, y + ALTO);
			}
			alturasAnteriores = alturas;
			ancho = x + ANCHO + MARGEN;
		}

		//El tercer puesto, debajo de la final (la final es el ultimo rectangulo agregado)
		if (tercerPuesto != null) {
			Rectangle fin = rectangulos.get(rectangulos.size() - 1);
			int y = Math.max(fin.y + ALTO + 3 * ESPACIO_VERTICAL, alto + ESPACIO_VERTICAL + ALTO_TITULO);
			dibujados.add(tercerPuesto);
			rectangulos.add(new Rectangle(fin.x, y, ANCHO, ALTO));
			alto = y + ALTO;
		}

		setPreferredSize(new Dimension(ancho, alto + MARGEN));
		revalidate();
	}

	// ============================================================
	// Dibujo
	// ============================================================

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (torneo == null) {
			g.drawString("Seleccione un torneo de la lista para ver su cuadro.", MARGEN, MARGEN + 10);
			return;
		}
		if (dibujados.isEmpty()) {
			g.drawString("El torneo aun no ha empezado: las llaves se generan cuando el administrador lo inicia.",
					MARGEN, MARGEN + 10);
			return;
		}

		dibujarLineas(g);
		Ronda rondaAnterior = null;
		for (int i = 0; i < dibujados.size(); i++) {
			Encuentro e = dibujados.get(i);
			Rectangle r = rectangulos.get(i);
			//El nombre de la ronda encima del primer encuentro de cada columna
			if (e.getRonda() != rondaAnterior) {
				g.setColor(Color.DARK_GRAY);
				g.setFont(getFont().deriveFont(Font.BOLD));
				g.drawString(e.getRonda().getEtiqueta(), r.x, r.y - 6);
				rondaAnterior = e.getRonda();
			}
			dibujarEncuentro(g, e, r);
		}
	}

	//Cada encuentro de una ronda se une con el encuentro que alimenta en la ronda siguiente:
	//los encuentros 2i y 2i+1 de una columna van al encuentro i de la siguiente
	private void dibujarLineas(Graphics g) {
		g.setColor(Color.GRAY);
		for (int i = 0; i < dibujados.size(); i++) {
			Encuentro e = dibujados.get(i);
			if (e.getRonda() == Ronda.TERCER_PUESTO || e.getRonda() == Ronda.FINAL) {
				continue;
			}
			Rectangle hijo = rectangulos.get(i);
			Rectangle padre = buscarPadre(i);
			if (padre != null) {
				int xMedio = hijo.x + ANCHO + ESPACIO_HORIZONTAL / 2;
				int yHijo = hijo.y + ALTO / 2;
				int yPadre = padre.y + ALTO / 2;
				g.drawLine(hijo.x + ANCHO, yHijo, xMedio, yHijo);
				g.drawLine(xMedio, yHijo, xMedio, yPadre);
				g.drawLine(xMedio, yPadre, padre.x, yPadre);
			}
		}
	}

	//El rectangulo del encuentro de la ronda siguiente al que va el ganador del encuentro en la posicion i
	private Rectangle buscarPadre(int i) {
		Ronda ronda = dibujados.get(i).getRonda();
		int primeroDeLaRonda = dibujados.indexOf(primeroDe(ronda));
		int posicionEnRonda = i - primeroDeLaRonda;
		int primeroSiguiente = primeroDeLaRonda + cuantosEn(ronda);
		int indicePadre = primeroSiguiente + posicionEnRonda / 2;
		if (indicePadre < dibujados.size() && dibujados.get(indicePadre).getRonda() != Ronda.TERCER_PUESTO) {
			return rectangulos.get(indicePadre);
		}
		return null;
	}

	private Encuentro primeroDe(Ronda ronda) {
		for (Encuentro e : dibujados) {
			if (e.getRonda() == ronda) {
				return e;
			}
		}
		return null;
	}

	private int cuantosEn(Ronda ronda) {
		int cuantos = 0;
		for (Encuentro e : dibujados) {
			if (e.getRonda() == ronda) {
				cuantos++;
			}
		}
		return cuantos;
	}

	//Rectangulo con los dos rivales: el ganador en verde y negrita, el marcador al lado del ganador
	private void dibujarEncuentro(Graphics g, Encuentro e, Rectangle r) {
		g.setColor(e == seleccionado ? new Color(255, 240, 170) : new Color(240, 244, 250));
		g.fillRect(r.x, r.y, r.width, r.height);
		g.setColor(e == seleccionado ? Color.ORANGE : Color.GRAY);
		g.drawRect(r.x, r.y, r.width, r.height);
		g.drawLine(r.x, r.y + ALTO / 2, r.x + ANCHO, r.y + ALTO / 2);

		dibujarRival(g, e, e.getParticipanteA(), r.x + 5, r.y + ALTO / 2 - 6);
		dibujarRival(g, e, e.getParticipanteB(), r.x + 5, r.y + ALTO - 6);
	}

	private void dibujarRival(Graphics g, Encuentro e, ParticipanteTorneo p, int x, int y) {
		String texto;
		if (p == null) {
			texto = e.esBye() ? "(bye)" : "por definir";
		} else {
			texto = p.getNombre();
		}
		boolean gano = p != null && p == e.getGanador();
		if (gano && !e.esBye() && e.getMarcador() != null) {
			texto = texto + "  " + e.getMarcador();
		}
		g.setColor(gano ? new Color(0, 120, 0) : (p == null ? Color.GRAY : Color.BLACK));
		g.setFont(getFont().deriveFont(gano ? Font.BOLD : Font.PLAIN));
		g.drawString(texto, x, y);
	}

	// ============================================================
	// Clic en un encuentro
	// ============================================================

	@Override
	public void mouseClicked(MouseEvent e) {
		seleccionado = null;
		for (int i = 0; i < rectangulos.size(); i++) {
			if (rectangulos.get(i).contains(e.getX(), e.getY())) {
				seleccionado = dibujados.get(i);
			}
		}
		repaint();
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
