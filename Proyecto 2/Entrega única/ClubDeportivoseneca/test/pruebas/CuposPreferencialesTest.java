package pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pruebas.TorneosDePrueba.VIERNES;
import static pruebas.TorneosDePrueba.entrar;
import static pruebas.TorneosDePrueba.rechaza;

import java.time.LocalDate;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import deportes.Nivel;
import global.Club;
import global.Reloj;
import instalaciones.Modalidad;
import torneos.ParticipanteTorneo;
import torneos.Torneo;

/**
 * HU-T09: Ocupar un cupo preferencial.
 * Torneo de Tenis Intermedio de 8 cupos (2 preferenciales y 6 regulares) el viernes 23 de octubre.
 * En los datos iniciales la academia de tenis tiene 5 jugadores, asi que todos estan entre los 10 mejores.
 */
@DisplayName("T09. Cupos preferenciales")
class CuposPreferencialesTest {

	//Socios sin ranking de tenis
	private static final String[] REGULARES = {"ricardo", "carolina", "miguel", "isabel", "nicolas", "jorge"};
	private static final LocalDate MIERCOLES = VIERNES.minusDays(2);
	private static final LocalDate DOMINGO_ANTES = VIERNES.minusDays(5);

	private Club club;
	private Torneo torneo;

	@BeforeEach
	void setUp() {
		club = Utilidades.clubDePrueba();
		torneo = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, VIERNES);
		TorneosDePrueba.inscribir(club, torneo.getCodigo(), REGULARES);
	}

	@Test
	@DisplayName("con los regulares llenos, un jugador del top 10 ocupa un cupo preferencial")
	void cupoPreferencial() {
		assertEquals(0, torneo.getCuposRegularesLibres());
		entrar(club, "valentina");
		ParticipanteTorneo p = club.inscribirseEnTorneo(torneo.getCodigo());
		assertTrue(p.esPreferencial());
		assertEquals(1, torneo.getCuposPreferencialesLibres());
	}

	@Test
	@DisplayName("sin ranking no puede tomar un preferencial aunque haya libres")
	void sinRanking() {
		entrar(club, "juliana");
		rechaza(() -> club.inscribirseEnTorneo(torneo.getCodigo()));
		assertEquals(2, torneo.getCuposPreferencialesLibres());
	}

	@Test
	@DisplayName("solo cuentan los 10 primeros del ranking del deporte")
	void soloElTop10() {
		//8 socios entran a la academia por encima de diego (1650): valentina queda 10.a y luis 11.o
		String[] nuevos = {"andres", "felipe", "daniela", "santiago", "paula", "sebastian", "natalia", "juliana"};
		for (int i = 0; i < nuevos.length; i++) {
			TorneosDePrueba.academia(club, nuevos[i], "Tenis", Nivel.AVANZADO, 1700 + 10 * i);
		}
		entrar(club, "luis");
		rechaza(() -> club.inscribirseEnTorneo(torneo.getCodigo()), "luis es 11.o");
		entrar(club, "valentina");
		assertTrue(club.inscribirseEnTorneo(torneo.getCodigo()).esPreferencial(), "valentina es 10.a");
	}

	@Test
	@DisplayName("faltando 2 dias los preferenciales vacios pasan a ser regulares")
	void liberacion() {
		entrar(club, "valentina");
		club.inscribirseEnTorneo(torneo.getCodigo());
		Reloj.fijar(MIERCOLES);
		assertEquals(0, torneo.getCuposPreferencialesLibres());
		assertEquals(1, torneo.getCuposRegularesLibres());
		entrar(club, "juliana");
		assertFalse(club.inscribirseEnTorneo(torneo.getCodigo()).esPreferencial());
		assertEquals(0, TorneosDePrueba.cuposLibres(torneo));
	}

	@Test
	@DisplayName("antes de la liberacion el preferencial sigue reservado")
	void antesDeLaLiberacion() {
		Reloj.fijar(DOMINGO_ANTES);
		entrar(club, "juliana");
		rechaza(() -> club.inscribirseEnTorneo(torneo.getCodigo()));
		assertEquals(2, torneo.getCuposPreferencialesLibres());
	}
}
