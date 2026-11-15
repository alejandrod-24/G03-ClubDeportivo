package consola;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import global.Club;
import global.Reloj;
import persistencia.Persistencia;
import personas.Persona;
import torneos.BonoDescuento;
import torneos.EstadoTorneo;
import torneos.ParticipanteTorneo;
import torneos.Torneo;

/**
 * Esqueleto comun de las tres consolas (administrador, empleados y jugadores).
 *
 * Como funciona:
 * 1. Al iniciar carga el estado desde la carpeta datos/ (o crea el club de ejemplo si no hay datos).
 * 2. El usuario inicia sesion. Solo entran los usuarios que acepta cada consola (puedeEntrar).
 * 3. Cada consola arma su menu registrando opciones con seccion() y opcion(); los numeros se asignan solos.
 * 4. Si el sistema rechaza una accion se muestra el motivo. El estado se guarda despues de cada accion y al salir.
 *
 * Para agregar una funcionalidad basta con registrar una opcion nueva en armarMenu de la consola que corresponda.
 */
public abstract class ConsolaBase {

	protected final Entrada entrada;
	protected final Club club;
	private final Persistencia persistencia;
	private final List<OpcionMenu> opciones;
	private String seccionActual;

	//Constructor
	protected ConsolaBase() {
		this.entrada = new Entrada(new Scanner(System.in));
		this.persistencia = new Persistencia();
		this.club = persistencia.cargarOCrear();
		this.opciones = new ArrayList<>();
	}

	// ============================================================
	// Lo que define cada consola
	// ============================================================

	protected abstract String getNombre();

	//Usuarios que pueden usar esta consola
	protected abstract boolean puedeEntrar(Persona usuario);

	protected abstract String getUsuariosDeEjemplo();

	//Registra las opciones del menu del usuario que inicio sesion
	protected abstract void armarMenu(Persona usuario);

	//Opciones del menu de inicio (antes de iniciar sesion). Las subclases pueden agregar mas.
	protected void armarInicio() {
		seccion("Inicio");
		opcion("Iniciar sesion", this::iniciarSesion);
		opcion("Cambiar la fecha y hora (simulacion)", this::cambiarReloj);
	}

	// ============================================================
	// Ciclo principal
	// ============================================================

	public void ejecutar() {
		titulo("CLUB DEPORTIVO SENECA - " + getNombre());
		System.out.println(persistencia.existenDatos() ? "Estado cargado desde datos/."
				: "Club de ejemplo creado (aun no hay datos guardados).");
		System.out.println("Usuarios de ejemplo: " + getUsuariosDeEjemplo());
		try {
			boolean seguir = true;
			while (seguir) {
				Persona usuario = club.getUsuarioActual();
				if (usuario == null) {
					seguir = mostrarMenu("Inicio", false);
				} else {
					mostrarMenu(getNombre() + " - " + usuario.getNombre() + " (" + usuario.getRol() + ")", true);
				}
			}
		} catch (Entrada.FinDeEntrada e) {
			System.out.println();
		}
		guardar();
		System.out.println("Estado guardado en datos/. Hasta pronto.");
	}

	//Muestra el menu, ejecuta la opcion elegida y devuelve false si el usuario quiere salir
	private boolean mostrarMenu(String encabezado, boolean conSesion) {
		opciones.clear();
		seccionActual = null;
		if (conSesion) {
			armarMenu(club.getUsuarioActual());
			opcionesGenerales();
		} else {
			armarInicio();
		}
		titulo(encabezado + "  (" + mostrarAhora() + ")");
		String seccion = null;
		for (int i = 0; i < opciones.size(); i++) {
			OpcionMenu o = opciones.get(i);
			if (!o.getSeccion().equals(seccion)) {
				seccion = o.getSeccion();
				System.out.println(" -- " + seccion);
			}
			System.out.printf(" %2d. %s%n", i + 1, o.getTexto());
		}
		System.out.println("  0. " + (conSesion ? "Cerrar sesion" : "Guardar y salir"));
		int elegida = entrada.leerOpcion();
		if (elegida == 0) {
			if (!conSesion) {
				return false;
			}
			club.cerrarSesion();
			guardar();
			System.out.println("Sesion cerrada.");
		} else if (elegida >= 1 && elegida <= opciones.size()) {
			opciones.get(elegida - 1).getAccion().run();
		} else {
			System.out.println("Opcion invalida");
		}
		return true;
	}

