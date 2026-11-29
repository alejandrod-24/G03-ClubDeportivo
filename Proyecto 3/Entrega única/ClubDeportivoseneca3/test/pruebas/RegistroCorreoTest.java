package pruebas;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static pruebas.TorneosDePrueba.rechaza;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import global.Club;
import personas.Persona;
import personas.Rol;

/**
 * HU-T05: Registrarse con correo (estudiantes de la universidad y personas externas).
 */
@DisplayName("T05. Registro con correo")
class RegistroCorreoTest {

	private Club club;

	@BeforeEach
	void setUp() {
		club = Utilidades.clubDePrueba();
	}

	@Test
	@DisplayName("correo @uniandes.edu.co -> Estudiante con login jperez")
	void estudiante() {
		Persona p = club.registrarseConCorreo("Juan Perez", "jperez@uniandes.edu.co", "clave");
		assertEquals("jperez", p.getLogin());
		assertEquals(Rol.ESTUDIANTE, p.getRol());
		assertDoesNotThrow(() -> club.iniciarSesion("jperez", "clave"), "puede iniciar sesion con su login");
	}

	@Test
	@DisplayName("otro dominio -> Externo con login sara.m")
	void externo() {
		Persona p = club.registrarseConCorreo("Sara Martinez", "sara.m@gmail.com", "clave");
		assertEquals("sara.m", p.getLogin());
		assertEquals(Rol.EXTERNO, p.getRol());
	}

	@Test
	@DisplayName("login repetido: se le agrega un numero")
	void loginRepetido() {
		club.registrarseConCorreo("Juan Perez", "jperez@uniandes.edu.co", "clave");
		assertEquals("jperez2", club.registrarseConCorreo("Julia Perez", "jperez@gmail.com", "clave").getLogin());
		assertEquals("jperez3", club.registrarseConCorreo("Jose Perez", "jperez@hotmail.com", "clave").getLogin());
		assertEquals("ana2", club.registrarseConCorreo("Ana Externa", "ana@gmail.com", "clave").getLogin(),
				"ana ya es el login de una socia");
	}

	@Test
	@DisplayName("correo sin formato usuario@dominio")
	void correoInvalido() {
		for (String correo : new String[] {"jperez.uniandes.edu.co", "@gmail.com", "jperez@", "jperez@@gmail.com",
				"j perez@gmail.com", "", null}) {
			rechaza(() -> club.registrarseConCorreo("Juan Perez", correo, "clave"),
					"correo " + correo);
		}
	}

	@Test
	@DisplayName("correo ya registrado")
	void correoRepetido() {
		club.registrarseConCorreo("Juan Perez", "jperez@uniandes.edu.co", "clave");
		rechaza(() -> club.registrarseConCorreo("Otro Juan", "jperez@uniandes.edu.co", "otra"));
		rechaza(() -> club.registrarseConCorreo("Otro Juan", "JPEREZ@uniandes.edu.co", "otra"),
				"el correo no distingue mayusculas");
	}

	@Test
	@DisplayName("contrasena o nombre vacios")
	void datosVacios() {
		rechaza(() -> club.registrarseConCorreo("Juan Perez", "jperez@uniandes.edu.co", ""));
		rechaza(() -> club.registrarseConCorreo("Juan Perez", "jperez@uniandes.edu.co", null));
		rechaza(() -> club.registrarseConCorreo(" ", "jperez@uniandes.edu.co", "clave"));
		rechaza(() -> club.iniciarSesion("jperez", "clave"), "no se creo la cuenta");
	}
}
