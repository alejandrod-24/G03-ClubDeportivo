package pruebas;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pruebas.TorneosDePrueba.DOMINGO;
import static pruebas.TorneosDePrueba.MARTES;
import static pruebas.TorneosDePrueba.SABADO;
import static pruebas.TorneosDePrueba.cuposLibres;
import static pruebas.TorneosDePrueba.entrar;
import static pruebas.TorneosDePrueba.nombres;
import static pruebas.TorneosDePrueba.rechaza;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import deportes.Categoria;
import deportes.Nivel;
import global.Club;
import instalaciones.Modalidad;
import torneos.ParticipanteTorneo;
import torneos.Torneo;

/**
 * HU-T06 inscripcion individual, HU-T07 parejas, HU-T08 equipos, HU-T10 salirse de un torneo
 * y HU-T11 inscripcion de empleados.
 */
@DisplayName("T06-T11. Inscripcion y salida de torneos")
class InscripcionTorneoTest {

	//Socios sin ranking de tenis: llenan los 6 cupos regulares de un torneo de 8
	private static final String[] SIN_RANKING = {"felipe", "daniela", "santiago", "paula", "sebastian", "natalia"};

	private Club club;
	private Torneo tenis;
	private Torneo tenisCompetitivo;
	private Torneo padel;
	private Torneo futbol;

