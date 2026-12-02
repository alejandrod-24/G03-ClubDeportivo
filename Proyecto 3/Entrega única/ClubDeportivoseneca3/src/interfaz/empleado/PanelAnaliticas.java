package interfaz.empleado;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import deportes.Deporte;
import global.Reloj;
import interfaz.comun.Formulario;

/**
 * Analiticas de desempeno de un jugador o de un equipo o academia (solo entrenadores).
 * El periodo (desde - hasta) lo comparten las dos consultas.
 */
public class PanelAnaliticas extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String ANALITICAS_JUGADOR = "analiticasJugador";
	private static final String ANALITICAS_GRUPO = "analiticasGrupo";

	//Atributos
	private final VentanaEmpleado ventana;
	private JTextArea areaResultados;
	private JTextField textoDesde;
	private JTextField textoHasta;
	private JTextField textoJugador;
	private JComboBox<String> comboDeporte;
	private JTextField textoEquipo;

	//Constructor
	public PanelAnaliticas(VentanaEmpleado ventana) {
		this.ventana = ventana;
		areaResultados = Formulario.areaResultados();

		// Caja: Periodo (por defecto el ultimo mes)
		textoDesde = new JTextField(Reloj.hoy().minusMonths(1).toString(), 12);
		textoHasta = new JTextField(Reloj.hoy().toString(), 12);
		JPanel camposPeriodo = Formulario.campos();
		Formulario.agregar(camposPeriodo, "Desde (AAAA-MM-DD)", textoDesde);
		Formulario.agregar(camposPeriodo, "Hasta (AAAA-MM-DD)", textoHasta);
		JPanel cajaPeriodo = Formulario.caja("Periodo", camposPeriodo);

		// Caja: Jugador
		textoJugador = new JTextField(12);
		JPanel camposJugador = Formulario.campos();
		Formulario.agregar(camposJugador, "Login del jugador", textoJugador);
		JPanel cajaJugador = Formulario.caja("Un jugador", camposJugador,
				Formulario.boton("Ver analiticas", ANALITICAS_JUGADOR, this));

		// Caja: Grupo (equipo o academia)
		comboDeporte = new JComboBox<>();
		for (Deporte d : ventana.getClub().getDeportes()) {
			comboDeporte.addItem(d.getNombre());
		}
		textoEquipo = new JTextField(12);
		JPanel camposGrupo = Formulario.campos();
		Formulario.agregar(camposGrupo, "Deporte", comboDeporte);
		Formulario.agregar(camposGrupo, "Equipo (vacio = la academia)", textoEquipo);
		JPanel cajaGrupo = Formulario.caja("Un equipo o academia", camposGrupo,
				Formulario.boton("Ver analiticas", ANALITICAS_GRUPO, this));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaPeriodo, cajaJugador, cajaGrupo), BorderLayout.WEST);
		add(new JScrollPane(areaResultados), BorderLayout.CENTER);
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		try {
			LocalDate desde = Formulario.leerFecha(textoDesde.getText());
			LocalDate hasta = Formulario.leerFecha(textoHasta.getText());
			if (comando.equals(ANALITICAS_JUGADOR)) {
				areaResultados.setText(ventana.getClub().consultarAnaliticasJugador(textoJugador.getText().trim(), desde, hasta));
			} else if (comando.equals(ANALITICAS_GRUPO)) {
				areaResultados.setText(ventana.getClub().consultarAnaliticasGrupo((String) comboDeporte.getSelectedItem(),
						Formulario.textoONulo(textoEquipo.getText()), desde, hasta));
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}
}
