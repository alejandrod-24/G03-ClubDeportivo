package interfaz.graficas;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

import global.Club;
import global.Reloj;
import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;
import interfaz.principal.VentanaPrincipal;

/**
 * Graficas para el administrador
 * A la izquierda una caja por grafica con sus filtros y a la derecha el dibujo:
 * - Pastel: victorias / derrotas / empates de un equipo (filtro por tipo de partido) o de un jugador individual.
 * - Barras: ingresos sin impuestos de tienda, cafeteria y mensualidades en 5 dias.
 * - Lineas: evolucion semanal del ranking de un jugador de una academia.
 * - Adicional: en que horas se usan las instalaciones (reservas, practicas y sesiones de entrenamiento).
 * Los numeros los calcula el Club; este panel solo lee los filtros y le pasa el resultado a la grafica.
 */
public class PanelGraficas extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos
	private static final String PASTEL_EQUIPO = "pastelEquipo";
	private static final String PASTEL_JUGADOR = "pastelJugador";
	private static final String BARRAS = "barras";
	private static final String LINEAS = "lineas";
	private static final String ADICIONAL = "adicional";

	//Atributos
	private final VentanaPrincipal ventana;

	private JTextField textoDeporteResultados;
	private JTextField textoEquipo;
	private JTextField textoJugador;
	private JTextField textoTemporada;
	private JCheckBox checkInternos;
	private JCheckBox checkCompetencias;

	private JTextField textoDesdeIngresos;

	private JTextField textoDeporteRanking;
	private JTextField textoJugadorRanking;
	private JTextField textoDesdeRanking;
	private JTextField textoHastaRanking;

	private JTextField textoDeporteOcupacion;

	private CardLayout carta;
	private JPanel pDibujo;
	private GraficaPastel gPastel;
	private GraficaBarras gBarras;
	private GraficaLineas gLineas;
	
	private String ultimoComando;

	//Constructor
	public PanelGraficas(VentanaPrincipal ventana) {
		this.ventana = ventana;

		// Caja: Pastel de resultados
		textoDeporteResultados = new JTextField(12);
		textoEquipo = new JTextField(12);
		textoJugador = new JTextField(12);
		textoTemporada = new JTextField(String.valueOf(Reloj.hoy().getYear()), 12);
		checkInternos = new JCheckBox("Partidos internos", true);
		checkCompetencias = new JCheckBox("Competencias externas", true);
		JPanel camposResultados = Formulario.campos();
		Formulario.agregar(camposResultados, "Deporte", textoDeporteResultados);
		Formulario.agregar(camposResultados, "Equipo", textoEquipo);
		Formulario.agregar(camposResultados, "Jugador (login)", textoJugador);
		Formulario.agregar(camposResultados, "Temporada", textoTemporada);
		camposResultados.add(new JLabel("Equipo:", JLabel.RIGHT));
		camposResultados.add(checkInternos);
		camposResultados.add(new JLabel());
		camposResultados.add(checkCompetencias);
		JPanel cajaResultados = Formulario.caja("Resultados de la temporada (pastel)", camposResultados,
				Formulario.boton("De un jugador", PASTEL_JUGADOR, this),
				Formulario.boton("De un equipo", PASTEL_EQUIPO, this));

		// Caja: Barras de ingresos
		textoDesdeIngresos = new JTextField(12);
		JPanel camposIngresos = Formulario.campos();
		Formulario.agregar(camposIngresos, "Desde (vacío = hoy)", textoDesdeIngresos);
		JPanel cajaIngresos = Formulario.caja("Ingresos de " + Club.DIAS_INGRESOS + " días sin impuestos (barras)",
				camposIngresos, Formulario.boton("Ver ingresos", BARRAS, this));

		// Caja: Lineas de ranking
		textoDeporteRanking = new JTextField(12);
		textoJugadorRanking = new JTextField(12);
		textoDesdeRanking = new JTextField(12);
		textoHastaRanking = new JTextField(12);
		JPanel camposRanking = Formulario.campos();
		Formulario.agregar(camposRanking, "Deporte", textoDeporteRanking);
		Formulario.agregar(camposRanking, "Jugador (login)", textoJugadorRanking);
		Formulario.agregar(camposRanking, "Desde", textoDesdeRanking);
		Formulario.agregar(camposRanking, "Hasta (vacío = hoy)", textoHastaRanking);
		JPanel cajaRanking = Formulario.caja("Evolución semanal del ranking (líneas)", camposRanking,
				Formulario.boton("Ver ranking", LINEAS, this));

		// Caja: Grafica adicional
		textoDeporteOcupacion = new JTextField(12);
		JPanel camposOcupacion = Formulario.campos();
		Formulario.agregar(camposOcupacion, "Deporte (vacío = todos)", textoDeporteOcupacion);
		JPanel cajaOcupacion = Formulario.caja("Uso de instalaciones por hora (barras)", camposOcupacion,
				Formulario.boton("Ver uso", ADICIONAL, this));

		// A la derecha una carta por tipo de grafica 
		gPastel = new GraficaPastel();
		gBarras = new GraficaBarras();
		gLineas = new GraficaLineas();
		carta = new CardLayout();
		pDibujo = new JPanel(carta);
		pDibujo.add(gPastel, PASTEL_EQUIPO);
		pDibujo.add(gBarras, BARRAS);
		pDibujo.add(gLineas, LINEAS);

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaResultados, cajaIngresos, cajaRanking, cajaOcupacion), BorderLayout.WEST);
		add(pDibujo, BorderLayout.CENTER);
	}

	//La ventana lo llama cada vez que muestra este panel: vuelve a calcular la ultima grafica con los datos de hoy
	@Override
	public void actualizar() {
		if (ultimoComando != null) {
			mostrar(ultimoComando);
		}
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		mostrar(e.getActionCommand());
	}

	private void mostrar(String comando) {
		Club club = ventana.getClub();
		try {
			if (comando.equals(PASTEL_EQUIPO)) {
				String equipo = textoEquipo.getText().trim();
				int temporada = Formulario.leerEntero(textoTemporada.getText(), "La temporada");
				gPastel.setDatos("Resultados de " + equipo + " en " + temporada,
						club.resultadosDeEquipo(textoDeporteResultados.getText().trim(), equipo, temporada,
								checkInternos.isSelected(), checkCompetencias.isSelected()));
				carta.show(pDibujo, PASTEL_EQUIPO);

			} else if (comando.equals(PASTEL_JUGADOR)) {
				String jugador = textoJugador.getText().trim();
				int temporada = Formulario.leerEntero(textoTemporada.getText(), "La temporada");
				gPastel.setDatos("Resultados de " + jugador + " en " + temporada + " (partidos de práctica)",
						club.resultadosDeJugador(textoDeporteResultados.getText().trim(), jugador, temporada));
				carta.show(pDibujo, PASTEL_EQUIPO);

			} else if (comando.equals(BARRAS)) {
				LocalDate desde = Formulario.leerFecha(textoDesdeIngresos.getText());
				gBarras.setDatos("Ingresos sin impuestos del " + desde + " al " + desde.plusDays(Club.DIAS_INGRESOS - 1),
						club.ingresosPorRubro(desde));
				carta.show(pDibujo, BARRAS);

			} else if (comando.equals(LINEAS)) {
				String jugador = textoJugadorRanking.getText().trim();
				gLineas.setDatos("Ranking de " + jugador + " semana a semana",
						club.evolucionRanking(textoDeporteRanking.getText().trim(), jugador,
								Formulario.leerFecha(textoDesdeRanking.getText()),
								Formulario.leerFecha(textoHastaRanking.getText())));
				carta.show(pDibujo, LINEAS);

			} else if (comando.equals(ADICIONAL)) {
				String deporte = Formulario.textoONulo(textoDeporteOcupacion.getText());
				gBarras.setDatos("Actividades que empiezan en cada hora" + (deporte == null ? "" : " (" + deporte + ")"),
						club.ocupacionPorHora(deporte));
				carta.show(pDibujo, BARRAS);
			}
			ultimoComando = comando;
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}
}