	@BeforeEach
	void setUp() {
		club = Utilidades.clubDePrueba();
		tenis = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, DOMINGO);
		tenisCompetitivo = TorneosDePrueba.competitivo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, DOMINGO,
				30000, 200000);
		padel = TorneosDePrueba.recreativo(club, "Padel", Nivel.INTERMEDIO, Modalidad.DOBLES, 8, SABADO);
		futbol = TorneosDePrueba.deConjunto(club, "Futbol", Categoria.MAYORES, 4, DOMINGO);
		TorneosDePrueba.registrar(club, "Sara Martinez", "sara@uniandes.edu.co");
		TorneosDePrueba.registrar(club, "Juan Perez", "juan@gmail.com");
	}

	@Nested
	@DisplayName("HU-T06: inscribirse en un torneo individual")
	class Individual {

		@Test
		@DisplayName("inscripcion valida en un cupo regular")
		void inscripcionValida() {
			entrar(club, "felipe");
			int regulares = tenis.getCuposRegularesLibres();
			ParticipanteTorneo p = club.inscribirseEnTorneo(tenis.getCodigo());
			assertEquals("felipe", p.getNombre());
			assertFalse(p.esPreferencial());
			assertEquals(0, p.getTarifa(), "los torneos recreativos no tienen costo");
			assertEquals(regulares - 1, tenis.getCuposRegularesLibres());
			assertTrue(nombres(tenis.getInscritos()).contains("felipe"));

			entrar(club, "luis");
			int libres = cuposLibres(tenis);
			assertDoesNotThrow(() -> club.inscribirseEnTorneo(tenis.getCodigo()), "luis es Intermedio");
			assertEquals(libres - 1, cuposLibres(tenis));
		}

		@Test
		@DisplayName("torneo competitivo: se muestra la tarifa que debe pagar")
		void tarifaEnCompetitivo() {
			entrar(club, "sara");
			ParticipanteTorneo p = club.inscribirseEnTorneo(tenisCompetitivo.getCodigo());
			assertEquals(30000, p.getTarifa());
			assertTrue(p.recibePremioEnEfectivo());
		}

		@Test
		@DisplayName("estudiantes y externos sin nivel se pueden inscribir en cualquier nivel")
		void sinNivelRegistrado() {
			TorneosDePrueba.inscribir(club, tenis.getCodigo(), "sara", "juan");
			assertEquals(List.of("sara", "juan"), nombres(tenis.getInscritos()));
		}

		@Test
		@DisplayName("sin cupos regulares para un jugador sin ranking alto")
		void sinCuposRegulares() {
			TorneosDePrueba.inscribir(club, tenis.getCodigo(), SIN_RANKING);
			assertEquals(0, tenis.getCuposRegularesLibres());
			entrar(club, "nicolas");
			rechaza(() -> club.inscribirseEnTorneo(tenis.getCodigo()));
			assertEquals(6, tenis.getInscritos().size());
		}

		@Test
		@DisplayName("nivel que no corresponde: Principiante en un torneo Intermedio")
		void nivelQueNoCorresponde() {
			entrar(club, "ana");
			rechaza(() -> club.inscribirseEnTorneo(tenis.getCodigo()));
			assertTrue(tenis.getInscritos().isEmpty());
		}

		@Test
		@DisplayName("inscripcion repetida")
		void inscripcionRepetida() {
			entrar(club, "luis");
			club.inscribirseEnTorneo(tenis.getCodigo());
			rechaza(() -> club.inscribirseEnTorneo(tenis.getCodigo()));
			assertEquals(1, tenis.getInscritos().size());
		}

		@Test
		@DisplayName("en dobles se inscribe en pareja y en conjunto se inscriben equipos")
		void doblesOConjunto() {
			entrar(club, "felipe");
			rechaza(() -> club.inscribirseEnTorneo(padel.getCodigo()), "dobles");
			rechaza(() -> club.inscribirseEnTorneo(futbol.getCodigo()), "conjunto");
		}

		@Test
		@DisplayName("torneo inexistente o usuario que no es jugador")
		void torneoInexistenteOAdministrador() {
			entrar(club, "felipe");
			rechaza(() -> club.inscribirseEnTorneo("T-99"));
			entrar(club, "admin");
			rechaza(() -> club.inscribirseEnTorneo(tenis.getCodigo()));
			club.cerrarSesion();
			rechaza(() -> club.inscribirseEnTorneo(tenis.getCodigo()), "sin sesion");
		}
	}

	@Nested
	@DisplayName("HU-T07: inscribir una pareja en un torneo de dobles")
	class Pareja {

		@Test
		@DisplayName("pareja valida: ana con la estudiante sara")
		void parejaValida() {
			entrar(club, "ana");
			ParticipanteTorneo p = club.inscribirParejaEnTorneo(padel.getCodigo(), "sara");
			assertEquals("ana/sara", p.getNombre());
			assertTrue(p.getLogins().containsAll(List.of("ana", "sara")));
			assertEquals(7, cuposLibres(padel), "la pareja ocupa un solo cupo");
		}

		@Test
		@DisplayName("companero inexistente o el mismo jugador")
		void companeroInvalido() {
			entrar(club, "ana");
			rechaza(() -> club.inscribirParejaEnTorneo(padel.getCodigo(), "pepito"));
			rechaza(() -> club.inscribirParejaEnTorneo(padel.getCodigo(), "ana"));
			assertTrue(padel.getInscritos().isEmpty());
		}

		@Test
		@DisplayName("companero ya inscrito con otra pareja")
		void companeroYaInscrito() {
			entrar(club, "luis");
			club.inscribirParejaEnTorneo(padel.getCodigo(), "sara");
			entrar(club, "ana");
			rechaza(() -> club.inscribirParejaEnTorneo(padel.getCodigo(), "sara"));
			rechaza(() -> club.inscribirParejaEnTorneo(padel.getCodigo(), "luis"));
			assertEquals(1, padel.getInscritos().size());
		}

		@Test
		@DisplayName("torneo de sencillos")
		void torneoDeSencillos() {
			entrar(club, "felipe");
			rechaza(() -> club.inscribirParejaEnTorneo(tenis.getCodigo(), "sara"));
		}

		@Test
		@DisplayName("empleado de turno el dia del torneo: no se inscribe ninguno de los dos")
		void empleadoDeTurno() {
			entrar(club, "ana");
			rechaza(() -> club.inscribirParejaEnTorneo(padel.getCodigo(), "carlos"),
					"carlos trabaja el sabado");
			assertTrue(padel.getInscritos().isEmpty());
			assertDoesNotThrow(() -> club.inscribirParejaEnTorneo(padel.getCodigo(), "jaime"), "jaime no trabaja el sabado");
		}

		@Test
		@DisplayName("el companero tambien debe poder jugar el nivel del torneo")
		void companeroDeOtroNivel() {
			Torneo tenisDobles = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.DOBLES, 8, DOMINGO);
			entrar(club, "luis");
			rechaza(() -> club.inscribirParejaEnTorneo(tenisDobles.getCodigo(), "ana"),
					"ana es Principiante en tenis");
		}
	}

	@Nested
	@DisplayName("HU-T08: inscribir un equipo en un torneo de conjunto")
	class EquipoEnTorneo {

		@BeforeEach
		void entrenador() {
			entrar(club, "carlos");
		}

		@Test
		@DisplayName("equipo valido")
		void equipoValido() {
			ParticipanteTorneo p = club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Futbol", "Seneca FC");
			assertEquals("Seneca FC", p.getNombre());
			assertEquals(3, cuposLibres(futbol));
		}

		@Test
		@DisplayName("categoria distinta")
		void categoriaDistinta() {
			Torneo sub15 = TorneosDePrueba.deConjunto(club, "Futbol", Categoria.SUB15, 4, DOMINGO);
			entrar(club, "carlos");
			rechaza(() -> club.inscribirEquipoEnTorneo(sub15.getCodigo(), "Futbol", "Seneca FC"));
		}

		@Test
		@DisplayName("equipo incompleto")
		void equipoIncompleto() {
			entrar(club, "admin");
			club.crearEquipo("Futbol", "Reservas", Categoria.MAYORES, 15);
			entrar(club, "carlos");
			rechaza(() -> club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Futbol", "Reservas"));
		}

		@Test
		@DisplayName("deporte distinto, equipo inexistente o torneo individual")
		void equipoQueNoCorresponde() {
			rechaza(() -> club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Baloncesto", "Tigres"));
			rechaza(() -> club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Futbol", "Halcones"));
			rechaza(() -> club.inscribirEquipoEnTorneo(tenis.getCodigo(), "Futbol", "Seneca FC"));
		}

		@Test
		@DisplayName("equipo ya inscrito")
		void equipoYaInscrito() {
			club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Futbol", "Seneca FC");
			rechaza(() -> club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Futbol", "Seneca FC"));
			assertDoesNotThrow(() -> club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Futbol", "Seneca United"));
		}

		@Test
		@DisplayName("solo los entrenadores inscriben equipos")
		void rolSinPermiso() {
			entrar(club, "ana");
			rechaza(() -> club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Futbol", "Seneca FC"));
			entrar(club, "pedro");
			rechaza(() -> club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Futbol", "Seneca FC"),
					"un fisioterapeuta no es entrenador");
		}
	}

	@Nested
	@DisplayName("HU-T10: salirse de un torneo")
	class Salida {

		@Test
		@DisplayName("salida valida: se libera el cupo regular")
		void salidaValida() {
			entrar(club, "felipe");
			club.inscribirseEnTorneo(tenis.getCodigo());
			club.salirseDeTorneo(tenis.getCodigo());
			assertEquals(6, tenis.getCuposRegularesLibres());
			assertTrue(tenis.getInscritos().isEmpty());
			assertDoesNotThrow(() -> club.inscribirseEnTorneo(tenis.getCodigo()), "puede volver a inscribirse");
		}

		@Test
		@DisplayName("libera un cupo preferencial")
		void liberaPreferencial() {
			TorneosDePrueba.inscribir(club, tenis.getCodigo(), SIN_RANKING);
			entrar(club, "valentina");
			assertTrue(club.inscribirseEnTorneo(tenis.getCodigo()).esPreferencial());
			assertEquals(1, tenis.getCuposPreferencialesLibres());
			club.salirseDeTorneo(tenis.getCodigo());
			assertEquals(2, tenis.getCuposPreferencialesLibres());
			assertEquals(0, tenis.getCuposRegularesLibres());
		}

		@Test
		@DisplayName("si sale un integrante, sale la pareja completa")
		void pareja() {
			entrar(club, "ana");
			club.inscribirParejaEnTorneo(padel.getCodigo(), "sara");
			entrar(club, "sara");
			club.salirseDeTorneo(padel.getCodigo());
			assertEquals(8, cuposLibres(padel));
			assertTrue(padel.getInscritos().isEmpty());
			entrar(club, "ana");
			rechaza(() -> club.salirseDeTorneo(padel.getCodigo()), "ana ya no esta inscrita");
		}

		@Test
		@DisplayName("el equipo lo saca su entrenador, no un jugador")
		void equipo() {
			entrar(club, "carlos");
			club.inscribirEquipoEnTorneo(futbol.getCodigo(), "Futbol", "Seneca FC");
			entrar(club, "ana");
			rechaza(() -> club.salirseDeTorneo(futbol.getCodigo()), "ana juega en Seneca FC");
			entrar(club, "carlos");
			club.retirarEquipoDeTorneo(futbol.getCodigo(), "Futbol", "Seneca FC");
			assertEquals(4, cuposLibres(futbol));
			rechaza(() -> club.retirarEquipoDeTorneo(futbol.getCodigo(), "Futbol", "Seneca FC"),
					"ya no esta inscrito");
		}

		@Test
		@DisplayName("jugador no inscrito")
		void noInscrito() {
			entrar(club, "diego");
			rechaza(() -> club.salirseDeTorneo(tenis.getCodigo()));
		}
	}

	@Nested
	@DisplayName("HU-T11: inscribirse en un torneo como empleado")
	class Empleados {

		@Test
		@DisplayName("entrenador sin turno el dia del torneo")
		void sinTurno() {
			Torneo sabado = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, SABADO);
			entrar(club, "jaime");
			assertDoesNotThrow(() -> club.inscribirseEnTorneo(sabado.getCodigo()));
			entrar(club, "carlos");
			rechaza(() -> club.inscribirseEnTorneo(sabado.getCodigo()), "carlos trabaja el sabado");
		}

		@Test
		@DisplayName("en un competitivo no paga tarifa y no recibe el premio en efectivo")
		void competitivoGratis() {
			entrar(club, "pedro");
			ParticipanteTorneo p = club.inscribirseEnTorneo(tenisCompetitivo.getCodigo());
			assertEquals(0, p.getTarifa());
			assertFalse(p.recibePremioEnEfectivo());
		}

		@Test
		@DisplayName("de turno el dia del torneo")
		void deTurno() {
			Torneo martes = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, MARTES);
			entrar(club, "laura");
			rechaza(() -> club.inscribirseEnTorneo(martes.getCodigo()));
			entrar(club, "jaime");
			assertDoesNotThrow(() -> club.inscribirseEnTorneo(martes.getCodigo()), "jaime no trabaja el martes");
		}

		@Test
		@DisplayName("los empleados solo entran a torneos individuales")
		void torneoDeConjunto() {
			entrar(club, "carlos");
			rechaza(() -> club.inscribirseEnTorneo(futbol.getCodigo()));
		}
	}
}
