package interfaz.graficas;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Map;

/**
 * Grafica de barras verticales: una barra por dato, con el valor encima y el nombre debajo
 * La barra mas alta ocupa todo el alto disponible y las demas son proporcionales
 */
public class GraficaBarras extends Grafica {

	private static final long serialVersionUID = 1L;

	@Override
	protected void dibujar(Graphics g, int x, int y, int ancho, int alto) {
		long maximo = maximo();
		int base = y + alto - 20;
		int altoUtil = alto - 40;
		int espacio = ancho / datos.size();
		int anchoBarra = espacio * 2 / 3;

		//Eje horizontal
		g.setColor(Color.GRAY);
		g.drawLine(x, base, x + ancho, base);

		int i = 0;
		for (Map.Entry<String, Long> dato : datos.entrySet()) {
			int altoBarra = (int) (altoUtil * dato.getValue() / maximo);
			int xBarra = x + i * espacio + (espacio - anchoBarra) / 2;
			g.setColor(COLORES[i % COLORES.length]);
			g.fillRect(xBarra, base - altoBarra, anchoBarra, altoBarra);
			g.setColor(Color.BLACK);
			g.drawString(String.valueOf(dato.getValue()), xBarra, base - altoBarra - 5);
			g.drawString(dato.getKey(), xBarra, base + 15);
			i++;
		}
	}
}
