package interfaz.graficas;

import java.awt.Color;
import java.awt.Graphics;
import java.util.Map;

/**
 * Grafica de pastel: cada dato es una porcion proporcional a su valor, con la leyenda a la derecha.
 */
public class GraficaPastel extends Grafica {

	private static final long serialVersionUID = 1L;

	@Override
	protected void dibujar(Graphics g, int x, int y, int ancho, int alto) {
		long total = total();
		int diametro = Math.min(ancho - 250, alto);
		//Cada porcion empieza donde termino la anterior. Se calcula con el acumulado para que la ultima
		//porcion cierre exactamente en 360 grados aunque haya redondeos.
		long acumulado = 0;
		int anguloAnterior = 0;
		int i = 0;
		for (Map.Entry<String, Long> dato : datos.entrySet()) {
			acumulado += dato.getValue();
			int angulo = (int) Math.round(360.0 * acumulado / total);
			g.setColor(COLORES[i % COLORES.length]);
			g.fillArc(x, y, diametro, diametro, anguloAnterior, angulo - anguloAnterior);

			//Leyenda: cuadrito del color, nombre, valor y porcentaje
			int yLeyenda = y + 20 + i * 25;
			g.fillRect(x + diametro + 30, yLeyenda - 12, 14, 14);
			g.setColor(Color.BLACK);
			long porcentaje = Math.round(100.0 * dato.getValue() / total);
			g.drawString(dato.getKey() + ": " + dato.getValue() + " (" + porcentaje + "%)", x + diametro + 52, yLeyenda);

			anguloAnterior = angulo;
			i++;
		}
	}
}
