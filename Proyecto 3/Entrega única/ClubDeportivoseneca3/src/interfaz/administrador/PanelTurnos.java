package interfaz.administrador;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.DayOfWeek;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JComboBox;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;

import administracion.SolicitudCambioTurno;
import administracion.Turno;
import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;

/**
 * Turnos de los empleados y solicitudes de cambio de turno.
 * A la izquierda se asigna un turno; al centro las listas de turnos y de solicitudes. Las solicitudes se
 * aprueban o rechazan seleccionandolas en la lista (el Club valida la cobertura minima al aprobar).
 */
public class PanelTurnos extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String ASIGNAR_TURNO = "asignarTurno";
	private static final String APROBAR_SOLICITUD = "aprobarSolicitud";
	private static final String RECHAZAR_SOLICITUD = "rechazarSolicitud";

	//Atributos
	private final VentanaAdministrador ventana;
	private JTextField textoEmpleado;
	private JComboBox<DayOfWeek> comboDia;
	private JTextField textoInicio;
	private JTextField textoFin;
	private DefaultListModel<Turno> modeloTurnos;
	private DefaultListModel<SolicitudCambioTurno> modeloSolicitudes;
	private JList<SolicitudCambioTurno> listaSolicitudes;

	//Constructor
	public PanelTurnos(VentanaAdministrador ventana) {
		this.ventana = ventana;

		// Caja: Asignar turno (el club atiende de lunes a sabado)
		textoEmpleado = new JTextField(12);
		comboDia = new JComboBox<>();
		for (DayOfWeek dia : DayOfWeek.values()) {
			if (dia != DayOfWeek.SUNDAY) {
				comboDia.addItem(dia);
			}
		}
		textoInicio = new JTextField(12);
		textoFin = new JTextField(12);
		JPanel camposTurno = Formulario.campos();
		Formulario.agregar(camposTurno, "Empleado (login)", textoEmpleado);
		Formulario.agregar(camposTurno, "Dia", comboDia);
		Formulario.agregar(camposTurno, "Hora de inicio (ej. 8)", textoInicio);
		Formulario.agregar(camposTurno, "Hora de fin (ej. 14)", textoFin);
		JPanel cajaAsignar = Formulario.caja("Asignar turno", camposTurno,
				Formulario.boton("Asignar", ASIGNAR_TURNO, this));

		// Al centro: turnos arriba y solicitudes abajo
		modeloTurnos = new DefaultListModel<>();
		JList<Turno> listaTurnos = new JList<>(modeloTurnos);
		JPanel cajaTurnos = new JPanel(new BorderLayout());
		cajaTurnos.setBorder(BorderFactory.createTitledBorder("Turnos asignados"));
		cajaTurnos.add(new JScrollPane(listaTurnos), BorderLayout.CENTER);

		modeloSolicitudes = new DefaultListModel<>();
		listaSolicitudes = new JList<>(modeloSolicitudes);
		listaSolicitudes.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		JPanel cajaSolicitudes = Formulario.caja("Solicitudes de cambio de turno", null,
				Formulario.boton("Rechazar la seleccionada", RECHAZAR_SOLICITUD, this),
				Formulario.boton("Aprobar la seleccionada", APROBAR_SOLICITUD, this));
		cajaSolicitudes.add(new JScrollPane(listaSolicitudes), BorderLayout.CENTER);

		JPanel centro = new JPanel(new GridLayout(2, 1, 5, 5));
		centro.add(cajaTurnos);
		centro.add(cajaSolicitudes);

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaAsignar), BorderLayout.WEST);
		add(centro, BorderLayout.CENTER);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	@Override
	public void actualizar() {
		modeloTurnos.clear();
		for (Turno t : ventana.getClub().getTurnos()) {
			modeloTurnos.addElement(t);
		}
		modeloSolicitudes.clear();
		for (SolicitudCambioTurno s : ventana.getClub().getSolicitudes()) {
			modeloSolicitudes.addElement(s);
		}
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		try {
			if (comando.equals(ASIGNAR_TURNO)) {
				Turno turno = ventana.getClub().asignarTurno(textoEmpleado.getText().trim(), (DayOfWeek) comboDia.getSelectedItem(),
						Formulario.leerHora(textoInicio.getText()), Formulario.leerHora(textoFin.getText()));
				terminar("Asignado: " + turno);
			} else if (comando.equals(APROBAR_SOLICITUD)) {
				SolicitudCambioTurno solicitud = solicitudSeleccionada();
				ventana.getClub().aprobarSolicitudCambioTurno(solicitud.getId());
				terminar("Solicitud " + solicitud.getId() + " aprobada");
			} else if (comando.equals(RECHAZAR_SOLICITUD)) {
				SolicitudCambioTurno solicitud = solicitudSeleccionada();
				ventana.getClub().rechazarSolicitudCambioTurno(solicitud.getId());
				terminar("Solicitud " + solicitud.getId() + " rechazada");
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	private SolicitudCambioTurno solicitudSeleccionada() {
		SolicitudCambioTurno solicitud = listaSolicitudes.getSelectedValue();
		if (solicitud == null) {
			throw new IllegalStateException("Seleccione una solicitud de la lista");
		}
		return solicitud;
	}

	private void terminar(String mensaje) {
		ventana.guardar();
		actualizar();
		ventana.mostrarMensaje(mensaje);
	}
}
