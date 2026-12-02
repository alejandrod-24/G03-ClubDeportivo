package interfaz.comun;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.SwingConstants;

import global.Reloj;

/**
 * Metodos de ayuda para armar los paneles con el mismo molde que PanelConsultas: una caja con titulo,
 * una cuadricula etiqueta | campo y una fila de botones abajo. Tambien convierte el texto de los campos
 * (fechas, horas, numeros, listas) y si el texto no sirve lanza una excepcion con un mensaje claro,
 * que el panel muestra con ventana.mostrarError como cualquier rechazo del Club.
 */
public class Formulario {

	// ============================================================
	// Armar los paneles
	// ============================================================

	public static JButton boton(String texto, String comando, ActionListener oyente) {
		JButton boton = new JButton(texto);
		boton.setActionCommand(comando);
		boton.addActionListener(oyente);
		return boton;
	}

	//Cuadricula de dos columnas: etiqueta | campo
	public static JPanel campos() {
		return new JPanel(new GridLayout(0, 2, 5, 5));
	}

	public static void agregar(JPanel campos, String etiqueta, JComponent componente) {
		campos.add(new JLabel(etiqueta + ": ", SwingConstants.RIGHT));
		campos.add(componente);
	}

	//Caja con titulo: los campos al centro (pueden ser null) y los botones abajo a la derecha
	public static JPanel caja(String titulo, JPanel campos, JButton... botones) {
		JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		for (JButton boton : botones) {
			filaBotones.add(boton);
		}
		JPanel caja = new JPanel(new BorderLayout());
		caja.setBorder(BorderFactory.createTitledBorder(titulo));
		if (campos != null) {
			caja.add(campos, BorderLayout.CENTER);
		}
		caja.add(filaBotones, BorderLayout.SOUTH);
		return caja;
	}

	//Columna de cajas, cada una con su alto natural (como en PanelConsultas), con scroll si no cabe
	public static JScrollPane columna(JPanel... cajas) {
		JPanel columna = new JPanel();
		columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
		for (JPanel caja : cajas) {
			columna.add(caja);
		}
		JPanel arriba = new JPanel(new BorderLayout());
		arriba.add(columna, BorderLayout.NORTH);
		JScrollPane scroll = new JScrollPane(arriba);
		scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
		return scroll;
	}

	public static JTextArea areaResultados() {
		JTextArea area = new JTextArea();
		area.setEditable(false);
		return area;
	}

	//El titulo y un renglon por elemento
	public static String textoDe(String titulo, List<?> lista) {
		String texto = titulo + "\n";
		if (lista.isEmpty()) {
			texto = texto + "  (vacio)\n";
		}
		for (Object elemento : lista) {
			texto = texto + "  - " + elemento + "\n";
		}
		return texto;
	}

	// ============================================================
	// Leer los campos
	// ============================================================

	//Vacio = null (para los parametros opcionales del Club)
	public static String textoONulo(String texto) {
		texto = texto.trim();
		return texto.isEmpty() ? null : texto;
	}

	//Formato AAAA-MM-DD; vacio = hoy segun el reloj del club
	public static LocalDate leerFecha(String texto) {
		texto = texto.trim();
		if (texto.isEmpty()) {
			return Reloj.hoy();
		}
		try {
			return LocalDate.parse(texto);
		} catch (RuntimeException e) {
			throw new IllegalArgumentException("La fecha '" + texto + "' no es valida. Use AAAA-MM-DD, por ejemplo 2026-10-19");
		}
	}

	//Acepta "9", "9:00" o "09:30"
	public static LocalTime leerHora(String texto) {
		texto = texto.trim();
		try {
			if (!texto.contains(":")) {
				return LocalTime.of(Integer.parseInt(texto), 0);
			}
			if (texto.indexOf(':') == 1) {
				texto = "0" + texto;
			}
			return LocalTime.parse(texto);
		} catch (RuntimeException e) {
			throw new IllegalArgumentException("La hora '" + texto + "' no es valida. Use por ejemplo 9 o 9:30");
		}
	}

	public static int leerEntero(String texto, String campo) {
		try {
			return Integer.parseInt(texto.trim());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(campo + " debe ser un numero entero");
		}
	}

	//Vacio = porDefecto
	public static int leerEntero(String texto, String campo, int porDefecto) {
		return texto.trim().isEmpty() ? porDefecto : leerEntero(texto, campo);
	}

	public static long leerMonto(String texto, String campo) {
		try {
			return Long.parseLong(texto.trim());
		} catch (NumberFormatException e) {
			throw new IllegalArgumentException(campo + " debe ser un numero entero (sin puntos ni signo $)");
		}
	}

	//"ana, luis ,camila" -> [ana, luis, camila]
	public static List<String> leerLista(String texto) {
		List<String> valores = new ArrayList<>();
		for (String valor : texto.split(",")) {
			if (!valor.isBlank()) {
				valores.add(valor.trim());
			}
		}
		return valores;
	}
}