	protected void seccion(String nombre) {
		seccionActual = nombre;
	}

	//La accion se ejecuta con manejo de errores: si el Club la rechaza se muestra el motivo
	protected void opcion(String texto, Runnable accion) {
		opciones.add(new OpcionMenu(seccionActual, texto, () -> ejecutarAccion(accion)));
	}

	private void ejecutarAccion(Runnable accion) {
		try {
			accion.run();
			System.out.println("[OK]");
		} catch (Entrada.FinDeEntrada e) {
			throw e;
		} catch (RuntimeException e) {
			System.out.println("[RECHAZADO] " + e.getMessage());
		}
		guardar();
	}

	private void guardar() {
		try {
			persistencia.salvar(club);
		} catch (RuntimeException e) {
			System.out.println("No se pudo guardar el estado: " + e.getMessage());
		}
	}

	private void iniciarSesion() {
		Persona p = club.iniciarSesion(entrada.texto("Login"), entrada.texto("Password"));
		if (!puedeEntrar(p)) {
			club.cerrarSesion();
			throw new IllegalStateException(p.getLogin() + " (" + p.getRol() + ") no usa la " + getNombre()
					+ ": abra la consola que corresponde a su rol");
		}
		System.out.println("Bienvenido(a), " + p.getNombre() + " (" + p.getRol() + ")");
	}

	// ============================================================
	// Opciones generales (cualquier usuario autenticado)
	// ============================================================

	private void opcionesGenerales() {
		seccion("Torneos");
		opcion("Ver torneos y su estado", this::verTorneos);
		opcion("Ver el historial de un torneo", () -> System.out.println(club.consultarHistorialTorneo(entrada.texto("Codigo del torneo (ej. T-1)"))));
		seccion("General");
		opcion("Consultar equipos", () -> mostrar(club.consultarEquipos(entrada.textoONulo("Deporte"), null)));
		opcion("Consultar el calendario de un equipo", () -> mostrar(club.consultarCalendarioEquipo(entrada.texto("Deporte"),
				entrada.texto("Equipo"))));
		opcion("Consultar una competencia", () -> {
			mostrar(club.getCompetencias());
			System.out.println(club.consultarCompetencia(entrada.texto("Competencia"), entrada.entero("Temporada")).generarResumen());
		});
		opcion("Ver catalogos de tienda y cafeteria", () -> {
			System.out.println("Tienda:");
			mostrar(club.consultarCatalogoTienda());
			System.out.println("Cafeteria:");
			mostrar(club.consultarCatalogoCafeteria());
		});
		opcion("Cambiar mi contrasena", () -> club.cambiarPassword(entrada.texto("Password actual"), entrada.texto("Nueva password")));
		opcion("Cambiar la fecha y hora (simulacion)", this::cambiarReloj);
	}

	private void verTorneos() {
		EstadoTorneo filtro = entrada.opcion("Filtrar por estado", EstadoTorneo.class, true);
		List<Torneo> torneos = club.consultarTorneos(filtro);
		if (torneos.isEmpty()) {
			System.out.println("No hay torneos" + (filtro == null ? "" : " en estado " + filtro));
		}
		mostrar(torneos);
	}

	// ============================================================
	// Acciones que comparten varias consolas
	// ============================================================

	protected void inscribirseEnTorneo() {
		mostrar(club.consultarTorneos(EstadoTorneo.INSCRIPCIONES_ABIERTAS));
		mostrarInscripcion(club.inscribirseEnTorneo(entrada.texto("Codigo del torneo")));
	}

	protected void inscribirParejaEnTorneo() {
		mostrar(club.consultarTorneos(EstadoTorneo.INSCRIPCIONES_ABIERTAS));
		mostrarInscripcion(club.inscribirParejaEnTorneo(entrada.texto("Codigo del torneo"), entrada.texto("Login del companero")));
	}

