package interfaz.comun;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingConstants;

import comercio.ArticuloDeportivo;
import comercio.ProductoCafeteria;
import competencias.Competencia;
import deportes.Equipo;
import interfaz.principal.Actualizable;
import interfaz.principal.VentanaPrincipal;
import partidos.Partido;

/**
 * Consultas que puede hacer cualquier usuario con sesion (las opcionesGenerales de ConsolaBase):
 * equipos, calendario de un equipo, una competencia, catalogos y cambiar la contrasena.
 *
 * Organizacion: a la izquierda una columna con una caja por consulta (el molde de formulario);
 * al centro un area de texto con scroll donde se muestran los resultados.
 */
public class PanelConsultas extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String EQUIPOS = "equipos";
	private static final String CALENDARIO_EQUIPO = "calendarioEquipo";
	private static final String COMPETENCIA = "competencia";
	private static final String CATALOGOS = "catalogos";
	private static final String CAMBIAR_CONTRASENA = "cambiarContrasena";

	//Atributos
	private final VentanaPrincipal ventana;
	private JTextArea areaResultados;
	private JTextField textoDeporteEquipos;
	private JTextField textoDeporteCalendario;
	private JTextField textoEquipoCalendario;
	private JTextField textoNombreCompetencia;
	private JTextField textoTemporada;
	private JPasswordField passwordActual;
	private JPasswordField passwordNueva;

	//Constructor
	public PanelConsultas(VentanaPrincipal ventana) {
		this.ventana = ventana;

		areaResultados = new JTextArea();
		areaResultados.setEditable(false);

		JScrollPane scroll = new JScrollPane(areaResultados);

		// Caja: Equipos
		textoDeporteEquipos = new JTextField(15);
		JPanel camposEquipo = new JPanel(new GridLayout(0,2,5,5));
		camposEquipo.add(new JLabel("Deporte (vacio=todos): ", SwingConstants.RIGHT));
		camposEquipo.add(textoDeporteEquipos);

		JButton btnConsultarEquipos = new JButton("Consultar Equipos");
		JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		filaBotones.add(btnConsultarEquipos);
		btnConsultarEquipos.setActionCommand(EQUIPOS);
		btnConsultarEquipos.addActionListener(this);

		JPanel cajaEquipos = new JPanel(new BorderLayout());
		cajaEquipos.setBorder(BorderFactory.createTitledBorder("Equipos"));
		cajaEquipos.add(camposEquipo, BorderLayout.CENTER);
		cajaEquipos.add(filaBotones, BorderLayout.SOUTH);

		// Caja: Calendario de un equipo
		textoDeporteCalendario = new JTextField(15);
		textoEquipoCalendario = new JTextField(15);
		JPanel camposCalendario = new JPanel(new GridLayout(0, 2, 5, 5));
		camposCalendario.add(new JLabel("Deporte: ", SwingConstants.RIGHT));
		camposCalendario.add(textoDeporteCalendario);
		camposCalendario.add(new JLabel("Equipo: ", SwingConstants.RIGHT));
		camposCalendario.add(textoEquipoCalendario);

		JButton btnCalendario = new JButton("Ver calendario");
		btnCalendario.setActionCommand(CALENDARIO_EQUIPO);
		btnCalendario.addActionListener(this);
		JPanel filaCalendario = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		filaCalendario.add(btnCalendario);

		JPanel cajaCalendario = new JPanel(new BorderLayout());
		cajaCalendario.setBorder(BorderFactory.createTitledBorder("Calendario de un equipo"));
		cajaCalendario.add(camposCalendario, BorderLayout.CENTER);
		cajaCalendario.add(filaCalendario, BorderLayout.SOUTH);

		// Caja: Competencia 
		textoNombreCompetencia = new JTextField(15);
		textoTemporada = new JTextField(15);
		JPanel camposCompetencia = new JPanel(new GridLayout(0, 2, 5, 5));
		camposCompetencia.add(new JLabel("Nombre (vacio=lista): ", SwingConstants.RIGHT));
		camposCompetencia.add(textoNombreCompetencia);
		camposCompetencia.add(new JLabel("Temporada: ", SwingConstants.RIGHT));
		camposCompetencia.add(textoTemporada);

		JButton btnCompetencia = new JButton("Consultar competencia");
		btnCompetencia.setActionCommand(COMPETENCIA);
		btnCompetencia.addActionListener(this);
		JPanel filaCompetencia = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		filaCompetencia.add(btnCompetencia);

		JPanel cajaCompetencia = new JPanel(new BorderLayout());
		cajaCompetencia.setBorder(BorderFactory.createTitledBorder("Competencia"));
		cajaCompetencia.add(camposCompetencia, BorderLayout.CENTER);
		cajaCompetencia.add(filaCompetencia, BorderLayout.SOUTH);

		// Caja: Catalogos (solo un boton, no tiene campos)
		JButton btnCatalogos = new JButton("Ver tienda y cafeteria");
		btnCatalogos.setActionCommand(CATALOGOS);
		btnCatalogos.addActionListener(this);
		JPanel filaCatalogos = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		filaCatalogos.add(btnCatalogos);

		JPanel cajaCatalogos = new JPanel(new BorderLayout());
		cajaCatalogos.setBorder(BorderFactory.createTitledBorder("Catalogos"));
		cajaCatalogos.add(filaCatalogos, BorderLayout.SOUTH);

		// Caja: Cambiar contrasena
		passwordActual = new JPasswordField(15);
		passwordNueva = new JPasswordField(15);
		JPanel camposContrasena = new JPanel(new GridLayout(0, 2, 5, 5));
		camposContrasena.add(new JLabel("Contrasena actual: ", SwingConstants.RIGHT));
		camposContrasena.add(passwordActual);
		camposContrasena.add(new JLabel("Contrasena nueva: ", SwingConstants.RIGHT));
		camposContrasena.add(passwordNueva);

		JButton btnContrasena = new JButton("Cambiar contrasena");
		btnContrasena.setActionCommand(CAMBIAR_CONTRASENA);
		btnContrasena.addActionListener(this);
		JPanel filaContrasena = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		filaContrasena.add(btnContrasena);

		JPanel cajaContrasena = new JPanel(new BorderLayout());
		cajaContrasena.setBorder(BorderFactory.createTitledBorder("Cambiar mi contrasena"));
		cajaContrasena.add(camposContrasena, BorderLayout.CENTER);
		cajaContrasena.add(filaContrasena, BorderLayout.SOUTH);

		// La columna con las cinco cajas. BoxLayout (y no GridLayout) para que cada caja
		// tenga su alto natural: con GridLayout todas medirian lo mismo que la mas alta
		JPanel columna = new JPanel();
		columna.setLayout(new BoxLayout(columna, BoxLayout.Y_AXIS));
		columna.add(cajaEquipos);
		columna.add(cajaCalendario);
		columna.add(cajaCompetencia);
		columna.add(cajaCatalogos);
		columna.add(cajaContrasena);

		//Caja intermedia: en el NORTH la columna conserva su alto natural y no se estira
		JPanel izquierda = new JPanel(new BorderLayout());
		izquierda.add(columna, BorderLayout.NORTH);

		setLayout(new BorderLayout());
		add(izquierda, BorderLayout.WEST);
		add(scroll, BorderLayout.CENTER);
	}

	//Arma el texto de una lista: el titulo y un renglon por elemento
	private String textoDe(String titulo, List<?> lista) {

		String texto = new String(titulo + "\n");

		if (lista.isEmpty()) {
			texto = texto + "  (vacio)\n";
		}

		for (Object elemento : lista) {
			texto = texto + "  - " + elemento + "\n";
		}

		return texto;
	}

	private void mostrarResultados(String titulo, List<?> lista) {
		areaResultados.setText(textoDe(titulo, lista));
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	@Override
	public void actualizar() {
		// Este panel no muestra nada por su cuenta al abrirse: no hay nada que refrescar
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(EQUIPOS)) {
			String deporte = textoDeporteEquipos.getText();
			if (deporte.isEmpty()) {
				deporte = null;
			}

			try {
				List<Equipo> equipos = ventana.getClub().consultarEquipos(deporte, null);
				mostrarResultados("Equipos:", equipos);
			} catch (RuntimeException ex) {
				ventana.mostrarError(ex.getMessage());
			}
		} else if (comando.equals(CALENDARIO_EQUIPO)) {
			String deporte = textoDeporteCalendario.getText();
			String equipo = textoEquipoCalendario.getText();
			try {
				List<Partido> partidos = ventana.getClub().consultarCalendarioEquipo(deporte, equipo);
				mostrarResultados("Calendario de " + equipo + ":", partidos);
			} catch (RuntimeException ex) {
				ventana.mostrarError(ex.getMessage());
			}
		} else if (comando.equals(COMPETENCIA)) {
			String nombre = textoNombreCompetencia.getText();
			try {
				if (nombre.isEmpty()) {
					List<Competencia> competencias = ventana.getClub().getCompetencias();
					mostrarResultados("Competencias (escriba el nombre y la temporada para ver el resumen):", competencias);
				} else {
					int temporada = Integer.parseInt(textoTemporada.getText());
					Competencia competencia = ventana.getClub().consultarCompetencia(nombre, temporada);
					areaResultados.setText(competencia.generarResumen());
				}
			} catch (NumberFormatException ex) {
				ventana.mostrarError("La temporada debe ser un numero, por ejemplo 2026");
			} catch (RuntimeException ex) {
				ventana.mostrarError(ex.getMessage());
			}
		} else if (comando.equals(CATALOGOS)) {
			try {
				List<ArticuloDeportivo> tienda = ventana.getClub().consultarCatalogoTienda();
				List<ProductoCafeteria> cafeteria = ventana.getClub().consultarCatalogoCafeteria();
				areaResultados.setText(textoDe("Tienda:", tienda) + "\n" + textoDe("Cafeteria:", cafeteria));
			} catch (RuntimeException ex) {
				ventana.mostrarError(ex.getMessage());
			}
		} else if (comando.equals(CAMBIAR_CONTRASENA)) {
			String actual = new String(passwordActual.getPassword());
			String nueva = new String(passwordNueva.getPassword());
			try {
				ventana.getClub().cambiarPassword(actual, nueva);
				ventana.guardar();
				ventana.mostrarMensaje("Contrasena cambiada");
				passwordActual.setText("");
				passwordNueva.setText("");
			} catch (RuntimeException ex) {
				ventana.mostrarError(ex.getMessage());
			}
		}
	}
}
