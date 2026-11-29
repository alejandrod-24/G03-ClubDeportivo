package pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pruebas.TorneosDePrueba.DOMINGO;
import static pruebas.TorneosDePrueba.MARCADOR;
import static pruebas.TorneosDePrueba.entrar;
import static pruebas.TorneosDePrueba.nombres;
import static pruebas.TorneosDePrueba.participa;
import static pruebas.TorneosDePrueba.rechaza;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import deportes.Nivel;
import global.Club;
import instalaciones.Modalidad;
import torneos.Encuentro;
import torneos.EstadoTorneo;
import torneos.Ronda;
import torneos.Torneo;

/**
 * HU-T02: Iniciar torneo y generar llaves. HU-T03: Registrar resultado de un encuentro.
 * Torneo de Tenis Intermedio de 8 cupos el domingo con jugadores de ranking conocido:
 * 1 valentina (1500), 2 luis (1480), 3 felipe, 4 daniela, 5 santiago, 6 paula, 7 sebastian, 8 natalia.
 */
@DisplayName("T02-T03. Llaves y resultados del torneo")
class LlavesTorneoTest {

	private static final List<String> SIEMBRA = List.of("valentina", "luis", "felipe", "daniela", "santiago", "paula",
			"sebastian", "natalia");

	private Club club;
	private Torneo torneo;
	private String codigo;

