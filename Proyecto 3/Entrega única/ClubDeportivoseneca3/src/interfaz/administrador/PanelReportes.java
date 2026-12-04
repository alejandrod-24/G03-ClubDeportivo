package interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import administracion.TipoPeriodo;
import global.Club;
import instalaciones.Reserva;
import interfaz.comun.Formulario;
import partidos.Partido;

public class PanelReportes extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones
	private static final String HISTORIAL_RESERVAS = "historialReservas";
	private static final String HISTORIAL_PARTIDOS = "historialPartidos";
	private static final String HISTORIAL_SESIONES = "historialSesiones";
	private static final String REPORTE_VENTAS = "reporteVentas";
	private static final String REPORTE_ASISTENCIAS = "reporteAsistencias";
	private static final String REPORTE_RESULTADOS = "reporteResultados";
	private static final String REPORTE_RANKINGS = "reporteRankings";

	//Atributos
	private final VentanaAdministrador ventana;

	private JTextField textoDeporte;
	private JTextField textoDesdeHistorial;
	private JTextField textoHastaHistorial;
	private JTextField textoInstalacion;
	private JTextField textoLogin;

	private JTextField textoDesdeReporte;
	private JTextField textoHastaReporte;
	private JComboBox<TipoPeriodo> comboPeriodo;

	private JTextArea areaResultado;

	//Constructor
	public PanelReportes(VentanaAdministrador ventana) {
		this.ventana = ventana;

		textoDeporte = new JTextField(12);
		textoDesdeHistorial = new JTextField(12);
		textoHastaHistorial = new JTextField(12);
		textoInstalacion = new JTextField(12);
		textoLogin = new JTextField(12);
		JPanel camposHistorial = Formulario.campos();
		Formulario.agregar(camposHistorial, "Deporte", textoDeporte);
		Formulario.agregar(camposHistorial, "Desde (AAAA-MM-DD)", textoDesdeHistorial);
		Formulario.agregar(camposHistorial, "Hasta (AAAA-MM-DD)", textoHastaHistorial);
		Formulario.agregar(camposHistorial, "Código de instalación", textoInstalacion);
		Formulario.agregar(camposHistorial, "Login de la persona", textoLogin);
		JPanel cajaHistorial = Formulario.caja("Historiales (campos vacíos = sin filtro)", camposHistorial,
				Formulario.boton("Reservas", HISTORIAL_RESERVAS, this),
				Formulario.boton("Partidos", HISTORIAL_PARTIDOS, this),
				Formulario.boton("Sesiones", HISTORIAL_SESIONES, this));

		textoDesdeReporte = new JTextField(12);
		textoHastaReporte = new JTextField(12);
		comboPeriodo = new JComboBox<>(TipoPeriodo.values());
		JPanel camposReporte = Formulario.campos();
		Formulario.agregar(camposReporte, "Desde (AAAA-MM-DD)", textoDesdeReporte);
		Formulario.agregar(camposReporte, "Hasta (AAAA-MM-DD)", textoHastaReporte);
		Formulario.agregar(camposReporte, "Agrupar ventas por", comboPeriodo);
		JPanel cajaReporte = Formulario.caja("Reportes por periodo (vacío = hoy)", camposReporte,
				Formulario.boton("Ventas", REPORTE_VENTAS, this),
				Formulario.boton("Asistencias", REPORTE_ASISTENCIAS, this),
				Formulario.boton("Resultados", REPORTE_RESULTADOS, this),
				Formulario.boton("Rankings", REPORTE_RANKINGS, this));

		areaResultado = Formulario.areaResultados();
		JScrollPane scrollResultado = new JScrollPane(areaResultado);
		scrollResultado.setBorder(BorderFactory.createTitledBorder("Resultado"));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaHistorial, cajaReporte), BorderLayout.WEST);
		add(scrollResultado, BorderLayout.CENTER);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		Club club = ventana.getClub();
		try {
			if (comando.equals(HISTORIAL_RESERVAS)) {
				List<Reserva> reservas = club.historialReservas(deporte(), desdeHistorial(), hastaHistorial(), instalacion(), login());
				mostrar(Formulario.textoDe("Historial de reservas", reservas));

			} else if (comando.equals(HISTORIAL_PARTIDOS)) {
				List<Partido> partidos = club.historialPartidos(deporte(), desdeHistorial(), hastaHistorial(), login());
				mostrar(Formulario.textoDe("Historial de partidos", partidos));

			} else if (comando.equals(HISTORIAL_SESIONES)) {
				List<String> sesiones = club.historialSesiones(deporte(), desdeHistorial(), hastaHistorial(), instalacion(), login());
				mostrar(Formulario.textoDe("Historial de sesiones de entrenamiento", sesiones));

			} else if (comando.equals(REPORTE_VENTAS)) {
				TipoPeriodo tipo = (TipoPeriodo) comboPeriodo.getSelectedItem();
				mostrar(club.reporteVentas(desdeReporte(), hastaReporte(), tipo));

			} else if (comando.equals(REPORTE_ASISTENCIAS)) {
				mostrar(club.reporteAsistencias(desdeReporte(), hastaReporte()));

			} else if (comando.equals(REPORTE_RESULTADOS)) {
				mostrar(club.reporteResultados(desdeReporte(), hastaReporte()));

			} else if (comando.equals(REPORTE_RANKINGS)) {
				mostrar(club.reporteRankings(desdeReporte(), hastaReporte()));
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private void mostrar(String texto) {
		areaResultado.setText(texto);
		areaResultado.setCaretPosition(0);
	}

	private String deporte() {
		return Formulario.textoONulo(textoDeporte.getText());
	}

	private String instalacion() {
		return Formulario.textoONulo(textoInstalacion.getText());
	}

	private String login() {
		return Formulario.textoONulo(textoLogin.getText());
	}

	private LocalDate desdeHistorial() {
		return fechaOpcional(textoDesdeHistorial.getText());
	}

	private LocalDate hastaHistorial() {
		return fechaOpcional(textoHastaHistorial.getText());
	}

	private LocalDate desdeReporte() {
		return Formulario.leerFecha(textoDesdeReporte.getText());
	}

	private LocalDate hastaReporte() {
		return Formulario.leerFecha(textoHastaReporte.getText());
	}

	private LocalDate fechaOpcional(String texto) {
		if (texto.isBlank()) {
			return null;
		}
		return Formulario.leerFecha(texto);
	}
}
