package interfaz.empleado;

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

	// TODO paso 2.8: revisar que esten todas las pantallas (docs/inventario-pantallas.md, filas 38 a 71)
	@Override
	protected void armarPaneles() {
		agregarSeccion("Mi trabajo");
		agregarPanel("Turnos y sugerencias", new PanelTurnosYSugerencias(this));

		agregarSeccion("Torneos y compras");
		PanelTorneos pTorneos = new PanelTorneos(this);
		pTorneos.setPanelBotones(new PanelBotonesTorneoJugador(this, pTorneos));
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
			// TODO paso 2.8: el entrenador tambien inscribe equipos en torneos. Decidir donde van los botones de
			//   PanelBotonesTorneoEntrenador (por ejemplo, un panel que junte los de jugador y los de entrenador).
			new PanelBotonesTorneoEntrenador(this, pTorneos);
		}

		agregarSeccion("General");
		agregarPanel("Consultas generales", new PanelConsultas(this));
	}
}
