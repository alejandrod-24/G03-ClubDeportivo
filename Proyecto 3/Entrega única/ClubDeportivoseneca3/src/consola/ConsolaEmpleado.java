package consola;

import java.util.ArrayList;

import competencias.Fase;
import deportes.Nivel;
import entrenamiento.Asistencia;
import partidos.EstadisticaBaloncesto;
import partidos.EstadisticaFutbol;
import partidos.EstadisticaPadel;
import partidos.EstadisticaPartido;
import partidos.EstadisticaTenis;
import partidos.EstadisticaTenisDeMesa;
import partidos.EstadisticaVoleibol;
import personas.Empleado;
import personas.Entrenador;
import personas.Persona;
import torneos.EstadoTorneo;
import torneos.ParticipanteTorneo;

/**
 * Consola de los empleados: entrenadores y fisioterapeutas.
 * Las opciones de entrenador solo aparecen si el usuario es entrenador.
 * Ejecutar desde la carpeta del proyecto:  java -cp bin consola.ConsolaEmpleado
 */
public class ConsolaEmpleado extends ConsolaBase {

	public static void main(String[] args) {
		new ConsolaEmpleado().ejecutar();
	}

	@Override
	protected String getNombre() {
		return "Consola de empleados";
	}

	@Override
	protected boolean puedeEntrar(Persona usuario) {
		return usuario instanceof Empleado;
	}

	@Override
	protected String getUsuariosDeEjemplo() {
		return "carlos/carlos123, laura/laura123, jaime/jaime123 (entrenadores), pedro/pedro123 (fisioterapeuta)";
	}

	@Override
	protected void armarMenu(Persona usuario) {
		seccion("Mis turnos y sugerencias");
		opcion("Mis turnos", () -> mostrar(club.consultarTurnos()));
		opcion("Solicitar cambio de turno", () -> System.out.println("Solicitud creada: " + club.solicitarCambioTurno(
				entrada.texto("Id del turno (ej. T1)"), entrada.hora("Nueva hora de inicio"), entrada.hora("Nueva hora de fin"))));
		opcion("Mis solicitudes de cambio de turno", () -> mostrar(club.consultarSolicitudes()));
		opcion("Sugerir un articulo o snack", () -> System.out.println("Sugerencia creada: " + club.sugerirProducto(
				entrada.texto("Nombre"), entrada.texto("Categoria (las que empiezan por Snack o Bebida van a la cafeteria)"),
				entrada.monto("Precio sugerido"), entrada.lista("Alergenos (vacio si no tiene)"))));
		opcion("Mis sugerencias", () -> mostrar(club.consultarSugerencias()));

		seccion("Compras");
		opcion("Mi codigo de descuento", () -> System.out.println("Su codigo: " + club.consultarCodigoDescuento()));
		opcion("Comprar en la tienda (15% de descuento automatico)", () -> comprarEnTienda(false));
		opcion("Comprar en la cafeteria", this::comprarEnCafeteria);
		opcion("Mis puntos y compras", () -> System.out.println(club.consultarPuntos()));
		opcion("Mis bonos de descuento", this::verMisBonos);

		//HU-T11: torneos individuales en los dias que no tiene turno
		seccion("Torneos (como jugador)");
		opcion("Inscribirme en un torneo individual", this::inscribirseEnTorneo);
		opcion("Inscribirme en pareja en un torneo de dobles", this::inscribirParejaEnTorneo);
		opcion("Salirme de un torneo", this::salirseDeTorneo);

		if (usuario instanceof Entrenador) {
			opcionesEntrenador();
		}
	}

