package interfaz.jugador;

import interfaz.comun.PanelBotonesTorneoJugador;
import interfaz.comun.PanelCompra;
import interfaz.comun.PanelConsultas;
import interfaz.comun.PanelPuntosYBonos;
import interfaz.comun.PanelTorneos;
import interfaz.login.VentanaLogin;
import interfaz.principal.VentanaPrincipal;
import personas.Estudiante;
import personas.Socio;

/**
 * Ventana de los jugadores: socios, estudiantes y externos. Cada uno ve solo lo suyo (como ConsolaJugador):
 * el externo solo torneos; el estudiante ademas bonos y compras; el socio todo lo de la entrega 2.
 */
public class VentanaJugador extends VentanaPrincipal {

	private static final long serialVersionUID = 1L;

	//Constructor
	public VentanaJugador(VentanaLogin ventanaLogin) {
		super(ventanaLogin, "Jugadores");
	}

	// TODO paso 2.5: revisar que esten todas las pantallas (docs/inventario-pantallas.md, filas 11 a 37)
	//   y que cada tipo de jugador vea solo las suyas.
	@Override
	protected void armarPaneles() {
		agregarSeccion("Torneos internos");
		PanelTorneos pTorneos = new PanelTorneos(this);
		pTorneos.setPanelBotones(new PanelBotonesTorneoJugador(this, pTorneos));
		agregarPanel("Torneos", pTorneos);

		if (usuario instanceof Socio) {
			agregarSeccion("Mi cuenta");
			agregarPanel("Mi cuenta", new PanelMiCuenta(this));
			agregarPanel("Equipos y academias", new PanelEquiposYAcademias(this));
			agregarPanel("Instalaciones y prácticas", new PanelInstalaciones(this));
		}

		if (usuario instanceof Socio || usuario instanceof Estudiante) {
			agregarSeccion("Tienda y cafetería");
			agregarPanel("Tienda", new PanelCompra(this, true, usuario instanceof Socio));
			agregarPanel("Cafetería", new PanelCompra(this, false, false));
			agregarPanel("Puntos y bonos", new PanelPuntosYBonos(this));
		}

		agregarSeccion("General");
		agregarPanel("Consultas generales", new PanelConsultas(this));
	}
}
