package pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pruebas.TorneosDePrueba.DOMINGO;
import static pruebas.TorneosDePrueba.entrar;
import static pruebas.TorneosDePrueba.rechaza;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import comercio.VentaCafeteria;
import comercio.VentaTienda;
import deportes.Nivel;
import global.Club;
import instalaciones.Modalidad;
import torneos.BonoDescuento;
import torneos.EstadoTorneo;
import torneos.Torneo;

/**
 * HU-T04: Entregar los premios del torneo. HU-T14: Consultar mis bonos. HU-T15: Usar un bono en una compra.
 */
@DisplayName("T04, T14, T15. Premios y bonos de descuento")
class PremiosYBonosTest {

	private Club club;

	@BeforeEach
	void setUp() {
		club = Utilidades.clubDePrueba();
		TorneosDePrueba.registrar(club, "Sara Martinez", "sara@uniandes.edu.co");
		TorneosDePrueba.registrar(club, "Juan Perez", "juan@gmail.com");
	}

	//Inscribe a los jugadores en orden (los que no tienen ranking primero, para que les alcancen los cupos regulares)
	//y juega el torneo hasta el final con ese campeon (sin entregar premios)
	private Torneo terminado(Torneo torneo, String campeon, String... jugadores) {
		TorneosDePrueba.inscribir(club, torneo.getCodigo(), jugadores);
		TorneosDePrueba.iniciar(club, torneo, DOMINGO);
		Torneo t = TorneosDePrueba.jugarHastaElFinal(club, torneo.getCodigo(), campeon);
		assertEquals(EstadoTorneo.FINALIZADO, t.getEstado());
		assertEquals(campeon, t.getPosiciones().get(0).getNombre().split("/")[0]);
		return t;
	}

