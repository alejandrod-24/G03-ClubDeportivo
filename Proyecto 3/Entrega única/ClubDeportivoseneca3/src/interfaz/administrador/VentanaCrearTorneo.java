package interfaz.administrador;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JFrame;

import interfaz.comun.PanelTorneos;

/**
 * Ventana aparte para crear un torneo (HU-T01), como VentanaAgregarRestaurante del Taller 6.
 * Los campos cambian segun el deporte y el tipo: individual -> nivel y modalidad; conjunto -> categoria;
 * recreativo -> porcentaje del bono; competitivo -> tarifa y premio. Ver ConsolaAdministrador.crearTorneo.
 */
public class VentanaCrearTorneo extends JFrame implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos
	private static final String CREAR = "crear";
	private static final String CANCELAR = "cancelar";

	//Atributos
	private final VentanaAdministrador ventana;
	private final PanelTorneos pTorneos;
	// TODO paso 2.9: combos de deporte, categoria, nivel, modalidad y tipo; campos de cupos, fecha, bono, tarifa y premio

	//Constructor
	public VentanaCrearTorneo(VentanaAdministrador ventana, PanelTorneos pTorneos) {
		this.ventana = ventana;
		this.pTorneos = pTorneos;
		// TODO paso 2.9: armar la ventana. Al cambiar el deporte o el tipo (ActionListener de los combos),
		//   habilitar o esconder los campos que no aplican.
		setTitle("Crear torneo");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setSize(460, 480);
		setLocationRelativeTo(ventana);
	}

	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(CREAR)) {
			// TODO paso 2.9: club.crearTorneo(deporte, categoria, nivel, modalidad, cupos, fecha, tipo, porcentajeBono,
			//   tarifa, premio); guardar, mostrar el torneo creado, pTorneos.actualizar() y cerrar.
			//   Si el Club lo rechaza, mostrar el motivo y no cerrar.
		} else if (comando.equals(CANCELAR)) {
			dispose();
		}
	}
}
