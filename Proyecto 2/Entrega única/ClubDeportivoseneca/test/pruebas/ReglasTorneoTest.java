package pruebas;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import torneos.Torneo;

/**
 * Pruebas unitarias de las reglas de creacion de un torneo (HU-T01):
 * cupos en potencia de 2, 20% de cupos preferenciales y premio con monto "bonito".
 */
@DisplayName("T. Reglas de los torneos (unitarias)")
class ReglasTorneoTest {

	@Test
	@DisplayName("los cupos deben ser potencia de 2")
	void potenciaDeDos() {
		for (int cupos : new int[] {2, 4, 8, 16, 32, 64}) {
			assertTrue(Torneo.esPotenciaDeDos(cupos), cupos + " es potencia de 2");
		}
		for (int cupos : new int[] {0, -4, 3, 6, 12, 24, 100}) {
			assertFalse(Torneo.esPotenciaDeDos(cupos), cupos + " no es potencia de 2");
		}
	}

	@Test
	@DisplayName("el 20% de los cupos, redondeado hacia arriba, es preferencial")
	void cuposPreferenciales() {
		assertEquals(1, Torneo.calcularCuposPreferenciales(4));
		assertEquals(2, Torneo.calcularCuposPreferenciales(8));
		assertEquals(4, Torneo.calcularCuposPreferenciales(16));
		assertEquals(7, Torneo.calcularCuposPreferenciales(32));
		assertEquals(13, Torneo.calcularCuposPreferenciales(64));
	}

	@Test
	@DisplayName("premio valido: primer digito y ceros, o primer digito, un 5 y ceros")
	void premiosValidos() {
		for (long premio : new long[] {5, 15, 90, 300, 2500, 50000, 75000, 100000, 500000, 900000, 1000000, 1500000,
				2000000, 35000000}) {
			assertTrue(Torneo.esPremioValido(premio), premio + " es un premio valido");
		}
	}

	@Test
	@DisplayName("premio invalido: otros digitos, 6 digitos con 5 o monto no positivo")
	void premiosInvalidos() {
		for (long premio : new long[] {0, -500000, 12, 1250000, 120000, 150000, 550000, 255000, 1550000, 10500}) {
			assertFalse(Torneo.esPremioValido(premio), premio + " no es un premio valido");
		}
	}
}