	private Torneo recreativoTerminado(String campeon, String... jugadores) {
		return terminado(TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 4, DOMINGO),
				campeon, jugadores);
	}

	//luis gana un recreativo y recibe su bono
	private Torneo luisConBono() {
		Torneo t = recreativoTerminado("luis", "felipe", "daniela", "luis", "valentina");
		entrar(club, "admin");
		club.entregarPremiosTorneo(t.getCodigo());
		return t;
	}

	private List<BonoDescuento> bonosDe(String login) {
		entrar(club, login);
		return club.consultarBonos();
	}

	@Nested
	@DisplayName("HU-T04: entregar los premios")
	class Premios {

		@Test
		@DisplayName("recreativo: el socio campeon queda con un bono del 10% disponible")
		void bonoASocio() {
			Torneo t = recreativoTerminado("luis", "felipe", "daniela", "luis", "valentina");
			entrar(club, "admin");
			List<String> entregados = club.entregarPremiosTorneo(t.getCodigo());
			assertFalse(entregados.isEmpty(), "se muestra a quien se le entrego que");
			assertTrue(t.premiosEntregados());
			List<BonoDescuento> bonos = bonosDe("luis");
			assertEquals(1, bonos.size());
			assertEquals(t.getCodigo(), bonos.get(0).getCodigoTorneo());
			assertEquals(10, bonos.get(0).getPorcentaje());
			assertTrue(bonos.get(0).estaDisponible());
			assertTrue(bonosDe("valentina").isEmpty(), "solo el campeon recibe bono");
		}

		@Test
		@DisplayName("recreativo de dobles: cada integrante de la pareja recibe su bono")
		void bonoEnDobles() {
			Torneo padel = TorneosDePrueba.recreativo(club, "Padel", Nivel.INTERMEDIO, Modalidad.DOBLES, 4, DOMINGO);
			entrar(club, "ana");
			club.inscribirParejaEnTorneo(padel.getCodigo(), "sara");
			entrar(club, "felipe");
			club.inscribirParejaEnTorneo(padel.getCodigo(), "daniela");
			entrar(club, "santiago");
			club.inscribirParejaEnTorneo(padel.getCodigo(), "paula");
			//los regulares ya estan llenos: maria esta en el ranking de padel y toma el cupo preferencial
			entrar(club, "maria");
			club.inscribirParejaEnTorneo(padel.getCodigo(), "natalia");
			TorneosDePrueba.iniciar(club, padel, DOMINGO);
			TorneosDePrueba.jugarHastaElFinal(club, padel.getCodigo(), "ana");
			entrar(club, "admin");
			club.entregarPremiosTorneo(padel.getCodigo());
			assertEquals(1, bonosDe("ana").size());
			assertEquals(1, bonosDe("sara").size(), "sara es estudiante");
			assertTrue(bonosDe("felipe").isEmpty());
		}

		@Test
		@DisplayName("recreativo: el externo campeon no recibe bono")
		void externoCampeon() {
			Torneo t = recreativoTerminado("juan", "juan", "felipe", "daniela", "luis");
			entrar(club, "admin");
			club.entregarPremiosTorneo(t.getCodigo());
			assertTrue(t.premiosEntregados());
			entrar(club, "juan");
			rechaza(() -> club.consultarBonos(), "los externos no tienen bonos");
		}

		@Test
		@DisplayName("competitivo: el premio en efectivo queda a nombre del socio campeon")
		void efectivoASocio() {
			Torneo t = terminado(TorneosDePrueba.competitivo(club, "Tenis", Nivel.AVANZADO, Modalidad.SENCILLOS, 4, DOMINGO,
					150000, 500000), "diego", "felipe", "daniela", "santiago", "diego");
			entrar(club, "admin");
			club.entregarPremiosTorneo(t.getCodigo());
			assertEquals("diego", t.getBeneficiarioPremioEfectivo());
			assertEquals(500000, t.getPremio());
			assertTrue(bonosDe("diego").isEmpty(), "un competitivo no da bono");
		}

		@Test
		@DisplayName("competitivo: si el campeon es empleado el premio en efectivo no se entrega")
		void empleadoCampeon() {
			Torneo t = terminado(TorneosDePrueba.competitivo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 4, DOMINGO,
					30000, 100000), "carlos", "carlos", "felipe", "daniela", "luis");
			entrar(club, "admin");
			club.entregarPremiosTorneo(t.getCodigo());
			assertTrue(t.premiosEntregados());
			assertNull(t.getBeneficiarioPremioEfectivo());
		}

		@Test
		@DisplayName("torneo sin terminar, premios ya entregados y rol sin permiso")
		void rechazos() {
			//los dos se crean antes de que el reloj llegue al domingo
			Torneo enCurso = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 4, DOMINGO);
			Torneo t = recreativoTerminado("luis", "felipe", "daniela", "luis", "valentina");
			TorneosDePrueba.inscribir(club, enCurso.getCodigo(), "santiago", "paula", "sebastian");
			TorneosDePrueba.iniciar(club, enCurso, DOMINGO);
			rechaza(() -> club.entregarPremiosTorneo(enCurso.getCodigo()), "sin terminar");
			assertFalse(enCurso.premiosEntregados());

			entrar(club, "ana");
			rechaza(() -> club.entregarPremiosTorneo(t.getCodigo()), "ana no es administradora");
			entrar(club, "admin");
			club.entregarPremiosTorneo(t.getCodigo());
			rechaza(() -> club.entregarPremiosTorneo(t.getCodigo()), "ya entregados");
			assertEquals(1, bonosDe("luis").size(), "no se entrega un segundo bono");
		}
	}

	@Nested
	@DisplayName("HU-T14: consultar mis bonos")
	class Consulta {

		@Test
		@DisplayName("sin bonos: lista vacia")
		void sinBonos() {
			assertTrue(bonosDe("diego").isEmpty());
			assertTrue(bonosDe("sara").isEmpty(), "estudiante sin bonos");
		}

		@Test
		@DisplayName("externo: no tiene bonos")
		void externo() {
			entrar(club, "juan");
			rechaza(() -> club.consultarBonos());
		}

		@Test
		@DisplayName("un bono usado aparece como usado")
		void bonoUsado() {
			Torneo t = luisConBono();
			entrar(club, "luis");
			club.comprarEnTienda(Utilidades.items("Tubo de pelotas", 2), null, 0, t.getCodigo());
			List<BonoDescuento> bonos = club.consultarBonos();
			assertEquals(1, bonos.size());
			assertFalse(bonos.get(0).estaDisponible());
		}
	}

	@Nested
	@DisplayName("HU-T15: usar un bono en una compra")
	class Uso {

		private Torneo t;

		@BeforeEach
		void bono() {
			t = luisConBono();
			entrar(club, "luis");
		}

		@Test
		@DisplayName("en la tienda: 10% de descuento sobre 50.000 y el bono queda usado")
		void usoEnTienda() {
			VentaTienda v = club.comprarEnTienda(Utilidades.items("Tubo de pelotas", 2), null, 0, t.getCodigo());
			assertEquals(50000, v.getSubtotal());
			assertEquals(5000, v.getDescuento());
			assertEquals(45000, v.getBase());
			assertFalse(club.consultarBonos().get(0).estaDisponible());
		}

		@Test
		@DisplayName("en la cafeteria tambien se aplica el 10%")
		void usoEnCafeteria() {
			VentaCafeteria v = club.comprarEnCafeteria(Utilidades.items("Jugo natural", 2), 0, 0, true, t.getCodigo());
			assertEquals(1400, v.getDescuento());
			assertFalse(club.consultarBonos().get(0).estaDisponible());
		}

		@Test
		@DisplayName("no acumulable con un codigo de descuento ni con puntos")
		void noAcumulable() {
			club.comprarEnTienda(Utilidades.items("Balon de futbol", 1), null, 0);
			int ventas = club.getVentas().size();
			rechaza(
					() -> club.comprarEnTienda(Utilidades.items("Tubo de pelotas", 2), "DESC-CARLOS", 0, t.getCodigo()));
			rechaza(
					() -> club.comprarEnTienda(Utilidades.items("Tubo de pelotas", 2), null, 100, t.getCodigo()));
			rechaza(
					() -> club.comprarEnCafeteria(Utilidades.items("Jugo natural", 1), 100, 0, true, t.getCodigo()));
			assertEquals(ventas, club.getVentas().size(), "no se hace la compra");
			assertTrue(club.consultarBonos().get(0).estaDisponible(), "el bono sigue disponible");
		}

		@Test
		@DisplayName("bono ya usado")
		void bonoYaUsado() {
			club.comprarEnTienda(Utilidades.items("Tubo de pelotas", 2), null, 0, t.getCodigo());
			rechaza(
					() -> club.comprarEnTienda(Utilidades.items("Balon de futbol", 1), null, 0, t.getCodigo()));
		}

		@Test
		@DisplayName("bono ajeno o inexistente")
		void bonoAjeno() {
			entrar(club, "ana");
			rechaza(
					() -> club.comprarEnTienda(Utilidades.items("Tubo de pelotas", 2), null, 0, t.getCodigo()));
			rechaza(
					() -> club.comprarEnTienda(Utilidades.items("Tubo de pelotas", 2), null, 0, "T-99"));
			assertTrue(bonosDe("luis").get(0).estaDisponible(), "el bono de luis no se toca");
		}
	}
}
