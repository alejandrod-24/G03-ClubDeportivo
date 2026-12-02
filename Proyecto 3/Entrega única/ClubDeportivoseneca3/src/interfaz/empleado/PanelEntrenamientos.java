package interfaz.empleado;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDateTime;

import javax.swing.JComboBox;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;

import deportes.DeporteIndividual;
import deportes.Nivel;
import entrenamiento.Asistencia;
import entrenamiento.SesionEntrenamiento;
import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;

/**
 * Sesiones de entrenamiento, asistencia, evaluaciones, niveles de academia y agenda (solo entrenadores).
 * Al abrir la pantalla se muestra la agenda del entrenador.
 */
public class PanelEntrenamientos extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String PLANIFICAR = "planificar";
	private static final String MODIFICAR = "modificar";
	private static final String CANCELAR = "cancelar";
	private static final String ASISTENCIA = "asistencia";
	private static final String EVALUACION = "evaluacion";
	private static final String ASIGNAR_NIVEL = "asignarNivel";
	private static final String AGENDA = "agenda";

	//Atributos
	private final VentanaEmpleado ventana;
	private JTextArea areaResultados;
	private JTextField textoId;
	private JTextField textoInstalacion;
	private JTextField textoFecha;
	private JTextField textoHora;
	private JTextField textoDuracion;
	private JTextField textoConvocados;
	private JTextField textoConvocado;
	private JComboBox<Asistencia> comboAsistencia;
	private JTextField textoNota;
	private JTextField textoComentario;
	private JComboBox<String> comboDeporte;
	private JTextField textoSocio;
	private JComboBox<Nivel> comboNivel;

	//Constructor
	public PanelEntrenamientos(VentanaEmpleado ventana) {
		this.ventana = ventana;
		areaResultados = Formulario.areaResultados();

		// Caja: Sesion (planificar, modificar y cancelar)
		textoId = new JTextField(12);
		textoInstalacion = new JTextField(12);
		textoFecha = new JTextField(12);
		textoHora = new JTextField(12);
		textoDuracion = new JTextField("60", 12);
		textoConvocados = new JTextField(12);
		JPanel camposSesion = Formulario.campos();
		Formulario.agregar(camposSesion, "Id (modificar o cancelar, ej. S1)", textoId);
		Formulario.agregar(camposSesion, "Instalacion (ej. FUT-1)", textoInstalacion);
		Formulario.agregar(camposSesion, "Fecha (vacio = hoy)", textoFecha);
		Formulario.agregar(camposSesion, "Hora (ej. 9)", textoHora);
		Formulario.agregar(camposSesion, "Duracion en minutos", textoDuracion);
		Formulario.agregar(camposSesion, "Convocados (logins)", textoConvocados);
		JPanel cajaSesion = Formulario.caja("Sesion de entrenamiento", camposSesion,
				Formulario.boton("Cancelar", CANCELAR, this),
				Formulario.boton("Modificar", MODIFICAR, this),
				Formulario.boton("Planificar", PLANIFICAR, this));

		// Caja: Asistencia y evaluacion (de la sesion con el id de arriba)
		textoConvocado = new JTextField(12);
		comboAsistencia = new JComboBox<>(Asistencia.values());
		textoNota = new JTextField(12);
		textoComentario = new JTextField(12);
		JPanel camposAsistencia = Formulario.campos();
		Formulario.agregar(camposAsistencia, "Convocado (login)", textoConvocado);
		Formulario.agregar(camposAsistencia, "Asistencia", comboAsistencia);
		Formulario.agregar(camposAsistencia, "Nota (1 a 5)", textoNota);
		Formulario.agregar(camposAsistencia, "Comentario", textoComentario);
		JPanel cajaAsistencia = Formulario.caja("Asistencia y evaluacion (sesion del id de arriba)", camposAsistencia,
				Formulario.boton("Registrar evaluacion", EVALUACION, this),
				Formulario.boton("Registrar asistencia", ASISTENCIA, this));

		// Caja: Nivel en academia
		comboDeporte = new JComboBox<>();
		for (DeporteIndividual d : ventana.getClub().getDeportesIndividuales()) {
			comboDeporte.addItem(d.getNombre());
		}
		textoSocio = new JTextField(12);
		comboNivel = new JComboBox<>(Nivel.values());
		JPanel camposNivel = Formulario.campos();
		Formulario.agregar(camposNivel, "Academia", comboDeporte);
		Formulario.agregar(camposNivel, "Socio (login)", textoSocio);
		Formulario.agregar(camposNivel, "Nuevo nivel", comboNivel);
		JPanel cajaNivel = Formulario.caja("Nivel en academia", camposNivel,
				Formulario.boton("Asignar nivel", ASIGNAR_NIVEL, this));

		JPanel cajaAgenda = Formulario.caja("Agenda", null, Formulario.boton("Mi agenda", AGENDA, this));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaSesion, cajaAsistencia, cajaNivel, cajaAgenda), BorderLayout.WEST);
		add(new JScrollPane(areaResultados), BorderLayout.CENTER);
	}

	@Override
	public void actualizar() {
		try {
			areaResultados.setText(Formulario.textoDe("Mi agenda:", ventana.getClub().consultarAgenda()));
		} catch (RuntimeException ex) {
			areaResultados.setText(ex.getMessage());
		}
	}

	private LocalDateTime leerInicio() {
		return Formulario.leerFecha(textoFecha.getText()).atTime(Formulario.leerHora(textoHora.getText()));
	}

	private int leerDuracion() {
		return Formulario.leerEntero(textoDuracion.getText(), "La duracion");
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		String id = textoId.getText().trim();
		String instalacion = textoInstalacion.getText().trim();
		String convocado = textoConvocado.getText().trim();
		try {
			if (comando.equals(PLANIFICAR)) {
				SesionEntrenamiento sesion = ventana.getClub().planificarSesion(instalacion, leerInicio(), leerDuracion(),
						Formulario.leerLista(textoConvocados.getText()));
				terminar("Planificada: " + sesion);
			} else if (comando.equals(MODIFICAR)) {
				ventana.getClub().modificarSesion(id, instalacion, leerInicio(), leerDuracion(),
						Formulario.leerLista(textoConvocados.getText()));
				terminar("Sesion " + id + " modificada");
			} else if (comando.equals(CANCELAR)) {
				ventana.getClub().cancelarSesion(id);
				terminar("Sesion " + id + " cancelada");
			} else if (comando.equals(ASISTENCIA)) {
				ventana.getClub().registrarAsistencia(id, convocado, (Asistencia) comboAsistencia.getSelectedItem());
				terminarSesion(id, "Asistencia de " + convocado + " registrada");
			} else if (comando.equals(EVALUACION)) {
				ventana.getClub().registrarEvaluacion(id, convocado, Formulario.leerEntero(textoNota.getText(), "La nota"),
						textoComentario.getText().trim());
				terminarSesion(id, "Evaluacion de " + convocado + " registrada");
			} else if (comando.equals(ASIGNAR_NIVEL)) {
				String socio = textoSocio.getText().trim();
				ventana.getClub().asignarNivel((String) comboDeporte.getSelectedItem(), socio,
						(Nivel) comboNivel.getSelectedItem());
				terminar(socio + " ahora es " + comboNivel.getSelectedItem());
			} else if (comando.equals(AGENDA)) {
				actualizar();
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

	//Despues de asistencia o evaluacion se muestra el detalle de la sesion
	private void terminarSesion(String id, String mensaje) {
		ventana.guardar();
		areaResultados.setText(ventana.getClub().buscarSesion(id).generarDetalle());
		ventana.mostrarMensaje(mensaje);
	}
}
