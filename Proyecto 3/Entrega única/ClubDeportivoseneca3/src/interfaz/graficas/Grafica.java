package interfaz.graficas;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.util.LinkedHashMap;
import java.util.Map;

import javax.swing.JPanel;

/**
 * Panel donde se dibuja una grafica con Java2D
 * Guarda los datos que le da el Club (nombre -> valor), dibuja el titulo y el mensaje cuando no hay datos
 * cada hija dibuja su forma en dibujar: GraficaPastel, GraficaBarras y GraficaLineas
 */
public abstract class Grafica extends JPanel {

	private static final long serialVersionUID = 1L;

	protected static final int MARGEN = 40;
	private static final int ALTO_TITULO = 30;

	protected static final Color[] COLORES = {new Color(46, 125, 50), new Color(198, 40, 40), new Color(117, 117, 117),
			new Color(21, 101, 192), new Color(239, 108, 0), new Color(106, 27, 154)};

	//Atributos
	private String titulo;
	protected Map<String, Long> datos;

	//Constructor
	protected Grafica() {
		datos = new LinkedHashMap<>();
		setBackground(Color.WHITE);
	}

	//Metodos
	public void setDatos(String titulo, Map<String, Long> datos) {
		this.titulo = titulo;
		this.datos = datos;
		repaint();
	}

	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		g.setColor(Color.BLACK);
		if (titulo == null) {
			g.drawString("Escoja los filtros a la izquierda y pulse el boton de la grafica.", MARGEN, MARGEN);
			return;
		}
		g.setFont(getFont().deriveFont(Font.BOLD, 15f));
		g.drawString(titulo, MARGEN, ALTO_TITULO);
		g.setFont(getFont());
		if (total() == 0) {
			g.drawString("No hay datos con estos filtros.", MARGEN, ALTO_TITULO + 30);
			return;
		}
		//El area que queda debajo del titulo
		dibujar(g, MARGEN, ALTO_TITULO + 20, getWidth() - 2 * MARGEN, getHeight() - ALTO_TITULO - 20 - MARGEN);
	}

	//Cada grafica dibuja su forma dentro del rectangulo (x, y, ancho, alto)
	protected abstract void dibujar(Graphics g, int x, int y, int ancho, int alto);

	protected long total() {
		long total = 0;
		for (long valor : datos.values()) {
			total += valor;
		}
		return total;
	}

	protected long maximo() {
		long maximo = 0;
		for (long valor : datos.values()) {
			maximo = Math.max(maximo, valor);
		}
		return maximo;
	}
}
