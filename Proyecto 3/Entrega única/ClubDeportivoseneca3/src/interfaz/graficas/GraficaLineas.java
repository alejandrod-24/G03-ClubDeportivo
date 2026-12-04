package interfaz.graficas;

import java.awt.Color;
import java.awt.Graphics;
import java.util.ArrayList;
import java.util.List;

/**
 * Grafica de lineas: un punto por dato, de izquierda a derecha en el orden en que llegan, unidos con lineas
 * El alto de cada punto va del valor minimo al maximo
 */
public class GraficaLineas extends Grafica {

	private static final long serialVersionUID = 1L;

	@Override
	protected void dibujar(Graphics g, int x, int y, int ancho, int alto) {
		List<String> nombres = new ArrayList<>(datos.keySet());
		List<Long> valores = new ArrayList<>(datos.values());
		long minimo = valores.get(0);
		for (long valor : valores) {
			minimo = Math.min(minimo, valor);
		}
		long rango = Math.max(1, maximo() - minimo);
		int base = y + alto - 20;
		int altoUtil = alto - 40;
		//Se deja un margen a los lados para que quepan los textos del primer y el ultimo punto
		int espacio = nombres.size() > 1 ? (ancho - 80) / (nombres.size() - 1) : 0;

		//Ejes
		g.setColor(Color.GRAY);
		g.drawLine(x, base, x + ancho, base);
		g.drawLine(x, y, x, base);

		int xAnterior = 0;
		int yAnterior = 0;
		for (int i = 0; i < nombres.size(); i++) {
			int xPunto = x + 40 + i * espacio;
			//El punto mas bajo queda 20 pixeles sobre el eje para que su valor no tape las fechas
			int yPunto = base - 20 - (int) ((altoUtil - 20) * (valores.get(i) - minimo) / rango);
			g.setColor(COLORES[3]);
			if (i > 0) {
				g.drawLine(xAnterior, yAnterior, xPunto, yPunto);
			}
			g.fillOval(xPunto - 4, yPunto - 4, 8, 8);
			g.setColor(Color.BLACK);
			g.drawString(String.valueOf(valores.get(i)), xPunto - 10, yPunto - 8);
			g.drawString(nombres.get(i), xPunto - 30, base + 15);
			xAnterior = xPunto;
			yAnterior = yPunto;
		}
	}
}