	protected void mostrarInscripcion(ParticipanteTorneo p) {
		System.out.println("Inscrito: " + p);
		if (p.getTarifa() > 0) {
			System.out.println("Tarifa de inscripcion a pagar: $" + p.getTarifa() + " (el pago lo maneja un tercero)");
		}
		if (!p.recibePremioEnEfectivo()) {
			System.out.println("Aviso: los empleados no pagan tarifa y no reciben el premio en efectivo");
		}
	}

	protected void salirseDeTorneo() {
		club.salirseDeTorneo(entrada.texto("Codigo del torneo"));
		System.out.println("Inscripcion eliminada; el cupo quedo libre");
	}

	protected void verMisBonos() {
		List<BonoDescuento> bonos = club.consultarBonos();
		if (bonos.isEmpty()) {
			System.out.println("No tiene bonos de descuento");
		}
		mostrar(bonos);
	}

	//permiteCodigo: los socios pueden usar el codigo de un empleado
	protected void comprarEnTienda(boolean permiteCodigo) {
		mostrar(club.consultarCatalogoTienda());
		Map<String, Integer> articulos = entrada.productos();
		String bono = leerBono();
		String codigo = null;
		int puntos = 0;
		if (bono == null) {
			codigo = permiteCodigo ? entrada.textoONulo("Codigo de descuento de un empleado") : null;
			puntos = entrada.entero("Puntos a redimir", 0);
		}
		System.out.println(club.comprarEnTienda(articulos, codigo, puntos, bono).generarDesglose());
	}

	protected void comprarEnCafeteria() {
		mostrar(club.consultarCatalogoCafeteria());
		Map<String, Integer> productos = entrada.productos();
		List<String> alergenos = club.consultarAlergenos(productos);
		boolean acepta = true;
		if (!alergenos.isEmpty()) {
			System.out.println("Atencion, alergenos:");
			mostrar(alergenos);
			acepta = entrada.siNo("Confirma que conoce los alergenos");
		}
		int propina = entrada.entero("Porcentaje de propina", 10);
		String bono = leerBono();
		int puntos = bono == null ? entrada.entero("Puntos a redimir", 0) : 0;
		System.out.println(club.comprarEnCafeteria(productos, puntos, propina, acepta, bono).generarDesglose());
	}

	//Si tiene bonos disponibles pregunta si quiere usar uno (no es acumulable con otros descuentos)
	private String leerBono() {
		List<BonoDescuento> disponibles = new ArrayList<>();
		try {
			for (BonoDescuento b : club.consultarBonos()) {
				if (b.estaDisponible()) {
					disponibles.add(b);
				}
			}
		} catch (IllegalStateException e) {
			return null;
		}
		if (disponibles.isEmpty()) {
			return null;
		}
		mostrar(disponibles);
		return entrada.textoONulo("Codigo del torneo del bono a usar (no es acumulable con codigos ni puntos)");
	}

	protected void cambiarReloj() {
		System.out.println("Ahora (simulado): " + mostrarAhora());
		System.out.println(" 1. Avanzar dias   2. Avanzar horas   3. Fijar fecha y hora   4. Volver a la hora real");
		switch (entrada.leerOpcion()) {
		case 1: Reloj.avanzarDias(entrada.entero("Dias")); break;
		case 2: Reloj.avanzarHoras(entrada.entero("Horas")); break;
		case 3: Reloj.fijar(entrada.fechaHora()); break;
		case 4: Reloj.restablecer(); break;
		default: System.out.println("Opcion invalida");
		}
		System.out.println("Ahora (simulado): " + mostrarAhora());
	}

	// ============================================================
	// Presentacion
	// ============================================================

	protected static String mostrarAhora() {
		LocalDateTime ahora = Reloj.ahora();
		return ahora.toLocalDate() + " " + ahora.toLocalTime() + " " + ahora.getDayOfWeek();
	}

	protected static void titulo(String texto) {
		System.out.println();
		System.out.println("==============================================");
		System.out.println(" " + texto);
		System.out.println("==============================================");
	}

	protected static void mostrar(List<?> elementos) {
		if (elementos.isEmpty()) {
			System.out.println("  (vacio)");
		}
		for (Object e : elementos) {
			System.out.println("  - " + e);
		}
	}
}
