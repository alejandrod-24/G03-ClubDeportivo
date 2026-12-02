package interfaz.jugador;

import java.awt.BorderLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;

import administracion.PagoMensualidad;
import interfaz.comun.Formulario;
import interfaz.principal.Actualizable;

/**
 * Lo del socio sobre si mismo: perfil, calendario, mensualidad, desempeno en entrenamientos y partidos de practica.
 * Al abrir la pantalla se muestra el perfil.
 */
public class PanelMiCuenta extends JPanel implements ActionListener, Actualizable {

	private static final long serialVersionUID = 1L;

	//Comandos de los botones (uno por opcion de la consola)
	private static final String PERFIL = "perfil";
	private static final String CALENDARIO = "calendario";
	private static final String PAGAR_MENSUALIDAD = "pagarMensualidad";
	private static final String PRACTICAS_Y_RANKING = "practicasYRanking";
	private static final String DESEMPENO = "desempeno";

	//Atributos
	private final VentanaJugador ventana;
	private JTextArea areaResultados;

	//Constructor
	public PanelMiCuenta(VentanaJugador ventana) {
		this.ventana = ventana;
		areaResultados = Formulario.areaResultados();

		JPanel cajaConsultas = Formulario.caja("Consultar", null,
				Formulario.boton("Mi perfil", PERFIL, this),
				Formulario.boton("Mi calendario", CALENDARIO, this));
		JPanel cajaDeporte = Formulario.caja("Mi desempeno", null,
				Formulario.boton("Practicas y ranking", PRACTICAS_Y_RANKING, this),
				Formulario.boton("Entrenamientos", DESEMPENO, this));
		JPanel cajaMensualidad = Formulario.caja("Mensualidad", null,
				Formulario.boton("Pagar la mensualidad del mes", PAGAR_MENSUALIDAD, this));

		setLayout(new BorderLayout());
		add(Formulario.columna(cajaConsultas, cajaDeporte, cajaMensualidad), BorderLayout.WEST);
		add(new JScrollPane(areaResultados), BorderLayout.CENTER);
	}

	//Al abrir la pantalla se muestra el perfil actualizado
	@Override
	public void actualizar() {
		try {
			areaResultados.setText(ventana.getClub().consultarPerfil());
		} catch (RuntimeException ex) {
			areaResultados.setText(ex.getMessage());
		}
	}

	//Patron de cada opcion: leer los campos, llamar al Club, guardar y mostrar el resultado;
	//si el Club lanza una excepcion, ventana.mostrarError(ex.getMessage()). Ver VentanaPrincipal.
	@Override
	public void actionPerformed(ActionEvent e) {
		String comando = e.getActionCommand();
		try {
			if (comando.equals(PERFIL)) {
				areaResultados.setText(ventana.getClub().consultarPerfil());
			} else if (comando.equals(CALENDARIO)) {
				areaResultados.setText(Formulario.textoDe("Mi calendario:", ventana.getClub().consultarCalendario()));
			} else if (comando.equals(PAGAR_MENSUALIDAD)) {
				PagoMensualidad pago = ventana.getClub().pagarMensualidad();
				ventana.guardar();
				ventana.mostrarMensaje("Pagada: " + pago);
				actualizar();
			} else if (comando.equals(PRACTICAS_Y_RANKING)) {
				areaResultados.setText(ventana.getClub().consultarPartidosYRanking());
			} else if (comando.equals(DESEMPENO)) {
				areaResultados.setText(ventana.getClub().consultarDesempeno());
			}
			areaResultados.setCaretPosition(0);
		} catch (RuntimeException ex) {
			ventana.mostrarError(ex.getMessage());
		}
	}
}
