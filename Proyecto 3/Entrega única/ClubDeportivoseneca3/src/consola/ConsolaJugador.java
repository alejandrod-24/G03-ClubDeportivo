package consola;

import deportes.Nivel;
import instalaciones.Modalidad;
import personas.Estudiante;
import personas.Externo;
import personas.Persona;
import personas.Registrado;
import personas.Socio;

/**
 * Consola de los jugadores: socios del club, estudiantes de la universidad y personas externas.
 * Los estudiantes y externos se registran con su correo desde el menu de inicio (HU-T05).
 * Cada uno ve solo las opciones que le corresponden.
 * Ejecutar desde la carpeta del proyecto:  java -cp bin consola.ConsolaJugador
 */
public class ConsolaJugador extends ConsolaBase {

	public static void main(String[] args) {
		new ConsolaJugador().ejecutar();
	}

	@Override
	protected String getNombre() {
		return "Consola de jugadores";
	}

	@Override
	protected boolean puedeEntrar(Persona usuario) {
		return usuario instanceof Socio || usuario instanceof Registrado;
	}

	@Override
	protected String getUsuariosDeEjemplo() {
		return "ana, luis, diego, valentina... (socios, password 1234). Estudiantes y externos: registrese con su correo";
	}

	@Override
	protected void armarInicio() {
		super.armarInicio();
		opcion("Registrarme con mi correo (estudiantes y externos)", () -> {
			Persona p = club.registrarseConCorreo(entrada.texto("Nombre"), entrada.texto("Correo (usuario@dominio)"),
					entrada.texto("Password"));
			System.out.println("Cuenta creada. Su login es '" + p.getLogin() + "' (" + p.getRol() + ")");
		});
	}

	@Override
	protected void armarMenu(Persona usuario) {
		seccion("Torneos internos");
		opcion("Inscribirme en un torneo individual", this::inscribirseEnTorneo);
		opcion("Inscribirme en pareja en un torneo de dobles", this::inscribirParejaEnTorneo);
		opcion("Salirme de un torneo", this::salirseDeTorneo);
		if (!(usuario instanceof Externo)) {
			opcion("Mis bonos de descuento", this::verMisBonos);
		}
		if (usuario instanceof Estudiante) {
			seccion("Tienda y cafeteria");
			opcion("Comprar en la tienda", () -> comprarEnTienda(false));
			opcion("Comprar en la cafeteria", this::comprarEnCafeteria);
		}
		if (usuario instanceof Socio) {
			opcionesSocio();
		}
	}

	private void opcionesSocio() {
		seccion("Mi cuenta");
		opcion("Ver mi perfil", () -> System.out.println(club.consultarPerfil()));
		opcion("Mi calendario", () -> mostrar(club.consultarCalendario()));
		opcion("Pagar la mensualidad del mes", () -> System.out.println("Pagada: " + club.pagarMensualidad()));

		seccion("Equipos");
		opcion("Inscribirme a un equipo", () -> club.inscribirseEnEquipo(entrada.texto("Deporte (Futbol, Baloncesto, Voleibol)"),
				entrada.texto("Equipo"), entrada.texto("Posicion"), entrada.entero("Numero de camiseta")));
		opcion("Retirarme de un equipo", () -> club.retirarseDeEquipo(entrada.texto("Deporte"), entrada.texto("Equipo")));

		seccion("Academias, instalaciones y practicas");
		opcion("Inscribirme a una academia", () -> System.out.println("Inscrito: " + club.inscribirseEnAcademia(
				entrada.texto("Deporte (Tenis, Padel, Tenis de mesa)"), entrada.opcion("Nivel", Nivel.class),
				entrada.entero("ELO inicial (ej. 1500)"))));
		opcion("Retirarme de una academia", () -> club.retirarseDeAcademia(entrada.texto("Deporte")));
		opcion("Consultar disponibilidad de instalaciones", () -> mostrar(club.consultarDisponibilidad(entrada.texto("Deporte"),
				entrada.fechaHora())));
		opcion("Reservar una instalacion", () -> System.out.println("Reservada: " + club.reservarInstalacion(
				entrada.texto("Deporte"), entrada.texto("Codigo de la instalacion (ej. TEN-1)"), entrada.fechaHora(),
				entrada.entero("Numero de jugadores"), entrada.opcion("Modalidad", Modalidad.class))));
		opcion("Cancelar una reserva", () -> club.cancelarReserva(entrada.texto("Id de la reserva (ej. R1)")));
		opcion("Programar un partido de practica", () -> System.out.println("Programado: " + club.programarPartidoPractica(
				entrada.texto("Deporte"), entrada.texto("Codigo de la instalacion"), entrada.fechaHora(),
				entrada.lista("Otros participantes (1 para sencillos, 3 para dobles; puede incluir un entrenador)"))));
		opcion("Cancelar un partido de practica", () -> club.cancelarPartidoPractica(entrada.texto("Id del partido (ej. P3)")));
		opcion("Registrar ingreso a una instalacion", () -> System.out.println("Ingreso: " + club.registrarIngreso(
				entrada.texto("Codigo de la instalacion"))));
		opcion("Registrar salida de la instalacion", club::registrarSalida);
		opcion("Mis partidos de practica y ranking", () -> System.out.println(club.consultarPartidosYRanking()));
		opcion("Mi desempeno en entrenamientos", () -> System.out.println(club.consultarDesempeno()));

		seccion("Tienda y cafeteria");
		opcion("Comprar en la tienda", () -> comprarEnTienda(true));
		opcion("Comprar en la cafeteria", this::comprarEnCafeteria);
		opcion("Mis puntos y compras", () -> System.out.println(club.consultarPuntos()));
		opcion("Ya termine mi bebida caliente", club::declararFinBebidaCaliente);
	}
}