	@BeforeEach
	void setUp() {
		club = Utilidades.clubDePrueba();
		//6 socios entran a la academia de tenis con ELO por debajo de luis; todos quedan en el top 10
		String[] nuevos = {"felipe", "daniela", "santiago", "paula", "sebastian", "natalia"};
		for (int i = 0; i < nuevos.length; i++) {
			TorneosDePrueba.academia(club, nuevos[i], "Tenis", Nivel.INTERMEDIO, 1470 - 10 * i);
		}
		torneo = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, DOMINGO);
		codigo = torneo.getCodigo();
	}

	//Inscribe en orden inverso al ranking para comprobar que la siembra no depende del orden de inscripcion
	private void inscribirPrimeros(int cuantos) {
		List<String> logins = new ArrayList<>(SIEMBRA.subList(0, cuantos));
		Collections.reverse(logins);
		TorneosDePrueba.inscribir(club, codigo, logins.toArray(new String[0]));
	}

	private Torneo iniciarLleno() {
		inscribirPrimeros(8);
		return TorneosDePrueba.iniciar(club, torneo, DOMINGO);
	}

	private void assertCruce(Torneo t, String id, String a, String b) {
		Encuentro e = t.buscarEncuentro(id);
		assertNotNull(e, "existe " + id);
		assertEquals(a, e.getParticipanteA().getNombre(), id);
		assertEquals(b, e.getParticipanteB().getNombre(), id);
	}

	private void registrar(String encuentro, String ganador) {
		club.registrarResultadoTorneo(codigo, encuentro, ganador, MARCADOR);
	}

	//Cuartos con victoria de los mejores sembrados: semifinales valentina-daniela y luis-felipe
	private void jugarCuartos() {
		registrar("Cuartos 1", "valentina");
		registrar("Cuartos 2", "daniela");
		registrar("Cuartos 3", "luis");
		registrar("Cuartos 4", "felipe");
	}

	@Nested
	@DisplayName("HU-T02: iniciar torneo y generar llaves")
	class Iniciar {

		@Test
		@DisplayName("cupos llenos: 1-8, 4-5, 2-7 y 3-6, con final y partido por el tercer puesto")
		void cuposLlenos() {
			Torneo t = iniciarLleno();
			assertEquals(EstadoTorneo.EN_CURSO, t.getEstado());
			assertEquals(SIEMBRA, nombres(t.getSiembra()));
			assertCruce(t, "Cuartos 1", "valentina", "natalia");
			assertCruce(t, "Cuartos 2", "daniela", "santiago");
			assertCruce(t, "Cuartos 3", "luis", "sebastian");
			assertCruce(t, "Cuartos 4", "felipe", "paula");
			assertEquals(Ronda.SEMIFINAL, t.buscarEncuentro("Semifinal 1").getRonda());
			assertEquals(Ronda.FINAL, t.buscarEncuentro("Final").getRonda());
			assertEquals(Ronda.TERCER_PUESTO, t.buscarEncuentro("Tercer puesto").getRonda());
			assertNull(t.buscarEncuentro("Final").getParticipanteA(), "la final todavia no tiene rivales");
		}

		@Test
		@DisplayName("byes: con 6 inscritos los sembrados 1 y 2 pasan directo a semifinal")
		void byes() {
			inscribirPrimeros(6);
			Torneo t = TorneosDePrueba.iniciar(club, torneo, DOMINGO);
			assertTrue(t.buscarEncuentro("Cuartos 1").esBye());
			assertTrue(t.buscarEncuentro("Cuartos 3").esBye());
			assertCruce(t, "Cuartos 2", "daniela", "santiago");
			assertCruce(t, "Cuartos 4", "felipe", "paula");
			assertTrue(participa(t.buscarEncuentro("Semifinal 1"), "valentina"));
			assertTrue(participa(t.buscarEncuentro("Semifinal 2"), "luis"));
			entrar(club, "admin");
			rechaza(() -> registrar("Cuartos 1", "valentina"), "un bye no se juega");
		}

		@Test
		@DisplayName("sin ranking: primero los que tienen ranking y despues por orden de inscripcion")
		void participantesSinRanking() {
			TorneosDePrueba.registrar(club, "Juan Perez", "juan@gmail.com");
			TorneosDePrueba.registrar(club, "Sara Martinez", "sara@uniandes.edu.co");
			Torneo t4 = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 4, DOMINGO);
			TorneosDePrueba.inscribir(club, t4.getCodigo(), "juan", "luis", "sara", "valentina");
			Torneo iniciado = TorneosDePrueba.iniciar(club, t4, DOMINGO);
			assertEquals(List.of("valentina", "luis", "juan", "sara"), nombres(iniciado.getSiembra()));
			assertCruce(iniciado, "Semifinal 1", "valentina", "sara");
			assertCruce(iniciado, "Semifinal 2", "luis", "juan");
		}

		@Test
		@DisplayName("faltan inscritos: con 8 cupos se necesitan al menos 5")
		void faltanInscritos() {
			inscribirPrimeros(4);
			entrar(club, "admin");
			rechaza(() -> club.iniciarTorneo(codigo));
			assertEquals(EstadoTorneo.INSCRIPCIONES_ABIERTAS, torneo.getEstado());
			assertTrue(torneo.getEncuentros().isEmpty(), "no se generan llaves");
			TorneosDePrueba.inscribir(club, codigo, "santiago");
			assertEquals(EstadoTorneo.EN_CURSO, TorneosDePrueba.iniciar(club, torneo, DOMINGO).getEstado(), "con 5 si");
		}

		@Test
		@DisplayName("torneo ya iniciado o inexistente")
		void yaIniciado() {
			iniciarLleno();
			rechaza(() -> club.iniciarTorneo(codigo));
			rechaza(() -> club.iniciarTorneo("T-99"));
		}

		@Test
		@DisplayName("inscripciones cerradas: nadie se inscribe ni se sale")
		void inscripcionesCerradas() {
			inscribirPrimeros(7);
			TorneosDePrueba.iniciar(club, torneo, DOMINGO);
			entrar(club, "natalia");
			rechaza(() -> club.inscribirseEnTorneo(codigo));
			entrar(club, "luis");
			rechaza(() -> club.salirseDeTorneo(codigo));
			assertEquals(7, torneo.getInscritos().size());
		}

		@Test
		@DisplayName("solo el administrador puede iniciar torneos")
		void rolSinPermiso() {
			inscribirPrimeros(8);
			entrar(club, "ana");
			rechaza(() -> club.iniciarTorneo(codigo));
			assertEquals(EstadoTorneo.INSCRIPCIONES_ABIERTAS, torneo.getEstado());
		}
	}

	@Nested
	@DisplayName("HU-T03: registrar resultado de un encuentro")
	class Resultados {

		@BeforeEach
		void iniciar() {
			iniciarLleno();
		}

		@Test
		@DisplayName("el ganador avanza a su encuentro de semifinal")
		void avanceDelGanador() {
			Encuentro e = club.registrarResultadoTorneo(codigo, "Cuartos 1", "valentina", MARCADOR);
			assertTrue(e.estaJugado());
			assertEquals("valentina", e.getGanador().getNombre());
			assertEquals(MARCADOR, e.getMarcador());
			assertTrue(participa(torneo.buscarEncuentro("Semifinal 1"), "valentina"));
			assertFalse(participa(torneo.buscarEncuentro("Semifinal 1"), "natalia"));
		}

		@Test
		@DisplayName("los perdedores de semifinal pasan al partido por el tercer puesto")
		void pasoAlTercerPuesto() {
			jugarCuartos();
			registrar("Semifinal 2", "luis");
			assertTrue(participa(torneo.buscarEncuentro("Final"), "luis"));
			assertTrue(participa(torneo.buscarEncuentro("Tercer puesto"), "felipe"));
			assertEquals(EstadoTorneo.EN_CURSO, torneo.getEstado());
		}

		@Test
		@DisplayName("con la final y el tercer puesto el torneo queda Finalizado con posiciones del 1 al 4")
		void finDelTorneo() {
			jugarCuartos();
			registrar("Semifinal 1", "valentina");
			registrar("Semifinal 2", "luis");
			registrar("Tercer puesto", "daniela");
			assertEquals(EstadoTorneo.EN_CURSO, torneo.getEstado(), "falta la final");
			registrar("Final", "valentina");
			assertEquals(EstadoTorneo.FINALIZADO, torneo.getEstado());
			assertEquals(List.of("valentina", "luis", "daniela", "felipe"), nombres(torneo.getPosiciones()));
		}

		@Test
		@DisplayName("ganador que no juega ese encuentro: el cuadro no cambia")
		void ganadorQueNoJuega() {
			rechaza(() -> registrar("Cuartos 1", "luis"));
			rechaza(() -> registrar("Cuartos 1", "pepito"));
			assertFalse(torneo.buscarEncuentro("Cuartos 1").estaJugado());
			assertFalse(participa(torneo.buscarEncuentro("Semifinal 1"), "luis"));
		}

		@Test
		@DisplayName("encuentro sin rivales definidos o inexistente")
		void sinRivalesDefinidos() {
			rechaza(() -> registrar("Semifinal 1", "valentina"));
			registrar("Cuartos 1", "valentina");
			rechaza(() -> registrar("Final", "valentina"));
			rechaza(() -> registrar("Cuartos 9", "valentina"));
		}

		@Test
		@DisplayName("resultado repetido")
		void resultadoRepetido() {
			registrar("Cuartos 1", "valentina");
			rechaza(() -> registrar("Cuartos 1", "natalia"));
			assertEquals("valentina", torneo.buscarEncuentro("Cuartos 1").getGanador().getNombre());
		}

		@Test
		@DisplayName("marcador vacio")
		void marcadorVacio() {
			rechaza(() -> club.registrarResultadoTorneo(codigo, "Cuartos 1", "valentina", " "));
			rechaza(() -> club.registrarResultadoTorneo(codigo, "Cuartos 1", "valentina", null));
		}

		@Test
		@DisplayName("torneo en Inscripciones abiertas o Finalizado")
		void torneoQueNoEstaEnCurso() {
			Torneo abierto = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 4,
					DOMINGO.plusDays(7));
			rechaza(
					() -> club.registrarResultadoTorneo(abierto.getCodigo(), "Semifinal 1", "valentina", MARCADOR));
			TorneosDePrueba.jugarHastaElFinal(club, codigo, "valentina");
			assertEquals(EstadoTorneo.FINALIZADO, torneo.getEstado());
			rechaza(() -> registrar("Final", "luis"));
		}

		@Test
		@DisplayName("solo el administrador registra resultados")
		void rolSinPermiso() {
			entrar(club, "ana");
			rechaza(() -> registrar("Cuartos 1", "valentina"));
			entrar(club, "valentina");
			rechaza(() -> registrar("Cuartos 1", "valentina"), "ni siquiera un participante");
		}
	}
}
