package pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pruebas.TorneosDePrueba.BONO;
import static pruebas.TorneosDePrueba.DOMINGO;
import static pruebas.TorneosDePrueba.rechaza;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import deportes.Categoria;
import deportes.Nivel;
import global.Club;
import instalaciones.Modalidad;
import torneos.EstadoTorneo;
import torneos.TipoTorneo;
import torneos.Torneo;

/**
 * HU-T01: Crear torneo (administrador).
 */
@DisplayName("T01. Crear torneo")
class CrearTorneoTest {

	private static final TipoTorneo REC = TipoTorneo.RECREATIVO;
	private static final TipoTorneo COMP = TipoTorneo.COMPETITIVO;

	private Club club;

	@BeforeEach
	void setUp() {
		club = Utilidades.clubDePrueba();
		club.iniciarSesion("admin", "admin123");
	}

	//Torneo competitivo de tenis intermedio en sencillos
	private Torneo competitivo(int cupos, long tarifa, long premio) {
		return club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS, cupos, DOMINGO, COMP, 0, tarifa, premio);
	}

	private String mensaje(RuntimeException e) {
		return e.getMessage() == null ? "" : e.getMessage().toLowerCase();
	}

	@Test
	@DisplayName("recreativo valido: Tenis Intermedio, 8 cupos -> 2 preferenciales y 6 regulares")
	void recreativoValido() {
		Torneo t = club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, DOMINGO, REC, BONO, 0, 0);
		assertNotNull(t.getCodigo());
		assertEquals(EstadoTorneo.INSCRIPCIONES_ABIERTAS, t.getEstado());
		assertEquals(TipoTorneo.RECREATIVO, t.getTipo());
		assertEquals(8, t.getCupos());
		assertEquals(2, t.getCuposPreferenciales());
		assertEquals(6, t.getCuposRegulares());
		assertEquals(8, TorneosDePrueba.cuposLibres(t));
		assertTrue(t.getInscritos().isEmpty());
	}

	@Test
	@DisplayName("competitivo valido: Futbol Sub-15, 16 cupos, tarifa 50.000 y premio 500.000 -> 4 y 12")
	void competitivoValido() {
		Torneo t = club.crearTorneo("Futbol", Categoria.SUB15, null, null, 16, DOMINGO, COMP, 0, 50000, 500000);
		assertEquals(EstadoTorneo.INSCRIPCIONES_ABIERTAS, t.getEstado());
		assertEquals(4, t.getCuposPreferenciales());
		assertEquals(12, t.getCuposRegulares());
	}

	@Test
	@DisplayName("puede haber varios torneos simultaneos, cada uno con su codigo")
	void variosTorneos() {
		Torneo a = club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, DOMINGO, REC, BONO, 0, 0);
		Torneo b = club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, DOMINGO, REC, BONO, 0, 0);
		Torneo c = club.crearTorneo("Padel", null, Nivel.AVANZADO, Modalidad.DOBLES, 4, DOMINGO, REC, BONO, 0, 0);
		assertNotEquals(a.getCodigo(), b.getCodigo());
		assertNotEquals(b.getCodigo(), c.getCodigo());
		assertEquals(3, club.consultarTorneos(null).size());
	}

	@Test
	@DisplayName("el premio puede ser igual a lo maximo que se recauda (cupos x tarifa)")
	void premioIgualAlTope() {
		Torneo t = competitivo(8, 25000, 200000);
		assertEquals(TipoTorneo.COMPETITIVO, t.getTipo());
	}

	@Test
	@DisplayName("cupos que no son potencia de 2")
	void cuposNoPotenciaDeDos() {
		rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS,
				6, DOMINGO, REC, BONO, 0, 0));
		rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS,
				0, DOMINGO, REC, BONO, 0, 0), "cero cupos");
		assertTrue(club.consultarTorneos(null).isEmpty(), "no se crea el torneo");
	}

	@Test
	@DisplayName("premio que no es bonito: 1.250.000")
	void premioNoBonito() {
		rechaza(() -> competitivo(32, 50000, 1250000));
	}

	@Test
	@DisplayName("premio de 6 digitos con 5: 150.000")
	void premioSeisDigitosConCinco() {
		rechaza(() -> competitivo(16, 20000, 150000));
	}

	@Test
	@DisplayName("premio por encima del tope: 8 x 30.000 = 240.000 < 500.000")
	void premioSobreElTope() {
		rechaza(() -> competitivo(8, 30000, 500000));
	}

	@Test
	@DisplayName("recreativo con tarifa")
	void recreativoConTarifa() {
		rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS,
				8, DOMINGO, REC, BONO, 20000, 0));
	}

	@Test
	@DisplayName("recreativo sin bono valido")
	void recreativoSinBono() {
		rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS,
				8, DOMINGO, REC, 0, 0, 0), "bono de 0%");
		rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS,
				8, DOMINGO, REC, 120, 0, 0), "bono de mas del 100%");
	}

	@Test
	@DisplayName("competitivo sin tarifa o sin premio: el mensaje dice cual falta")
	void competitivoSinTarifaOPremio() {
		RuntimeException sinTarifa = rechaza(() -> competitivo(8, 0, 200000));
		assertTrue(mensaje(sinTarifa).contains("tarifa"), "el mensaje menciona la tarifa: " + sinTarifa.getMessage());
		RuntimeException sinPremio = rechaza(() -> competitivo(8, 30000, 0));
		assertTrue(mensaje(sinPremio).contains("premio"), "el mensaje menciona el premio: " + sinPremio.getMessage());
		rechaza(() -> competitivo(8, -30000, 200000), "tarifa negativa");
	}

	@Test
	@DisplayName("dobles en un deporte de conjunto")
	void doblesEnConjunto() {
		rechaza(() -> club.crearTorneo("Baloncesto", Categoria.MAYORES, null, Modalidad.DOBLES,
				8, DOMINGO, REC, BONO, 0, 0));
	}

	@Test
	@DisplayName("modalidad que el deporte no tiene: Padel solo se juega en dobles")
	void modalidadQueElDeporteNoTiene() {
		rechaza(() -> club.crearTorneo("Padel", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS,
				8, DOMINGO, REC, BONO, 0, 0));
		rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, null,
				8, DOMINGO, REC, BONO, 0, 0), "deporte individual sin modalidad");
	}

	@Test
	@DisplayName("deporte que no existe en el club")
	void deporteInexistente() {
		rechaza(() -> club.crearTorneo("Rugby", Categoria.MAYORES, null, null,
				8, DOMINGO, REC, BONO, 0, 0));
	}

	@Test
	@DisplayName("categoria o nivel que no corresponde al tipo de deporte")
	void categoriaQueNoCorresponde() {
		rechaza(() -> club.crearTorneo("Tenis", Categoria.SUB15, null, Modalidad.SENCILLOS,
				8, DOMINGO, REC, BONO, 0, 0), "deporte individual con categoria");
		rechaza(() -> club.crearTorneo("Futbol", null, Nivel.INTERMEDIO, null,
				8, DOMINGO, REC, BONO, 0, 0), "deporte de conjunto con nivel");
		rechaza(() -> club.crearTorneo("Futbol", null, null, null,
				8, DOMINGO, REC, BONO, 0, 0), "sin categoria");
	}

	@Test
	@DisplayName("fecha del torneo en el pasado o sin fecha")
	void fechaNoFutura() {
		rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS,
				8, Utilidades.FECHA_INICIAL.minusDays(1), REC, BONO, 0, 0));
		rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS,
				8, null, REC, BONO, 0, 0));
	}

	@Test
	@DisplayName("solo el administrador puede crear torneos")
	void rolSinPermiso() {
		for (String login : new String[] {"ana", "carlos", "pedro"}) {
			TorneosDePrueba.entrar(club, login);
			rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO,
					Modalidad.SENCILLOS, 8, DOMINGO, REC, BONO, 0, 0), login + " no es administrador");
		}
		club.cerrarSesion();
		rechaza(() -> club.crearTorneo("Tenis", null, Nivel.INTERMEDIO, Modalidad.SENCILLOS,
				8, DOMINGO, REC, BONO, 0, 0), "sin sesion");
	}
}
