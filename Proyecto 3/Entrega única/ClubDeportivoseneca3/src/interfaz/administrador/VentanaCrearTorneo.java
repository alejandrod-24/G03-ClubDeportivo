package interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JTextField;

import deportes.Categoria;
import deportes.Deporte;
import deportes.DeporteIndividual;
import deportes.Nivel;
import global.Reloj;
import instalaciones.Modalidad;
import interfaz.comun.Formulario;
import interfaz.comun.PanelTorneos;
import torneos.TipoTorneo;
import torneos.Torneo;

/**
 * Ventana aparte para crear un torneo (HU-T01), como VentanaAgregarRestaurante del Taller 6.
 * Los campos cambian segun el deporte y el tipo: individual -> nivel y modalidad; conjunto -> categoria;
 * recreativo -> porcentaje del bono; competitivo -> tarifa y premio. Ver ConsolaAdministrador.crearTorneo.
 * Los campos que no aplican se deshabilitan (quedan grises) en vez de esconderse.
 */
public class VentanaCrearTorneo extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos
	private static final String CREAR = "crear";
	private static final String CANCELAR = "cancelar";
	private static final String CAMBIO = "cambio";

	//Atributos
	private final VentanaAdministrador ventana;
	private final PanelTorneos pTorneos;
	private JComboBox<String> comboDeporte;
	private JComboBox<Categoria> comboCategoria;
	private JComboBox<Nivel> comboNivel;
	private JComboBox<Modalidad> comboModalidad;
	private JComboBox<TipoTorneo> comboTipo;
	private JTextField textoCupos;
	private JTextField textoFecha;
	private JTextField textoBono;
	private JTextField textoTarifa;
	private JTextField textoPremio;

	//Constructor
	public VentanaCrearTorneo(VentanaAdministrador ventana, PanelTorneos pTorneos) {
		this.ventana = ventana;
		this.pTorneos = pTorneos;

		comboDeporte = new JComboBox<>();
		for (Deporte d : ventana.getClub().getDeportes()) {
			comboDeporte.addItem(d.getNombre());
		}
		comboCategoria = new JComboBox<>(Categoria.values());
		comboNivel = new JComboBox<>(Nivel.values());
		comboModalidad = new JComboBox<>(Modalidad.values());
		comboTipo = new JComboBox<>(TipoTorneo.values());
		textoCupos = new JTextField("8");
		textoFecha = new JTextField(Reloj.hoy().plusDays(7).toString());
		textoBono = new JTextField("10");
		textoTarifa = new JTextField();
		textoPremio = new JTextField();

		//Al cambiar el deporte o el tipo se habilitan los campos que aplican
		comboDeporte.setActionCommand(CAMBIO);
		comboDeporte.addActionListener(this);
		comboTipo.setActionCommand(CAMBIO);
		comboTipo.addActionListener(this);

		JPanel campos = Formulario.campos();
		Formulario.agregar(campos, "Deporte", comboDeporte);
		Formulario.agregar(campos, "Categoria (conjunto)", comboCategoria);
		Formulario.agregar(campos, "Nivel (individual)", comboNivel);
		Formulario.agregar(campos, "Modalidad (individual)", comboModalidad);
		Formulario.agregar(campos, "Cupos (4, 8, 16, 32...)", textoCupos);
		Formulario.agregar(campos, "Fecha (AAAA-MM-DD)", textoFecha);
		Formulario.agregar(campos, "Tipo", comboTipo);
		Formulario.agregar(campos, "Bono del campeon % (recreativo)", textoBono);
		Formulario.agregar(campos, "Tarifa de inscripcion (competitivo)", textoTarifa);
		Formulario.agregar(campos, "Premio en efectivo (competitivo)", textoPremio);
		campos.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

		JPanel filaBotones = new JPanel(new FlowLayout(FlowLayout.RIGHT));
		filaBotones.add(Formulario.boton("Cancelar", CANCELAR, this));
		filaBotones.add(Formulario.boton("Crear torneo", CREAR, this));

		setLayout(new BorderLayout());
		add(campos, BorderLayout.CENTER);
		add(filaBotones, BorderLayout.SOUTH);
		habilitarCampos();

		setTitle("Crear torneo");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(460, 480);
		setLocationRelativeTo(ventana);
	}

	private boolean esIndividual() {
		Deporte deporte = ventana.getClub().buscarDeporte((String) comboDeporte.getSelectedItem());
		return deporte instanceof DeporteIndividual;
	}

	private void habilitarCampos() {
		boolean individual = esIndividual();
		boolean recreativo = comboTipo.getSelectedItem() == TipoTorneo.RECREATIVO;
		comboCategoria.setEnabled(!individual);
		comboNivel.setEnabled(individual);
		comboModalidad.setEnabled(individual);
		textoBono.setEnabled(recreativo);
		textoTarifa.setEnabled(!recreativo);
		textoPremio.setEnabled(!recreativo);
	}

	private void crear() {
		boolean individual = esIndividual();
		TipoTorneo tipo = (TipoTorneo) comboTipo.getSelectedItem();
		String deporte = (String) comboDeporte.getSelectedItem();
		Categoria categoria = individual ? null : (Categoria) comboCategoria.getSelectedItem();
		Nivel nivel = individual ? (Nivel) comboNivel.getSelectedItem() : null;
		Modalidad modalidad = individual ? (Modalidad) comboModalidad.getSelectedItem() : null;
		int cupos = Formulario.leerEntero(textoCupos.getText(), "Los cupos");
		LocalDate fecha = Formulario.leerFecha(textoFecha.getText());
		int bono = 0;
		long tarifa = 0;
		long premio = 0;
		if (tipo == TipoTorneo.RECREATIVO) {
			bono = Formulario.leerEntero(textoBono.getText(), "El porcentaje del bono");
		} else {
			tarifa = Formulario.leerMonto(textoTarifa.getText(), "La tarifa");
			premio = Formulario.leerMonto(textoPremio.getText(), "El premio");
		}

		Torneo torneo = ventana.getClub().crearTorneo(deporte, categoria, nivel, modalidad, cupos, fecha, tipo, bono,
				tarifa, premio);
		ventana.guardar();
		pTorneos.actualizar();
		ventana.mostrarMensaje("Creado: " + torneo + "\nCupos preferenciales: " + torneo.getCuposPreferenciales()
				+ " - regulares: " + torneo.getCuposRegulares());
		dispose();
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(CAMBIO)) {
			habilitarCampos();
		} else if (comando.equals(CREAR)) {
			//Si el Club lo rechaza se muestra el motivo y la ventana sigue abierta para corregir
			try {
				crear();
			} catch (RuntimeException ex) {
				ventana.mostrarError(ex.getMessage());
			}
		} else if (comando.equals(CANCELAR)) {
			dispose();
		}
	}
}
