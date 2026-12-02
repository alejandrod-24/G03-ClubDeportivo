package interfaz.comun;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import interfaz.principal.Actualizable;
import interfaz.principal.VentanaPrincipal;
import torneos.EstadoTorneo;
import torneos.Torneo;

/**
 * Pantalla de torneos internos (HU-T12, T13). La ven todos los usuarios: lista de torneos con filtro por
 * estado y, para el torneo seleccionado, el cuadro de llaves (PanelLlaves) y su historial.
 *
 * Los botones cambian segun quien entro: cada ventana le pone su panel de botones con setPanelBotones
 * (PanelBotonesTorneoJugador, PanelBotonesTorneoEntrenador o PanelBotonesTorneoAdmin), igual que en el
 * Taller 6 la ventana principal arma sus paneles.
 */
public class PanelTorneos extends JPanel implements ActionListener, ListSelectionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos
	private static final String FILTRAR = "filtrar";

	//Primera opcion del filtro; las demas son los estados del torneo en el mismo orden que EstadoTorneo.values()
	private static final String TODOS = "Todos";

	//Atributos
	private final VentanaPrincipal ventana;
	private PanelLlaves pLlaves;
	private JComboBox<String> comboFiltro;
	private DefaultListModel<Torneo> modeloTorneos;
	private JList<Torneo> listaTorneos;
	private JTextArea areaHistorial;
	private JPanel zonaBotones;

	//Constructor
	public PanelTorneos(VentanaPrincipal ventana) {
		this.ventana = ventana;
		pLlaves = new PanelLlaves();

		// Arriba: el filtro por estado
		comboFiltro = new JComboBox<>();
		comboFiltro.addItem(TODOS);
		for (EstadoTorneo estado : EstadoTorneo.values()) {
			comboFiltro.addItem(estado.toString());
		}
		comboFiltro.setActionCommand(FILTRAR);
		comboFiltro.addActionListener(this);
		JPanel filaFiltro = new JPanel(new FlowLayout(FlowLayout.LEFT));
		filaFiltro.add(new JLabel("Estado:"));
		filaFiltro.add(comboFiltro);

		// La lista de torneos (muestra el toString de cada Torneo)
		modeloTorneos = new DefaultListModel<>();
		listaTorneos = new JList<>(modeloTorneos);
		listaTorneos.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		listaTorneos.addListSelectionListener(this);
		JScrollPane scrollLista = new JScrollPane(listaTorneos);
		scrollLista.setPreferredSize(new Dimension(400, 140));

		JPanel arriba = new JPanel(new BorderLayout());
		arriba.add(filaFiltro, BorderLayout.NORTH);
		arriba.add(scrollLista, BorderLayout.CENTER);

		// Al centro: el cuadro de llaves y el historial en pestanas
		areaHistorial = Formulario.areaResultados();
		JTabbedPane pestanas = new JTabbedPane();
		pestanas.addTab("Cuadro de llaves", new JScrollPane(pLlaves));
		pestanas.addTab("Historial", new JScrollPane(areaHistorial));

		// Abajo: los botones del rol (los pone la ventana con setPanelBotones)
		zonaBotones = new JPanel(new BorderLayout());

		setLayout(new BorderLayout());
		add(arriba, BorderLayout.NORTH);
		add(pestanas, BorderLayout.CENTER);
		add(zonaBotones, BorderLayout.SOUTH);
	}

	//La ventana pone aqui los botones de su rol
	public void setPanelBotones(JPanel botones) {
		zonaBotones.removeAll();
		zonaBotones.add(botones, BorderLayout.CENTER);
		zonaBotones.revalidate();
	}

	//Vuelve a llenar la lista con el filtro escogido, conservando el torneo seleccionado
	@Override
	public void actualizar() {
		Torneo anterior = listaTorneos.getSelectedValue();
		EstadoTorneo filtro = null;
		int indice = comboFiltro.getSelectedIndex();
		if (indice > 0) {
			filtro = EstadoTorneo.values()[indice - 1];
		}

		try {
			List<Torneo> torneos = ventana.getClub().consultarTorneos(filtro);
			modeloTorneos.clear();
			for (Torneo t : torneos) {
				modeloTorneos.addElement(t);
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}

		if (anterior != null && modeloTorneos.contains(anterior)) {
			listaTorneos.setSelectedValue(anterior, true);
		}
		//El torneo puede haber cambiado (inscritos, resultados): se vuelve a dibujar
		mostrarTorneo(listaTorneos.getSelectedValue());
	}

	private void mostrarTorneo(Torneo torneo) {
		pLlaves.setTorneo(torneo);
		if (torneo == null) {
			areaHistorial.setText("Seleccione un torneo de la lista.");
		} else {
			areaHistorial.setText(torneo.generarHistorial());
			areaHistorial.setCaretPosition(0);
		}
	}

	//El torneo seleccionado en la lista (los paneles de botones lo usan). Si no hay, lanza un error claro.
	public Torneo getSeleccionado() {
		Torneo torneo = listaTorneos.getSelectedValue();
		if (torneo == null) {
			throw new IllegalStateException("Primero seleccione un torneo de la lista");
		}
		return torneo;
	}

	public PanelLlaves getLlaves() {
		return pLlaves;
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		if (e.getActionCommand().equals(FILTRAR)) {
			actualizar();
		}
	}

	//Al escoger otro torneo de la lista se muestran sus llaves y su historial
	@Override
	public void valueChanged(ListSelectionEvent e) {
		if (!e.getValueIsAdjusting()) {
			mostrarTorneo(listaTorneos.getSelectedValue());
		}
	}
}
