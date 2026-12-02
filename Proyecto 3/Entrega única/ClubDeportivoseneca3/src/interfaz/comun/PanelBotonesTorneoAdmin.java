package interfaz.comun;

import java.awt.FlowLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.List;

import javax.swing.JOptionPane;
import javax.swing.JPanel;

import interfaz.administrador.VentanaAdministrador;
import torneos.Encuentro;
import torneos.Torneo;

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
	private final VentanaAdministrador ventana;
	private final PanelTorneos pTorneos;

	//Constructor
	public PanelBotonesTorneoAdmin(VentanaAdministrador ventana, PanelTorneos pTorneos) {
		this.ventana = ventana;
		this.pTorneos = pTorneos;

		setLayout(new FlowLayout(FlowLayout.LEFT));
		add(Formulario.boton("Crear torneo", CREAR, this));
		add(Formulario.boton("Iniciar y generar llaves", INICIAR, this));
		add(Formulario.boton("Registrar resultado del encuentro marcado", REGISTRAR_RESULTADO, this));
		add(Formulario.boton("Entregar premios", ENTREGAR_PREMIOS, this));
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		try {
			if (comando.equals(CREAR)) {
				ventana.mostrarVentanaCrearTorneo(pTorneos);
			} else if (comando.equals(INICIAR)) {
				Torneo torneo = ventana.getClub().iniciarTorneo(pTorneos.getSeleccionado().getCodigo());
				terminar("Torneo " + torneo.getCodigo() + " iniciado. Las llaves ya estan en el cuadro.");
			} else if (comando.equals(REGISTRAR_RESULTADO)) {
				registrarResultado();
			} else if (comando.equals(ENTREGAR_PREMIOS)) {
				List<String> premios = ventana.getClub().entregarPremiosTorneo(pTorneos.getSeleccionado().getCodigo());
				terminar(Formulario.textoDe("Premios entregados:", premios));
			}
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}

	//El encuentro es el que se selecciono con un clic en el cuadro; el ganador se escoge entre sus dos rivales
	private void registrarResultado() {
		Torneo torneo = pTorneos.getSeleccionado();
		Encuentro encuentro = pTorneos.getLlaves().getSeleccionado();
		if (encuentro == null) {
			throw new IllegalStateException("Primero haga clic en un encuentro del cuadro de llaves para marcarlo");
		}
		if (!encuentro.tieneRivales() || encuentro.estaJugado()) {
			throw new IllegalStateException(encuentro.getId() + " no esta listo para jugarse (falta un rival o ya tiene resultado)");
		}

		String[] rivales = { encuentro.getParticipanteA().getNombre(), encuentro.getParticipanteB().getNombre() };
		Object ganador = JOptionPane.showInputDialog(this, "Ganador de " + encuentro.getId() + ":", "Registrar resultado",
				JOptionPane.QUESTION_MESSAGE, null, rivales, rivales[0]);
		if (ganador == null) {
			return;
		}
		String marcador = JOptionPane.showInputDialog(this, "Marcador (ej. 6-4, 6-3 o 2-1):");
		if (marcador == null) {
			return;
		}
		Encuentro registrado = ventana.getClub().registrarResultadoTorneo(torneo.getCodigo(), encuentro.getId(),
				(String) ganador, marcador);
		terminar("Resultado registrado: " + registrado);
	}

	private void terminar(String mensaje) {
		ventana.guardar();
		pTorneos.actualizar();
		ventana.mostrarMensaje(mensaje);
	}
}
