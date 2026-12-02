package interfaz.empleado;

import java.awt.GridLayout;

import javax.swing.JPanel;

import interfaz.comun.PanelBotonesTorneoEntrenador;
import interfaz.comun.PanelBotonesTorneoJugador;
import interfaz.comun.PanelCompra;
import interfaz.comun.PanelConsultas;
import interfaz.comun.PanelPuntosYBonos;
import interfaz.comun.PanelTorneos;
import interfaz.login.VentanaLogin;
import interfaz.principal.VentanaPrincipal;
import personas.Entrenador;

/**
 * Ventana de los empleados: entrenadores y fisioterapeutas. Las pantallas de entrenador solo aparecen si
 * el usuario es Entrenador. Reemplaza a ConsolaEmpleado.
 */
public class VentanaEmpleado extends VentanaPrincipal {

	private static final long serialVersionUID = 1L;

	//Constructor
	public VentanaEmpleado(VentanaLogin ventanaLogin) {
		super(ventanaLogin, "Empleados");
	}

	@Override
	protected void armarPaneles() {
		agregarSeccion("Mi trabajo");
		agregarPanel("Turnos y sugerencias", new PanelTurnosYSugerencias(this));

		agregarSeccion("Torneos y compras");
		//El empleado se inscribe en torneos como jugador; el entrenador ademas inscribe equipos.
		//Por eso los botones de torneo van en un panel con una fila por cada grupo de botones.
		PanelTorneos pTorneos = new PanelTorneos(this);
		JPanel botonesTorneo = new JPanel(new GridLayout(0, 1));
		botonesTorneo.add(new PanelBotonesTorneoJugador(this, pTorneos));
		if (usuario instanceof Entrenador) {
			botonesTorneo.add(new PanelBotonesTorneoEntrenador(this, pTorneos));
		}
		pTorneos.setPanelBotones(botonesTorneo);
		agregarPanel("Torneos", pTorneos);
		agregarPanel("Tienda", new PanelCompra(this, true, false));
		agregarPanel("Cafetería", new PanelCompra(this, false, false));
		agregarPanel("Puntos, bonos y código", new PanelPuntosYBonos(this));

		if (usuario instanceof Entrenador) {
			agregarSeccion("Entrenador");
			agregarPanel("Partidos", new PanelPartidos(this));
			agregarPanel("Competencias", new PanelCompetencias(this));
			agregarPanel("Entrenamientos", new PanelEntrenamientos(this));
			agregarPanel("Analíticas", new PanelAnaliticas(this));
		}

		agregarSeccion("General");
		agregarPanel("Consultas generales", new PanelConsultas(this));
	}
}
