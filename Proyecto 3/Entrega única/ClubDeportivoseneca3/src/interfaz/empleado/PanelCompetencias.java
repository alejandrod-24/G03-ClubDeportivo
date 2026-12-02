package interfaz.empleado;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import competencias.Fase;
import deportes.DeporteConjunto;
import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;
import partidos.PartidoCompetencia;

/**
 * Competencias externas (ASCUN y Torneo de los Cerros): inscripcion, nomina y partidos (solo entrenadores).
 *
 * La caja "Competencia" tiene el nombre, la temporada y el equipo que usan las demas opciones.
 * Al abrir la pantalla se listan las competencias del club.
 */
public class PanelCompetencias extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String INSCRIBIR_EQUIPO = "inscribirEquipo";
	private static final String DEFINIR_NOMINA = "definirNomina";
	private static final String PROGRAMAR_PARTIDO = "programarPartido";
	private static final String REGISTRAR_PARTIDO = "registrarPartido";
	private static final String VER = "ver";

	//Atributos
	private final VentanaEmpleado ventana;
	private JTextArea areaResultados;
	private JTextField textoCompetencia;
	private JTextField textoTemporada;
	private JComboBox<String> comboDeporte;
	private JTextField textoEquipo;
	private JTextField textoNomina;
	private JTextField textoRival;
	private JTextField textoEscenario;
	private JTextField textoFecha;
	private JComboBox<Fase> comboFase;
	private JTextField textoId;
	private JTextField textoAlineacion;
	private JTextField textoMarcadorClub;
	private JTextField textoMarcadorRival;

	//Constructor
	public PanelCompetencias(VentanaEmpleado ventana) {
		this.ventana = ventana;
		areaResultados = Formulario.areaResultados();

		// Caja: Competencia y equipo (datos comunes)
		textoCompetencia = new JTextField(12);
		textoTemporada = new JTextField(12);
		comboDeporte = new JComboBox<>();
		for (DeporteConjunto d : ventana.getClub().getDeportesConjunto()) {
			comboDeporte.addItem(d.getNombre());
		}
		textoEquipo = new JTextField(12);
		JPanel camposCompetencia = Formulario.campos();
		Formulario.agregar(camposCompetencia, "Competencia", textoCompetencia);
		Formulario.agregar(camposCompetencia, "Temporada", textoTemporada);
		Formulario.agregar(camposCompetencia, "Deporte del equipo", comboDeporte);
		Formulario.agregar(camposCompetencia, "Equipo", textoEquipo);
		JPanel cajaCompetencia = Formulario.caja("Competencia y equipo", camposCompetencia,
				Formulario.boton("Ver resumen", VER, this),
				Formulario.boton("Inscribir equipo", INSCRIBIR_EQUIPO, this));

		// Caja: Nomina
		textoNomina = new JTextField(12);
		JPanel camposNomina = Formulario.campos();
		Formulario.agregar(camposNomina, "Logins (separados por coma)", textoNomina);
		JPanel cajaNomina = Formulario.caja("Nomina del equipo", camposNomina,
				Formulario.boton("Definir nomina", DEFINIR_NOMINA, this));

		// Caja: Programar partido
		textoRival = new JTextField(12);
		textoEscenario = new JTextField(12);
		textoFecha = new JTextField(12);
		comboFase = new JComboBox<>(Fase.values());
		JPanel camposProgramar = Formulario.campos();
		Formulario.agregar(camposProgramar, "Institucion rival", textoRival);
		Formulario.agregar(camposProgramar, "Escenario", textoEscenario);
		Formulario.agregar(camposProgramar, "Fecha (vacio = hoy)", textoFecha);
		Formulario.agregar(camposProgramar, "Fase", comboFase);
		JPanel cajaProgramar = Formulario.caja("Programar partido del equipo", camposProgramar,
				Formulario.boton("Programar", PROGRAMAR_PARTIDO, this));

		// Caja: Registrar partido
		textoId = new JTextField(12);
		textoAlineacion = new JTextField(12);
		textoMarcadorClub = new JTextField(12);
		textoMarcadorRival = new JTextField(12);
		JPanel camposRegistrar = Formulario.campos();
		Formulario.agregar(camposRegistrar, "Id del partido (ej. P2)", textoId);
		Formulario.agregar(camposRegistrar, "Alineacion (logins)", textoAlineacion);
		Formulario.agregar(camposRegistrar, "Marcador del club", textoMarcadorClub);
		Formulario.agregar(camposRegistrar, "Marcador del rival", textoMarcadorRival);
		JPanel cajaRegistrar = Formulario.caja("Registrar partido", camposRegistrar,
				Formulario.boton("Registrar", REGISTRAR_PARTIDO, this));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaCompetencia, cajaNomina, cajaProgramar, cajaRegistrar), BorderLayout.WEST);
		add(new JScrollPane(areaResultados), BorderLayout.CENTER);
	}

	@Override
	public void actualizar() {
		areaResultados.setText(Formulario.textoDe("Competencias del club:", ventana.getClub().getCompetencias()));
	}

	private int leerTemporada() {
		return Formulario.leerEntero(textoTemporada.getText(), "La temporada");
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		String competencia = textoCompetencia.getText().trim();
		String equipo = textoEquipo.getText().trim();
		try {
			if (comando.equals(VER)) {
				areaResultados.setText(ventana.getClub().consultarCompetencia(competencia, leerTemporada()).generarResumen());
				areaResultados.setCaretPosition(0);
			} else if (comando.equals(INSCRIBIR_EQUIPO)) {
				ventana.getClub().inscribirEquipoEnCompetencia(competencia, leerTemporada(),
						(String) comboDeporte.getSelectedItem(), equipo);
				terminar(equipo + " quedo inscrito en " + competencia);
			} else if (comando.equals(DEFINIR_NOMINA)) {
				ventana.getClub().definirNomina(competencia, leerTemporada(), equipo,
						Formulario.leerLista(textoNomina.getText()));
				terminar("Nomina de " + equipo + " definida");
			} else if (comando.equals(PROGRAMAR_PARTIDO)) {
				PartidoCompetencia partido = ventana.getClub().programarPartidoCompetencia(competencia, leerTemporada(),
						equipo, textoRival.getText().trim(), textoEscenario.getText().trim(),
						Formulario.leerFecha(textoFecha.getText()), (Fase) comboFase.getSelectedItem());
				terminar("Programado: " + partido);
			} else if (comando.equals(REGISTRAR_PARTIDO)) {
				ventana.getClub().registrarPartidoCompetencia(textoId.getText().trim(),
						Formulario.leerLista(textoAlineacion.getText()),
						Formulario.leerEntero(textoMarcadorClub.getText(), "El marcador del club"),
						Formulario.leerEntero(textoMarcadorRival.getText(), "El marcador del rival"), new ArrayList<>());
				terminar("Partido registrado. Las estadisticas y tarjetas se agregan en la pantalla Partidos.");
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private void terminar(String mensaje) {
		ventana.guardar();
		ventana.mostrarMensaje(mensaje);
	}
}
