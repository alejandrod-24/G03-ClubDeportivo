package interfaz.empleado;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JComboBox;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import deportes.DeporteConjunto;
import interfaz.comun.Formulario;
import partidos.EstadisticaBaloncesto;
import partidos.EstadisticaFutbol;
import partidos.EstadisticaPadel;
import partidos.EstadisticaPartido;
import partidos.EstadisticaTenis;
import partidos.EstadisticaTenisDeMesa;
import partidos.EstadisticaVoleibol;
import partidos.PartidoInterno;

/**
 * Partidos internos y resultados de partidos de practica (solo entrenadores).
 *
 * La caja "Partido" tiene el id que usan registrar resultado, estadistica, no jugado y resultado de practica.
 * Las estadisticas de un jugador se piden con cuadros de dialogo segun el deporte del partido
 * (como ConsolaEmpleado.leerEstadistica).
 */
public class PanelPartidos extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String PROGRAMAR_INTERNO = "programarInterno";
	private static final String RESULTADO_INTERNO = "resultadoInterno";
	private static final String ESTADISTICA = "estadistica";
	private static final String NO_JUGADO = "noJugado";
	private static final String SANCIONES = "sanciones";
	private static final String RESULTADO_PRACTICA = "resultadoPractica";

	//Atributos
	private final VentanaEmpleado ventana;
	private JTextArea areaResultados;
	private JComboBox<String> comboDeporte;
	private JTextField textoLocal;
	private JTextField textoVisitante;
	private JTextField textoFecha;
	private JTextField textoId;
	private JTextField textoAlineacionLocal;
	private JTextField textoAlineacionVisitante;
	private JTextField textoMarcadorLocal;
	private JTextField textoMarcadorVisitante;
	private JTextField textoJugador;

	//Constructor
	public PanelPartidos(VentanaEmpleado ventana) {
		this.ventana = ventana;
		areaResultados = Formulario.areaResultados();

		// Caja: Equipos (programar partido y sanciones)
		comboDeporte = new JComboBox<>();
		for (DeporteConjunto d : ventana.getClub().getDeportesConjunto()) {
			comboDeporte.addItem(d.getNombre());
		}
		textoLocal = new JTextField(12);
		textoVisitante = new JTextField(12);
		textoFecha = new JTextField(12);
		JPanel camposProgramar = Formulario.campos();
		Formulario.agregar(camposProgramar, "Deporte", comboDeporte);
		Formulario.agregar(camposProgramar, "Equipo local", textoLocal);
		Formulario.agregar(camposProgramar, "Equipo visitante", textoVisitante);
		Formulario.agregar(camposProgramar, "Fecha (vacio = hoy)", textoFecha);
		JPanel cajaProgramar = Formulario.caja("Partido interno", camposProgramar,
				Formulario.boton("Sanciones del local", SANCIONES, this),
				Formulario.boton("Programar", PROGRAMAR_INTERNO, this));

		// Caja: Resultado de un partido (interno o de practica)
		textoId = new JTextField(12);
		textoAlineacionLocal = new JTextField(12);
		textoAlineacionVisitante = new JTextField(12);
		textoMarcadorLocal = new JTextField(12);
		textoMarcadorVisitante = new JTextField(12);
		JPanel camposResultado = Formulario.campos();
		Formulario.agregar(camposResultado, "Id del partido (ej. P1)", textoId);
		Formulario.agregar(camposResultado, "Alineacion local (interno)", textoAlineacionLocal);
		Formulario.agregar(camposResultado, "Alineacion visitante (interno)", textoAlineacionVisitante);
		Formulario.agregar(camposResultado, "Marcador local / sets lado A", textoMarcadorLocal);
		Formulario.agregar(camposResultado, "Marcador visitante / sets lado B", textoMarcadorVisitante);
		JPanel cajaResultado = Formulario.caja("Resultado", camposResultado,
				Formulario.boton("No jugado", NO_JUGADO, this),
				Formulario.boton("Practica", RESULTADO_PRACTICA, this),
				Formulario.boton("Interno", RESULTADO_INTERNO, this));

		// Caja: Estadistica de un jugador (en el partido de la caja Resultado)
		textoJugador = new JTextField(12);
		JPanel camposEstadistica = Formulario.campos();
		Formulario.agregar(camposEstadistica, "Login del jugador", textoJugador);
		JPanel cajaEstadistica = Formulario.caja("Estadisticas y tarjetas de un jugador", camposEstadistica,
				Formulario.boton("Registrar estadistica", ESTADISTICA, this));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaProgramar, cajaResultado, cajaEstadistica), BorderLayout.WEST);
		add(new JScrollPane(areaResultados), BorderLayout.CENTER);
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		String deporte = (String) comboDeporte.getSelectedItem();
		String id = textoId.getText().trim();
		try {
			if (comando.equals(PROGRAMAR_INTERNO)) {
				PartidoInterno partido = ventana.getClub().programarPartidoInterno(deporte, textoLocal.getText().trim(),
						textoVisitante.getText().trim(), Formulario.leerFecha(textoFecha.getText()));
				terminar("Programado: " + partido);
			} else if (comando.equals(SANCIONES)) {
				String equipo = textoLocal.getText().trim();
				areaResultados.setText(Formulario.textoDe("Sanciones de " + equipo + ":",
						ventana.getClub().consultarSanciones(deporte, equipo)));
			} else if (comando.equals(RESULTADO_INTERNO)) {
				ventana.getClub().registrarResultadoInterno(id, Formulario.leerLista(textoAlineacionLocal.getText()),
						Formulario.leerLista(textoAlineacionVisitante.getText()), leerMarcadorLocal(), leerMarcadorVisitante());
				terminar("Resultado registrado. Las estadisticas y tarjetas se agregan en la caja de abajo.");
			} else if (comando.equals(RESULTADO_PRACTICA)) {
				ventana.getClub().registrarResultadoPractica(id, leerMarcadorLocal(), leerMarcadorVisitante(),
						new ArrayList<>());
				terminar("Resultado registrado y ELO actualizado. Las estadisticas se agregan en la caja de abajo.");
			} else if (comando.equals(NO_JUGADO)) {
				ventana.getClub().declararNoJugado(id);
				terminar("El partido " + id + " quedo como no jugado");
			} else if (comando.equals(ESTADISTICA)) {
				String deportePartido = ventana.getClub().buscarPartido(id).getDeporte().getNombre();
				EstadisticaPartido estadistica = leerEstadistica(deportePartido, textoJugador.getText().trim());
				ventana.getClub().registrarEstadistica(id, estadistica);
				terminar("Estadistica registrada: " + estadistica);
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private int leerMarcadorLocal() {
		return Formulario.leerEntero(textoMarcadorLocal.getText(), "El marcador local");
	}

	private int leerMarcadorVisitante() {
		return Formulario.leerEntero(textoMarcadorVisitante.getText(), "El marcador visitante");
	}

	private void terminar(String mensaje) {
		ventana.guardar();
		areaResultados.setText(mensaje);
		ventana.mostrarMensaje(mensaje);
	}

	// ============================================================
	// Estadisticas: un cuadro de dialogo por cada valor
	// ============================================================

	private EstadisticaPartido leerEstadistica(String deporte, String login) {
		switch (deporte) {
		case EstadisticaFutbol.DEPORTE:
			return new EstadisticaFutbol(login, pedirEntero("Goles"), pedirEntero("Asistencias"),
					pedirEntero("Tarjetas amarillas (0 a 2)"), pedirSiNo("Tarjeta roja?"));
		case EstadisticaBaloncesto.DEPORTE:
			return new EstadisticaBaloncesto(login, pedirEntero("Puntos"), pedirEntero("Rebotes"));
		case EstadisticaVoleibol.DEPORTE:
			return new EstadisticaVoleibol(login, pedirEntero("Aces"), pedirEntero("Bloqueos"));
		case EstadisticaTenis.DEPORTE:
			return new EstadisticaTenis(login, pedirEntero("Sets ganados"), pedirEntero("Games ganados"),
					pedirEntero("Aces"), pedirEntero("Errores no forzados"));
		case EstadisticaPadel.DEPORTE:
			return new EstadisticaPadel(login, pedirEntero("Sets ganados"), pedirEntero("Games ganados"),
					pedirEntero("Aces"), pedirEntero("Errores no forzados"));
		case EstadisticaTenisDeMesa.DEPORTE:
			return new EstadisticaTenisDeMesa(login, pedirEntero("Sets ganados"), pedirEntero("Puntos totales"));
		default:
			throw new IllegalArgumentException("No hay estadisticas definidas para " + deporte);
		}
	}

	private int pedirEntero(String mensaje) {
		String texto = JOptionPane.showInputDialog(this, mensaje + ":", "0");
		//Si cierra el cuadro de dialogo no se registra nada
		if (texto == null) {
			throw new IllegalArgumentException("Registro de la estadistica cancelado");
		}
		return Formulario.leerEntero(texto, mensaje);
	}

	private boolean pedirSiNo(String mensaje) {
		return JOptionPane.showConfirmDialog(this, mensaje, "Estadistica", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}
}
