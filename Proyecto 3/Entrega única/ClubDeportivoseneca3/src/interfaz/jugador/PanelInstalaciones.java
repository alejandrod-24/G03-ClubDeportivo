package interfaz.jugador;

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
import instalaciones.Modalidad;
import instalaciones.RegistroIngreso;
import instalaciones.Reserva;
import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;
import partidos.PartidoPractica;

/**
 * Instalaciones y partidos de practica: disponibilidad, reservas, practicas e ingreso y salida.
 *
 * La primera caja ("Bloque") tiene los datos que comparten varias opciones: deporte, instalacion, fecha y hora.
 * A la derecha se ve el calendario del socio, que se refresca despues de cada cambio.
 */
public class PanelInstalaciones extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String DISPONIBILIDAD = "disponibilidad";
	private static final String RESERVAR = "reservar";
	private static final String CANCELAR_RESERVA = "cancelarReserva";
	private static final String PROGRAMAR_PRACTICA = "programarPractica";
	private static final String CANCELAR_PRACTICA = "cancelarPractica";
	private static final String REGISTRAR_INGRESO = "registrarIngreso";
	private static final String REGISTRAR_SALIDA = "registrarSalida";

	//Atributos
	private final VentanaJugador ventana;
	private JTextArea areaResultados;
	private JComboBox<String> comboDeporte;
	private JTextField textoInstalacion;
	private JTextField textoFecha;
	private JTextField textoHora;
	private JTextField textoJugadores;
	private JComboBox<Modalidad> comboModalidad;
	private JTextField textoParticipantes;
	private JTextField textoId;

	//Constructor
	public PanelInstalaciones(VentanaJugador ventana) {
		this.ventana = ventana;
		areaResultados = Formulario.areaResultados();

		// Caja: Bloque (datos comunes)
		comboDeporte = new JComboBox<>();
		for (DeporteIndividual d : ventana.getClub().getDeportesIndividuales()) {
			comboDeporte.addItem(d.getNombre());
		}
		textoInstalacion = new JTextField(12);
		textoFecha = new JTextField(12);
		textoHora = new JTextField(12);
		JPanel camposBloque = Formulario.campos();
		Formulario.agregar(camposBloque, "Deporte", comboDeporte);
		Formulario.agregar(camposBloque, "Instalacion (ej. TEN-1)", textoInstalacion);
		Formulario.agregar(camposBloque, "Fecha (vacio = hoy)", textoFecha);
		Formulario.agregar(camposBloque, "Hora (ej. 9)", textoHora);
		JPanel cajaBloque = Formulario.caja("Bloque", camposBloque,
				Formulario.boton("Ver disponibilidad", DISPONIBILIDAD, this));

		// Caja: Reservar
		textoJugadores = new JTextField("2", 12);
		comboModalidad = new JComboBox<>(Modalidad.values());
		JPanel camposReserva = Formulario.campos();
		Formulario.agregar(camposReserva, "Numero de jugadores", textoJugadores);
		Formulario.agregar(camposReserva, "Modalidad", comboModalidad);
		JPanel cajaReserva = Formulario.caja("Reservar la instalacion del bloque", camposReserva,
				Formulario.boton("Reservar", RESERVAR, this));

		// Caja: Partido de practica
		textoParticipantes = new JTextField(12);
		JPanel camposPractica = Formulario.campos();
		Formulario.agregar(camposPractica, "Otros participantes (logins, separados por coma)", textoParticipantes);
		JPanel cajaPractica = Formulario.caja("Partido de practica en el bloque", camposPractica,
				Formulario.boton("Programar", PROGRAMAR_PRACTICA, this));

		// Caja: Cancelar
		textoId = new JTextField(12);
		JPanel camposCancelar = Formulario.campos();
		Formulario.agregar(camposCancelar, "Id (ej. R1 o P3)", textoId);
		JPanel cajaCancelar = Formulario.caja("Cancelar", camposCancelar,
				Formulario.boton("Cancelar reserva", CANCELAR_RESERVA, this),
				Formulario.boton("Cancelar practica", CANCELAR_PRACTICA, this));

		// Caja: Ingreso y salida (usa la instalacion de la caja Bloque)
		JPanel cajaIngreso = Formulario.caja("Ingreso a la instalacion del bloque", null,
				Formulario.boton("Registrar ingreso", REGISTRAR_INGRESO, this),
				Formulario.boton("Registrar salida", REGISTRAR_SALIDA, this));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaBloque, cajaReserva, cajaPractica, cajaCancelar, cajaIngreso), BorderLayout.WEST);
		add(new JScrollPane(areaResultados), BorderLayout.CENTER);
	}

	//Muestra el calendario del socio (sus reservas, practicas y entrenamientos que vienen)
	@Override
	public void actualizar() {
		try {
			areaResultados.setText(Formulario.textoDe("Mi calendario:", ventana.getClub().consultarCalendario()));
		} catch (RuntimeException ex) {
			areaResultados.setText(ex.getMessage());
		}
	}

	private LocalDateTime leerBloque() {
		return Formulario.leerFecha(textoFecha.getText()).atTime(Formulario.leerHora(textoHora.getText()));
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		String deporte = (String) comboDeporte.getSelectedItem();
		String instalacion = textoInstalacion.getText().trim();
		String id = textoId.getText().trim();
		try {
			if (comando.equals(DISPONIBILIDAD)) {
				areaResultados.setText(Formulario.textoDe("Disponibilidad:",
						ventana.getClub().consultarDisponibilidad(deporte, leerBloque())));
			} else if (comando.equals(RESERVAR)) {
				int jugadores = Formulario.leerEntero(textoJugadores.getText(), "El numero de jugadores");
				Reserva reserva = ventana.getClub().reservarInstalacion(deporte, instalacion, leerBloque(), jugadores,
						(Modalidad) comboModalidad.getSelectedItem());
				terminar("Reservada: " + reserva);
			} else if (comando.equals(CANCELAR_RESERVA)) {
				ventana.getClub().cancelarReserva(id);
				terminar("Reserva " + id + " cancelada");
			} else if (comando.equals(PROGRAMAR_PRACTICA)) {
				PartidoPractica partido = ventana.getClub().programarPartidoPractica(deporte, instalacion, leerBloque(),
						Formulario.leerLista(textoParticipantes.getText()));
				terminar("Programado: " + partido);
			} else if (comando.equals(CANCELAR_PRACTICA)) {
				ventana.getClub().cancelarPartidoPractica(id);
				terminar("Partido " + id + " cancelado");
			} else if (comando.equals(REGISTRAR_INGRESO)) {
				RegistroIngreso ingreso = ventana.getClub().registrarIngreso(instalacion);
				terminar("Ingreso: " + ingreso);
			} else if (comando.equals(REGISTRAR_SALIDA)) {
				ventana.getClub().registrarSalida();
				terminar("Salida registrada");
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
