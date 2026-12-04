package interfaz.administrador;

import interfaz.comun.PanelBotonesTorneoAdmin;
import interfaz.comun.PanelConsultas;
import interfaz.comun.PanelTorneos;
import interfaz.graficas.PanelGraficas;
import interfaz.login.VentanaLogin;
import interfaz.principal.VentanaPrincipal;

/**
 * Ventana del administrador: torneos, personas, deportes e instalaciones, catalogo e inventario, turnos,
 * historiales y reportes, y las graficas. Reemplaza a ConsolaAdministrador.
 */
public class VentanaAdministrador extends VentanaPrincipal {

	private static final long serialVersionUID = 1L;

	//Atributos
	private VentanaCrearTorneo ventanaCrearTorneo;

	//Constructor
	public VentanaAdministrador(VentanaLogin ventanaLogin) {
		super(ventanaLogin, "Administrador");
	}

	@Override
	protected void armarPaneles() {
		agregarSeccion("Torneos internos");
		PanelTorneos pTorneos = new PanelTorneos(this);
		pTorneos.setPanelBotones(new PanelBotonesTorneoAdmin(this, pTorneos));
		agregarPanel("Torneos", pTorneos);

		agregarSeccion("Administración");
		agregarPanel("Personas", new PanelPersonas(this));
		agregarPanel("Deportes e instalaciones", new PanelDeportesEInstalaciones(this));
		agregarPanel("Catálogo e inventario", new PanelInventario(this));
		agregarPanel("Turnos", new PanelTurnos(this));

		agregarSeccion("Información");
		agregarPanel("Historiales y reportes", new PanelReportes(this));
		agregarPanel("Gráficas", new PanelGraficas(this));
		agregarPanel("Consultas generales", new PanelConsultas(this));
	}

	//La llama PanelBotonesTorneoAdmin. Si la ventana ya esta abierta solo la trae al frente.
	public void mostrarVentanaCrearTorneo(PanelTorneos pTorneos) {
		if (ventanaCrearTorneo == null || !ventanaCrearTorneo.isDisplayable()) {
			ventanaCrearTorneo = new VentanaCrearTorneo(this, pTorneos);
		}
		ventanaCrearTorneo.setVisible(true);
		ventanaCrearTorneo.toFront();
	}
}
