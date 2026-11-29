package interfaz.comun;

import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;

import interfaz.principal.VentanaPrincipal;

/**
 * Botones de la pantalla de torneos para el administrador (HU-T01 a T04).
 * Crear abre la VentanaCrearTorneo; el resultado se registra sobre el encuentro seleccionado en el cuadro de llaves.
 */
public class PanelBotonesTorneoAdmin extends JPanel implements ActionListener {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String CREAR = "crear";
	private static final String INICIAR = "iniciar";
	private static final String REGISTRAR_RESULTADO = "registrarResultado";
	private static final String ENTREGAR_PREMIOS = "entregarPremios";

	//Atributos
	private final VentanaPrincipal ventana;
	private final PanelTorneos pTorneos;
	// TODO paso 2.9: los campos, listas o tablas que necesite este panel

	//Constructor
	public PanelBotonesTorneoAdmin(VentanaPrincipal ventana, PanelTorneos pTorneos) {
		this.ventana = ventana;
		this.pTorneos = pTorneos;
		// TODO paso 2.9: armar el panel (layout, campos y un boton por comando), por ejemplo:
		//   JButton boton = new JButton("Crear torneo");
		//   boton.setActionCommand(CREAR);
		//   boton.addActionListener(this);
	}

	//Vuelve a pedirle los datos al club; la ventana lo llama cada vez que muestra este panel
	public void actualizar() {
		// TODO paso 2.9: refrescar listas o combos si el panel tiene
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		if (comando.equals(CREAR)) {
			// TODO paso 2.9: Crear torneo
			//   abrir la VentanaCrearTorneo (paquete administrador)
		} else if (comando.equals(INICIAR)) {
			// TODO paso 2.9: Iniciar torneo y generar llaves
			//   club.iniciarTorneo(String codigo)  -> devuelve Torneo
		} else if (comando.equals(REGISTRAR_RESULTADO)) {
			// TODO paso 2.9: Registrar resultado de un encuentro
			//   club.registrarResultadoTorneo(String codigo, String idEncuentro, String ganador, String marcador)  -> devuelve Encuentro
			//   el encuentro sale de pTorneos.getLlaves().getSeleccionado(); el ganador, entre sus dos rivales
		} else if (comando.equals(ENTREGAR_PREMIOS)) {
			// TODO paso 2.9: Entregar los premios de un torneo
			//   club.entregarPremiosTorneo(String codigo)  -> devuelve List<String>
		}
	}
}
