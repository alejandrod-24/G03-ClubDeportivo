package interfaz.jugador;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import deportes.DeporteConjunto;
import deportes.DeporteIndividual;
import deportes.InscripcionAcademia;
import deportes.Nivel;
import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;

/**
 * Inscribirse o retirarse de equipos (deportes de conjunto) y de academias (deportes de raqueta).
 * A la derecha se ve el perfil del socio, que muestra en que equipos y academias esta.
 */
public class PanelEquiposYAcademias extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String INSCRIBIRSE_EQUIPO = "inscribirseEquipo";
	private static final String RETIRARSE_EQUIPO = "retirarseEquipo";
	private static final String INSCRIBIRSE_ACADEMIA = "inscribirseAcademia";
	private static final String RETIRARSE_ACADEMIA = "retirarseAcademia";

	//Atributos
	private final VentanaJugador ventana;
	private JTextArea areaPerfil;
	private JComboBox<String> comboDeporteEquipo;
	private JTextField textoEquipo;
	private JTextField textoPosicion;
	private JTextField textoCamiseta;
	private JComboBox<String> comboDeporteAcademia;
	private JComboBox<Nivel> comboNivel;
	private JTextField textoElo;

	//Constructor
	public PanelEquiposYAcademias(VentanaJugador ventana) {
		this.ventana = ventana;
		areaPerfil = Formulario.areaResultados();

		// Caja: Equipos (los mismos campos sirven para inscribirse y para retirarse)
		comboDeporteEquipo = new JComboBox<>();
		for (DeporteConjunto d : ventana.getClub().getDeportesConjunto()) {
			comboDeporteEquipo.addItem(d.getNombre());
		}
		textoEquipo = new JTextField(15);
		textoPosicion = new JTextField(15);
		textoCamiseta = new JTextField(15);
		JPanel camposEquipo = Formulario.campos();
		Formulario.agregar(camposEquipo, "Deporte", comboDeporteEquipo);
		Formulario.agregar(camposEquipo, "Equipo", textoEquipo);
		Formulario.agregar(camposEquipo, "Posicion (solo inscribirse)", textoPosicion);
		Formulario.agregar(camposEquipo, "Camiseta (solo inscribirse)", textoCamiseta);
		JPanel cajaEquipos = Formulario.caja("Equipos", camposEquipo,
				Formulario.boton("Retirarme", RETIRARSE_EQUIPO, this),
				Formulario.boton("Inscribirme", INSCRIBIRSE_EQUIPO, this));

		// Caja: Academias
		comboDeporteAcademia = new JComboBox<>();
		for (DeporteIndividual d : ventana.getClub().getDeportesIndividuales()) {
			comboDeporteAcademia.addItem(d.getNombre());
		}
		comboNivel = new JComboBox<>(Nivel.values());
		textoElo = new JTextField("1500", 15);
		JPanel camposAcademia = Formulario.campos();
		Formulario.agregar(camposAcademia, "Deporte", comboDeporteAcademia);
		Formulario.agregar(camposAcademia, "Nivel inicial", comboNivel);
		Formulario.agregar(camposAcademia, "ELO inicial", textoElo);
		JPanel cajaAcademias = Formulario.caja("Academias", camposAcademia,
				Formulario.boton("Retirarme", RETIRARSE_ACADEMIA, this),
				Formulario.boton("Inscribirme", INSCRIBIRSE_ACADEMIA, this));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaEquipos, cajaAcademias), BorderLayout.WEST);
		add(new JScrollPane(areaPerfil), BorderLayout.CENTER);
	}

	//El perfil dice en que equipos y academias esta el socio
	@Override
	public void actualizar() {
		try {
			areaPerfil.setText(ventana.getClub().consultarPerfil());
		} catch (RuntimeException ex) {
			areaPerfil.setText(ex.getMessage());
		}
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		String deporteEquipo = (String) comboDeporteEquipo.getSelectedItem();
		String equipo = textoEquipo.getText().trim();
		String deporteAcademia = (String) comboDeporteAcademia.getSelectedItem();
		try {
			if (comando.equals(INSCRIBIRSE_EQUIPO)) {
				int camiseta = Formulario.leerEntero(textoCamiseta.getText(), "La camiseta");
				ventana.getClub().inscribirseEnEquipo(deporteEquipo, equipo, textoPosicion.getText().trim(), camiseta);
				terminar("Inscrito en " + equipo);
			} else if (comando.equals(RETIRARSE_EQUIPO)) {
				ventana.getClub().retirarseDeEquipo(deporteEquipo, equipo);
				terminar("Se retiro de " + equipo);
			} else if (comando.equals(INSCRIBIRSE_ACADEMIA)) {
				int elo = Formulario.leerEntero(textoElo.getText(), "El ELO inicial");
				InscripcionAcademia inscripcion = ventana.getClub().inscribirseEnAcademia(deporteAcademia,
						(Nivel) comboNivel.getSelectedItem(), elo);
				terminar("Inscrito en la academia de " + deporteAcademia + ": " + inscripcion);
			} else if (comando.equals(RETIRARSE_ACADEMIA)) {
				ventana.getClub().retirarseDeAcademia(deporteAcademia);
				terminar("Se retiro de la academia de " + deporteAcademia
						+ ". Sus reservas y practicas futuras de ese deporte se cancelaron.");
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private void terminar(String mensaje) {
		ventana.guardar();
		actualizar();
		ventana.mostrarMensaje(mensaje);
	}
}
