package pruebas;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static pruebas.TorneosDePrueba.DOMINGO;
import static pruebas.TorneosDePrueba.MARCADOR;
import static pruebas.TorneosDePrueba.entrar;
import static pruebas.TorneosDePrueba.rechaza;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import deportes.Nivel;
import global.Club;
import instalaciones.Modalidad;
import torneos.BonoDescuento;
import torneos.EstadoTorneo;
import torneos.Torneo;

/**
 * HU-T12: Consultar los torneos y su estado. HU-T13: Consultar el historial de un torneo.
 * Ademas, los torneos, inscripciones, encuentros, bonos y cuentas nuevas sobreviven a guardar y cargar.
 */
@DisplayName("T12-T13. Consulta de torneos e historial")
class ConsultaTorneosTest {

	private Club club;
	private Torneo finalizado;
	private Torneo enCurso;
	private Torneo abierto;

	@BeforeEach
	void setUp() {
		club = Utilidades.clubDePrueba();
		TorneosDePrueba.registrar(club, "Sara Martinez", "sara@uniandes.edu.co");
		TorneosDePrueba.registrar(club, "Juan Perez", "juan@gmail.com");
		//Se crean los tres antes de mover el reloj al domingo
		finalizado = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 4, DOMINGO);
		enCurso = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 4, DOMINGO);
		abierto = TorneosDePrueba.recreativo(club, "Tenis", Nivel.INTERMEDIO, Modalidad.SENCILLOS, 8, DOMINGO.plusDays(7));
		TorneosDePrueba.inscribir(club, abierto.getCodigo(), "natalia", "sara");

		//Finalizado: luis campeon y premios entregados
		TorneosDePrueba.inscribir(club, finalizado.getCodigo(), "felipe", "daniela", "luis", "valentina");
		TorneosDePrueba.iniciar(club, finalizado, DOMINGO);
		TorneosDePrueba.jugarHastaElFinal(club, finalizado.getCodigo(), "luis");
		club.entregarPremiosTorneo(finalizado.getCodigo());

		//En curso: 4 sin ranking, solo se juega la semifinal 1
		TorneosDePrueba.inscribir(club, enCurso.getCodigo(), "santiago", "paula", "sebastian", "juan");
		TorneosDePrueba.iniciar(club, enCurso, DOMINGO);
		club.registrarResultadoTorneo(enCurso.getCodigo(), "Semifinal 1", "santiago", MARCADOR);
	}

	private List<String> codigos(List<Torneo> torneos) {
		List<String> codigos = new ArrayList<>();
		for (Torneo t : torneos) {
			codigos.add(t.getCodigo());
		}
		return codigos;
	}

	@Test
	@DisplayName("HU-T12: todos los torneos con su estado")
	void todosLosTorneos() {
		entrar(club, "ana");
		List<Torneo> torneos = club.consultarTorneos(null);
		assertEquals(List.of(finalizado.getCodigo(), enCurso.getCodigo(), abierto.getCodigo()), codigos(torneos));
		assertEquals(EstadoTorneo.FINALIZADO, torneos.get(0).getEstado());
		assertEquals(EstadoTorneo.EN_CURSO, torneos.get(1).getEstado());
		assertEquals(EstadoTorneo.INSCRIPCIONES_ABIERTAS, torneos.get(2).getEstado());
		assertEquals(2, torneos.get(2).getInscritos().size(), "cupos ocupados");
	}

	@Test
	@DisplayName("HU-T12: filtro por estado")
	void filtro() {
		entrar(club, "ana");
		assertEquals(List.of(finalizado.getCodigo()), codigos(club.consultarTorneos(EstadoTorneo.FINALIZADO)));
		assertEquals(List.of(enCurso.getCodigo()), codigos(club.consultarTorneos(EstadoTorneo.EN_CURSO)));
		assertEquals(List.of(abierto.getCodigo()), codigos(club.consultarTorneos(EstadoTorneo.INSCRIPCIONES_ABIERTAS)));
	}

	@Test
	@DisplayName("HU-T12: sin torneos con ese filtro")
	void sinResultados() {
		Club vacio = Utilidades.clubDePrueba();
		entrar(vacio, "ana");
		assertTrue(vacio.consultarTorneos(EstadoTorneo.INSCRIPCIONES_ABIERTAS).isEmpty());
		assertTrue(vacio.consultarTorneos(null).isEmpty());
	}

	@Test
	@DisplayName("HU-T12: cualquier usuario autenticado consulta, sin sesion no")
	void quienConsulta() {
		for (String login : new String[] {"juan", "sara", "carlos", "pedro", "admin"}) {
			entrar(club, login);
			assertEquals(3, club.consultarTorneos(null).size(), login);
		}
		club.cerrarSesion();
		rechaza(() -> club.consultarTorneos(null));
	}

	@Test
	@DisplayName("HU-T13: historial de un torneo finalizado")
	void historialFinalizado() {
		entrar(club, "ana");
		String historial = club.consultarHistorialTorneo(finalizado.getCodigo());
		for (String texto : new String[] {"felipe", "daniela", "luis", "valentina", "Final", "Tercer puesto", MARCADOR}) {
			assertTrue(historial.contains(texto), "el historial incluye " + texto);
		}
		assertTrue(historial.toLowerCase().contains("bono"), "incluye el premio entregado");
	}

	@Test
	@DisplayName("HU-T13: historial de un torneo en curso con encuentros jugados y pendientes")
	void historialEnCurso() {
		entrar(club, "juan");
		String historial = club.consultarHistorialTorneo(enCurso.getCodigo());
		for (String texto : new String[] {"Semifinal 1", "Semifinal 2", "Final", "santiago", MARCADOR}) {
			assertTrue(historial.contains(texto), "el historial incluye " + texto);
		}
	}

	@Test
	@DisplayName("HU-T13: historial de un torneo con inscripciones abiertas")
	void historialAbierto() {
		entrar(club, "ana");
		String historial = club.consultarHistorialTorneo(abierto.getCodigo());
		assertTrue(historial.contains("natalia"));
		assertTrue(historial.contains("sara"));
	}

	@Test
	@DisplayName("HU-T13: codigo inexistente")
	void codigoInexistente() {
		entrar(club, "ana");
		rechaza(() -> club.consultarHistorialTorneo("T-99"));
	}

	@Test
	@DisplayName("persistencia: torneos, encuentros, bonos y cuentas nuevas sobreviven a guardar y cargar")
	void persistencia(@TempDir Path carpeta) {
		Club recargado = Utilidades.guardarYRecargar(club, carpeta);
		entrar(club, "admin");
		entrar(recargado, "admin");
		assertEquals(codigos(club.consultarTorneos(null)), codigos(recargado.consultarTorneos(null)));
		for (Torneo t : List.of(finalizado, enCurso, abierto)) {
			assertEquals(club.consultarHistorialTorneo(t.getCodigo()), recargado.consultarHistorialTorneo(t.getCodigo()),
					"historial de " + t.getCodigo());
			assertEquals(t.getEstado(), recargado.consultarTorneo(t.getCodigo()).getEstado());
		}
		assertEquals(TorneosDePrueba.cuposLibres(abierto),
				TorneosDePrueba.cuposLibres(recargado.consultarTorneo(abierto.getCodigo())));

		assertDoesNotThrow(() -> entrar(recargado, "sara"), "la estudiante registrada puede iniciar sesion");
		entrar(recargado, "luis");
		List<BonoDescuento> bonos = recargado.consultarBonos();
		assertEquals(1, bonos.size());
		assertEquals(finalizado.getCodigo(), bonos.get(0).getCodigoTorneo());
		assertTrue(bonos.get(0).estaDisponible());

		entrar(recargado, "admin");
		assertDoesNotThrow(() -> recargado.registrarResultadoTorneo(enCurso.getCodigo(), "Semifinal 2", "paula", MARCADOR),
				"el torneo en curso se puede seguir jugando");
		rechaza(() -> recargado.entregarPremiosTorneo(finalizado.getCodigo()),
				"los premios entregados se recuerdan");
	}
}
