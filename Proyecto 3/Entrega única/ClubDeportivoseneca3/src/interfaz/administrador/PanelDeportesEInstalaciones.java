package interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import competencias.Competencia;
import deportes.Categoria;
import deportes.DeporteIndividual;
import deportes.Equipo;
import global.Club;
import instalaciones.Instalacion;
import interfaz.comun.Formulario;

/**
 * Equipos, instalaciones y competencias externas.
 */
public class PanelDeportesEInstalaciones extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String CREAR_EQUIPO = "crearEquipo";
	private static final String BAJA_EQUIPO = "bajaEquipo";
	private static final String CREAR_INSTALACION = "crearInstalacion";
	private static final String EDITAR_INSTALACION = "editarInstalacion";
	private static final String DESACTIVAR_INSTALACION = "desactivarInstalacion";
	private static final String CREAR_COMPETENCIA = "crearCompetencia";
	private static final String FINALIZAR_COMPETENCIA = "finalizarCompetencia";

	private static final String CERROS = "Torneo de los Cerros";
	private static final String ASCUN = "ASCUN";

	//Atributos
	private final VentanaAdministrador ventana;

	private JTextField textoDeporteEquipo;
	private JTextField textoNombreEquipo;
	private JComboBox<Categoria> comboCategoriaEquipo;
	private JTextField textoCupoEquipo;

	private JTextField textoCodigoInstalacion;
	private JTextField textoNombreInstalacion;
	private JTextField textoDeporteInstalacion;
	private JTextField textoCapacidad;
	private JCheckBox checkTechada;

	private JComboBox<String> comboTipoCompetencia;
	private JTextField textoNombreCompetencia;
	private JTextField textoTemporada;
	private JTextField textoDeporteCompetencia;
	private JComboBox<Categoria> comboCategoriaCompetencia;
	private JTextField textoInstituciones;

	//Constructor
	public PanelDeportesEInstalaciones(VentanaAdministrador ventana) {
		this.ventana = ventana;

		// Caja: Equipos
		textoDeporteEquipo = new JTextField(15);
		textoNombreEquipo = new JTextField(15);
		comboCategoriaEquipo = new JComboBox<>(Categoria.values());
		textoCupoEquipo = new JTextField(15);
		JPanel camposEquipo = Formulario.campos();
		Formulario.agregar(camposEquipo, "Deporte", textoDeporteEquipo);
		Formulario.agregar(camposEquipo, "Nombre del equipo", textoNombreEquipo);
		Formulario.agregar(camposEquipo, "Categoría", comboCategoriaEquipo);
		Formulario.agregar(camposEquipo, "Cupo máximo", textoCupoEquipo);
		JPanel cajaEquipo = Formulario.caja("Equipos", camposEquipo,
				Formulario.boton("Dar de baja", BAJA_EQUIPO, this),
				Formulario.boton("Crear equipo", CREAR_EQUIPO, this));

		// Caja: Instalaciones
		textoCodigoInstalacion = new JTextField(15);
		textoNombreInstalacion = new JTextField(15);
		textoDeporteInstalacion = new JTextField(15);
		textoCapacidad = new JTextField(15);
		checkTechada = new JCheckBox("Techada");
		JPanel camposInstalacion = Formulario.campos();
		Formulario.agregar(camposInstalacion, "Código", textoCodigoInstalacion);
		Formulario.agregar(camposInstalacion, "Nombre", textoNombreInstalacion);
		Formulario.agregar(camposInstalacion, "Deporte", textoDeporteInstalacion);
		Formulario.agregar(camposInstalacion, "Capacidad", textoCapacidad);
		camposInstalacion.add(new JLabel());
		camposInstalacion.add(checkTechada);
		JPanel cajaInstalacion = Formulario.caja("Instalaciones", camposInstalacion,
				Formulario.boton("Desactivar", DESACTIVAR_INSTALACION, this),
				Formulario.boton("Editar", EDITAR_INSTALACION, this),
				Formulario.boton("Crear", CREAR_INSTALACION, this));

		// Caja: Competencias externas
		comboTipoCompetencia = new JComboBox<>(new String[] {CERROS, ASCUN});
		textoNombreCompetencia = new JTextField(15);
		textoTemporada = new JTextField(15);
		textoDeporteCompetencia = new JTextField(15);
		comboCategoriaCompetencia = new JComboBox<>(Categoria.values());
		textoInstituciones = new JTextField(15);
		JPanel camposCompetencia = Formulario.campos();
		Formulario.agregar(camposCompetencia, "Tipo", comboTipoCompetencia);
		Formulario.agregar(camposCompetencia, "Nombre", textoNombreCompetencia);
		Formulario.agregar(camposCompetencia, "Temporada", textoTemporada);
		Formulario.agregar(camposCompetencia, "Deporte", textoDeporteCompetencia);
		Formulario.agregar(camposCompetencia, "Categoría", comboCategoriaCompetencia);
		Formulario.agregar(camposCompetencia, "Instituciones (separadas por coma)", textoInstituciones);
		JPanel cajaCompetencia = Formulario.caja("Competencias externas", camposCompetencia,
				Formulario.boton("Finalizar", FINALIZAR_COMPETENCIA, this),
				Formulario.boton("Crear", CREAR_COMPETENCIA, this));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaEquipo, cajaInstalacion, cajaCompetencia), BorderLayout.WEST);
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		Club club = ventana.getClub();
		try {
			if (comando.equals(CREAR_EQUIPO)) {
				Equipo equipo = club.crearEquipo(textoDeporteEquipo.getText().trim(), textoNombreEquipo.getText().trim(),
						(Categoria) comboCategoriaEquipo.getSelectedItem(),
						Formulario.leerEntero(textoCupoEquipo.getText(), "El cupo máximo"));
				terminar("Creado: " + equipo);

			} else if (comando.equals(BAJA_EQUIPO)) {
				String nombre = textoNombreEquipo.getText().trim();
				if (confirmar("Dar de baja el equipo " + nombre + "?")) {
					club.darDeBajaEquipo(textoDeporteEquipo.getText().trim(), nombre);
					terminar("El equipo " + nombre + " quedó dado de baja");
				}

			} else if (comando.equals(CREAR_INSTALACION)) {
				//Como en la consola: el tipo de instalacion depende de si el deporte es individual
				String deporte = textoDeporteInstalacion.getText().trim();
				int capacidad = Formulario.leerEntero(textoCapacidad.getText(), "La capacidad");
				Instalacion instalacion;
				if (club.buscarDeporte(deporte) instanceof DeporteIndividual) {
					instalacion = club.crearInstalacionIndividual(textoCodigoInstalacion.getText().trim(),
							textoNombreInstalacion.getText().trim(), deporte, capacidad, checkTechada.isSelected());
				} else {
					instalacion = club.crearInstalacionConjunto(textoCodigoInstalacion.getText().trim(),
							textoNombreInstalacion.getText().trim(), deporte, capacidad);
				}
				terminar("Creada: " + instalacion);

			} else if (comando.equals(EDITAR_INSTALACION)) {
				String codigo = textoCodigoInstalacion.getText().trim();
				club.editarInstalacion(codigo, textoNombreInstalacion.getText().trim(),
						Formulario.leerEntero(textoCapacidad.getText(), "La capacidad"));
				terminar("Instalación " + codigo + " actualizada");

			} else if (comando.equals(DESACTIVAR_INSTALACION)) {
				String codigo = textoCodigoInstalacion.getText().trim();
				if (confirmar("Desactivar la instalación " + codigo + "?")) {
					club.desactivarInstalacion(codigo);
					terminar("Instalación " + codigo + " desactivada");
				}

			} else if (comando.equals(CREAR_COMPETENCIA)) {
				String nombre = textoNombreCompetencia.getText().trim();
				int temporada = Formulario.leerEntero(textoTemporada.getText(), "La temporada");
				String deporte = textoDeporteCompetencia.getText().trim();
				Categoria categoria = (Categoria) comboCategoriaCompetencia.getSelectedItem();
				List<String> instituciones = Formulario.leerLista(textoInstituciones.getText());
				Competencia competencia;
				if (ASCUN.equals(comboTipoCompetencia.getSelectedItem())) {
					competencia = club.crearCompetenciaAscun(nombre, temporada, deporte, categoria, instituciones);
				} else {
					competencia = club.crearCompetenciaCerros(nombre, temporada, deporte, categoria, instituciones);
				}
				terminar("Creada: " + competencia);

			} else if (comando.equals(FINALIZAR_COMPETENCIA)) {
				String nombre = textoNombreCompetencia.getText().trim();
				int temporada = Formulario.leerEntero(textoTemporada.getText(), "La temporada");
				if (confirmar("Finalizar la competencia " + nombre + " " + temporada + "?")) {
					club.finalizarCompetencia(nombre, temporada);
					terminar("La competencia " + nombre + " " + temporada + " quedó finalizada");
				}
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	//Igual que "Dar de baja" en PanelPersonas
	private boolean confirmar(String pregunta) {
		return JOptionPane.showConfirmDialog(this, pregunta, "Confirmar", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
	}

	private void terminar(String mensaje) {
		ventana.guardar();
		ventana.mostrarMensaje(mensaje);
	}
}
