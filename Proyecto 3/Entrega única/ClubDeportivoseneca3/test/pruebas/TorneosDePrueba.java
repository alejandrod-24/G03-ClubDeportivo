package pruebas;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.function.Executable;

import deportes.Categoria;
import deportes.Nivel;
import global.Club;
import global.Reloj;
import instalaciones.Modalidad;
import personas.Persona;
import torneos.Encuentro;
import torneos.ParticipanteTorneo;
import torneos.TipoTorneo;
import torneos.Torneo;

/**
 * Utilidades compartidas por las pruebas de torneos internos (HU-T01 a HU-T15).
 *
 * Contrato que asumen las pruebas (se escribieron antes que la implementacion, TDD):
 * - El nombre de un participante es el login del jugador, "login1/login2" para una pareja
 *   (primero quien la inscribio) o el nombre del equipo.
 * - Los encuentros se identifican como "Octavos N", "Cuartos N", "Semifinal N", "Final" y "Tercer puesto".
 * - Los registros con correo (estudiantes y externos) usan la password 1234, igual que los socios.
 */
public final class TorneosDePrueba {

	//Fechas relativas a Utilidades.FECHA_INICIAL (sabado 17 de octubre de 2026).
	//Segun los turnos de DatosIniciales: carlos, laura y pedro trabajan de lunes a sabado,
	//jaime solo lunes, miercoles y viernes en la manana y el domingo no trabaja nadie.
	public static final LocalDate MARTES = LocalDate.of(2026, 10, 20);
	public static final LocalDate VIERNES = LocalDate.of(2026, 10, 23);
	public static final LocalDate SABADO = LocalDate.of(2026, 10, 24);
	public static final LocalDate DOMINGO = LocalDate.of(2026, 10, 25);

	public static final String MARCADOR = "6-4, 6-3";
	public static final int BONO = 10;

	private static final Set<String> EMPLEADOS = Set.of("admin", "carlos", "laura", "pedro", "jaime");

	private TorneosDePrueba() {
	}

	public static String password(String login) {
		return EMPLEADOS.contains(login) ? login + "123" : "1234";
	}

	public static void entrar(Club club, String login) {
		club.iniciarSesion(login, password(login));
	}

	//Torneo individual recreativo con bono del 10% (lo crea el administrador)
	public static Torneo recreativo(Club club, String deporte, Nivel nivel, Modalidad modalidad, int cupos, LocalDate fecha) {
		entrar(club, "admin");
		return club.crearTorneo(deporte, null, nivel, modalidad, cupos, fecha, TipoTorneo.RECREATIVO, BONO, 0, 0);
	}

	public static Torneo competitivo(Club club, String deporte, Nivel nivel, Modalidad modalidad, int cupos, LocalDate fecha,
			long tarifa, long premio) {
		entrar(club, "admin");
		return club.crearTorneo(deporte, null, nivel, modalidad, cupos, fecha, TipoTorneo.COMPETITIVO, 0, tarifa, premio);
	}

	//Torneo de deporte de conjunto (sin modalidad)
	public static Torneo deConjunto(Club club, String deporte, Categoria categoria, int cupos, LocalDate fecha) {
		entrar(club, "admin");
		return club.crearTorneo(deporte, categoria, null, null, cupos, fecha, TipoTorneo.RECREATIVO, BONO, 0, 0);
	}

	//Registra un estudiante (@uniandes.edu.co) o un externo (cualquier otro dominio) y devuelve su cuenta
	public static Persona registrar(Club club, String nombre, String correo) {
		club.cerrarSesion();
		return club.registrarseConCorreo(nombre, correo, "1234");
	}

	//Cada login inicia sesion y se inscribe solo, en ese orden
	public static void inscribir(Club club, String codigo, String... logins) {
		for (String login : logins) {
			entrar(club, login);
			club.inscribirseEnTorneo(codigo);
		}
	}

	//El socio inicia sesion y entra a la academia del deporte con ese nivel y ELO
	public static void academia(Club club, String login, String deporte, Nivel nivel, int elo) {
		entrar(club, login);
		club.inscribirseEnAcademia(deporte, nivel, elo);
	}

	//Pone el reloj en la fecha del torneo y el administrador lo inicia
	public static Torneo iniciar(Club club, Torneo torneo, LocalDate fecha) {
		Reloj.fijar(fecha);
		entrar(club, "admin");
		return club.iniciarTorneo(torneo.getCodigo());
	}

	//Juega todos los encuentros pendientes. Gana el participante que contiene a campeon y si no esta, el primero.
	public static Torneo jugarHastaElFinal(Club club, String codigo, String campeon) {
		entrar(club, "admin");
		for (int i = 0; i < 64; i++) {
			Torneo torneo = club.consultarTorneo(codigo);
			Encuentro siguiente = siguienteEncuentro(torneo);
			if (siguiente == null) {
				return torneo;
			}
			ParticipanteTorneo ganador = contiene(siguiente.getParticipanteB(), campeon) ? siguiente.getParticipanteB()
					: siguiente.getParticipanteA();
			club.registrarResultadoTorneo(codigo, siguiente.getId(), ganador.getNombre(), MARCADOR);
		}
		fail("El torneo " + codigo + " no termino");
		return null;
	}

	//Primer encuentro con los dos rivales definidos que falta por jugar (null si no hay)
	public static Encuentro siguienteEncuentro(Torneo torneo) {
		for (Encuentro e : torneo.getEncuentros()) {
			if (!e.esBye() && !e.estaJugado() && e.getParticipanteA() != null && e.getParticipanteB() != null) {
				return e;
			}
		}
		return null;
	}

	public static boolean contiene(ParticipanteTorneo participante, String login) {
		return participante != null && (participante.getNombre().equals(login) || participante.getLogins().contains(login));
	}

	public static boolean participa(Encuentro encuentro, String nombre) {
		return contiene(encuentro.getParticipanteA(), nombre) || contiene(encuentro.getParticipanteB(), nombre);
	}

	public static List<String> nombres(List<ParticipanteTorneo> participantes) {
		List<String> nombres = new ArrayList<>();
		for (ParticipanteTorneo p : participantes) {
			nombres.add(p.getNombre());
		}
		return nombres;
	}

	//El sistema rechaza la accion con una validacion (IllegalArgumentException o IllegalStateException, como el resto
	//del Club). Asi un NullPointerException o un metodo sin implementar no cuentan como rechazo valido.
	public static RuntimeException rechaza(Executable accion, String motivo) {
		RuntimeException e = assertThrows(RuntimeException.class, accion, motivo);
		assertTrue(e instanceof IllegalArgumentException || e instanceof IllegalStateException,
				"se esperaba un rechazo por validacion" + (motivo.isEmpty() ? "" : " (" + motivo + ")") + " pero fue " + e);
		return e;
	}

	public static RuntimeException rechaza(Executable accion) {
		return rechaza(accion, "");
	}

	public static int cuposLibres(Torneo torneo) {
		return torneo.getCuposRegularesLibres() + torneo.getCuposPreferencialesLibres();
	}
}
