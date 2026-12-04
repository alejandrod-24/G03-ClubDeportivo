package interfaz.principal;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Locale;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

import global.Reloj;
import interfaz.comun.Formulario;

public class PanelReloj extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones
	private static final String CAMBIAR = "cambiar";

	private static final String AVANZAR_DIAS = "Avanzar días";
	private static final String AVANZAR_HORAS = "Avanzar horas";
	private static final String FIJAR = "Fijar fecha y hora";
	private static final String RESTABLECER = "Volver a la hora real";

	//Atributos
	private final JFrame ventana;

	private JLabel etiquetaFecha;
	private JButton btnCambiar;

	//Constructor
	public PanelReloj(JFrame ventana) {
		this.ventana = ventana;

		etiquetaFecha = new JLabel();

		btnCambiar = new JButton("Cambiar fecha y hora (simulación)");
		btnCambiar.setActionCommand(CAMBIAR);
		btnCambiar.addActionListener(this);

		setLayout(new FlowLayout(FlowLayout.RIGHT));
		add(etiquetaFecha);
		add(btnCambiar);

		actualizar();
	}

	public void actualizar() {
		LocalDateTime ahora = Reloj.ahora();
		String dia = ahora.getDayOfWeek().getDisplayName(TextStyle.FULL, Locale.forLanguageTag("es"));

		etiquetaFecha.setText("Fecha del club: " + dia + " " + ahora.toLocalDate() + " " + ahora.toLocalTime());
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(CAMBIAR)) {
			String[] opciones = { AVANZAR_DIAS, AVANZAR_HORAS, FIJAR, RESTABLECER };
			Object escogida = JOptionPane.showInputDialog(ventana, "¿Qué cambio quiere hacer?", "Fecha simulada",
					JOptionPane.QUESTION_MESSAGE, null, opciones, opciones[0]);

			if (escogida == null) {
				return;
			}

			try {
				if (escogida.equals(AVANZAR_DIAS)) {
					String dias = JOptionPane.showInputDialog(ventana, "¿Cuántos días?", "1");
					if (dias == null) {
						return;
					}
					Reloj.avanzarDias(Formulario.leerEntero(dias, "Los días"));

				} else if (escogida.equals(AVANZAR_HORAS)) {
					String horas = JOptionPane.showInputDialog(ventana, "¿Cuántas horas?", "1");
					if (horas == null) {
						return;
					}
					Reloj.avanzarHoras(Formulario.leerEntero(horas, "Las horas"));

				} else if (escogida.equals(FIJAR)) {
					String textoFecha = JOptionPane.showInputDialog(ventana, "Fecha (AAAA-MM-DD)", Reloj.hoy().toString());
					if (textoFecha == null) {
						return;
					}
					String textoHora = JOptionPane.showInputDialog(ventana, "Hora (ej. 9 o 9:30)", "7");
					if (textoHora == null) {
						return;
					}
					LocalDate fecha = Formulario.leerFecha(textoFecha);
					LocalTime hora = Formulario.leerHora(textoHora);
					Reloj.fijar(fecha.atTime(hora));

				} else if (escogida.equals(RESTABLECER)) {
					Reloj.restablecer();
				}
			} catch (RuntimeException ex) {
				JOptionPane.showMessageDialog(ventana, ex.getMessage(), "No se pudo cambiar la fecha", JOptionPane.ERROR_MESSAGE);
			}

			actualizar();

			if (ventana instanceof VentanaPrincipal) {
				((VentanaPrincipal) ventana).actualizarPanelActual();
			}
		}
	}
}