	private void opcionesEntrenador() {
		seccion("Torneos: equipos (entrenador)");
		opcion("Inscribir un equipo en un torneo", () -> {
			mostrar(club.consultarTorneos(EstadoTorneo.INSCRIPCIONES_ABIERTAS));
			ParticipanteTorneo p = club.inscribirEquipoEnTorneo(entrada.texto("Codigo del torneo"), entrada.texto("Deporte"),
					entrada.texto("Equipo"));
			mostrarInscripcion(p);
		});
		opcion("Retirar un equipo de un torneo", () -> club.retirarEquipoDeTorneo(entrada.texto("Codigo del torneo"),
				entrada.texto("Deporte"), entrada.texto("Equipo")));

		seccion("Partidos internos");
		opcion("Programar partido interno", () -> System.out.println("Programado: " + club.programarPartidoInterno(
				entrada.texto("Deporte"), entrada.texto("Equipo local"), entrada.texto("Equipo visitante"), entrada.fecha("Fecha"))));
		opcion("Registrar alineacion y marcador de un partido interno", () -> club.registrarResultadoInterno(
				entrada.texto("Id del partido (ej. P1)"), entrada.lista("Alineacion local"), entrada.lista("Alineacion visitante"),
				entrada.entero("Marcador local"), entrada.entero("Marcador visitante")));
		opcion("Registrar estadisticas y tarjetas de un jugador (cualquier partido)", () -> {
			String id = entrada.texto("Id del partido");
			String deporte = club.buscarPartido(id).getDeporte().getNombre();
			club.registrarEstadistica(id, leerEstadistica(deporte, entrada.texto("Login del jugador")));
		});
		opcion("Declarar partido no jugado", () -> club.declararNoJugado(entrada.texto("Id del partido")));
		opcion("Consultar sanciones de un equipo", () -> mostrar(club.consultarSanciones(entrada.texto("Deporte"),
				entrada.texto("Equipo"))));

		seccion("Competencias");
		opcion("Inscribir equipo en competencia", () -> club.inscribirEquipoEnCompetencia(entrada.texto("Competencia"),
				entrada.entero("Temporada"), entrada.texto("Deporte del equipo"), entrada.texto("Equipo")));
		opcion("Definir nomina", () -> club.definirNomina(entrada.texto("Competencia"), entrada.entero("Temporada"),
				entrada.texto("Equipo"), entrada.lista("Logins de la nomina")));
		opcion("Programar partido de competencia", () -> System.out.println("Programado: " + club.programarPartidoCompetencia(
				entrada.texto("Competencia"), entrada.entero("Temporada"), entrada.texto("Equipo"),
				entrada.texto("Institucion rival"), entrada.texto("Escenario"), entrada.fecha("Fecha"),
				entrada.opcion("Fase", Fase.class))));
		opcion("Registrar partido de competencia", () -> {
			club.registrarPartidoCompetencia(entrada.texto("Id del partido"), entrada.lista("Alineacion"),
					entrada.entero("Goles/puntos del club"), entrada.entero("Goles/puntos del rival"), new ArrayList<>());
			System.out.println("Registrado. Las estadisticas y tarjetas se agregan con la opcion de estadisticas.");
		});

		seccion("Academias");
		opcion("Asignar nivel a un socio", () -> club.asignarNivel(entrada.texto("Deporte"), entrada.texto("Login del socio"),
				entrada.opcion("Nuevo nivel", Nivel.class)));
		opcion("Registrar resultado de un partido de practica", () -> {
			club.registrarResultadoPractica(entrada.texto("Id del partido"), entrada.entero("Sets del lado A"),
					entrada.entero("Sets del lado B"), new ArrayList<>());
			System.out.println("Registrado y ELO actualizado. Las estadisticas se agregan con la opcion de estadisticas.");
		});

		seccion("Entrenamientos");
		opcion("Planificar sesion", () -> System.out.println("Planificada: " + club.planificarSesion(
				entrada.texto("Codigo de la instalacion"), entrada.fechaHora(), entrada.entero("Duracion en minutos"),
				entrada.lista("Convocados"))));
		opcion("Modificar sesion", () -> club.modificarSesion(entrada.texto("Id de la sesion (ej. S1)"),
				entrada.texto("Codigo de la instalacion"), entrada.fechaHora(), entrada.entero("Duracion en minutos"),
				entrada.lista("Convocados")));
		opcion("Cancelar sesion", () -> club.cancelarSesion(entrada.texto("Id de la sesion")));
		opcion("Registrar asistencia", () -> club.registrarAsistencia(entrada.texto("Id de la sesion"),
				entrada.texto("Login del convocado"), entrada.opcion("Asistencia", Asistencia.class)));
		opcion("Registrar evaluacion", () -> club.registrarEvaluacion(entrada.texto("Id de la sesion"),
				entrada.texto("Login del convocado"), entrada.entero("Nota (1 a 5)"), entrada.textoOpcional("Comentario")));
		opcion("Analiticas de un jugador", () -> System.out.println(club.consultarAnaliticasJugador(
				entrada.texto("Login del jugador"), entrada.fecha("Desde"), entrada.fecha("Hasta"))));
		opcion("Analiticas de un equipo o academia", () -> System.out.println(club.consultarAnaliticasGrupo(
				entrada.texto("Deporte"), entrada.textoOpcional("Equipo (vacio para una academia)"), entrada.fecha("Desde"),
				entrada.fecha("Hasta"))));
		opcion("Mi agenda", () -> mostrar(club.consultarAgenda()));
	}

	private EstadisticaPartido leerEstadistica(String deporte, String login) {
		switch (deporte) {
		case EstadisticaFutbol.DEPORTE:
			return new EstadisticaFutbol(login, entrada.entero("Goles"), entrada.entero("Asistencias"),
					entrada.entero("Tarjetas amarillas (0 a 2)"), entrada.siNo("Tarjeta roja"));
		case EstadisticaBaloncesto.DEPORTE:
			return new EstadisticaBaloncesto(login, entrada.entero("Puntos"), entrada.entero("Rebotes"));
		case EstadisticaVoleibol.DEPORTE:
			return new EstadisticaVoleibol(login, entrada.entero("Aces"), entrada.entero("Bloqueos"));
		case EstadisticaTenis.DEPORTE:
			return new EstadisticaTenis(login, entrada.entero("Sets ganados"), entrada.entero("Games ganados"),
					entrada.entero("Aces"), entrada.entero("Errores no forzados"));
		case EstadisticaPadel.DEPORTE:
			return new EstadisticaPadel(login, entrada.entero("Sets ganados"), entrada.entero("Games ganados"),
					entrada.entero("Aces"), entrada.entero("Errores no forzados"));
		case EstadisticaTenisDeMesa.DEPORTE:
			return new EstadisticaTenisDeMesa(login, entrada.entero("Sets ganados"), entrada.entero("Puntos totales"));
		default:
			throw new IllegalArgumentException("No hay estadisticas definidas para " + deporte);
		}
	}
}
