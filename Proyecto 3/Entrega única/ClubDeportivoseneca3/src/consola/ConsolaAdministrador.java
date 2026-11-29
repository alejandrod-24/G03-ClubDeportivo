package consola;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import administracion.TipoPeriodo;
import deportes.Categoria;
import deportes.DeporteIndividual;
import deportes.Nivel;
import instalaciones.Modalidad;
import personas.Administrador;
import personas.Persona;
import torneos.EstadoTorneo;
import torneos.Encuentro;
import torneos.TipoTorneo;
import torneos.Torneo;

/**
 * Consola del administrador del club.
 * Ejecutar desde la carpeta del proyecto:  java -cp bin consola.ConsolaAdministrador
 */
public class ConsolaAdministrador extends ConsolaBase {

	public static void main(String[] args) {
		new ConsolaAdministrador().ejecutar();
	}

	@Override
	protected String getNombre() {
		return "Consola del administrador";
	}

	@Override
	protected boolean puedeEntrar(Persona usuario) {
		return usuario instanceof Administrador;
	}

	@Override
	protected String getUsuariosDeEjemplo() {
		return "admin/admin123";
	}

	@Override
	protected void armarMenu(Persona usuario) {
		seccion("Torneos internos");
		opcion("Crear torneo", this::crearTorneo);
		opcion("Iniciar torneo y generar llaves", () -> {
			mostrar(club.consultarTorneos(EstadoTorneo.INSCRIPCIONES_ABIERTAS));
			System.out.println(club.iniciarTorneo(entrada.texto("Codigo del torneo")).generarHistorial());
		});
		opcion("Registrar resultado de un encuentro", this::registrarResultado);
		opcion("Entregar los premios de un torneo", () -> {
			mostrar(club.consultarTorneos(EstadoTorneo.FINALIZADO));
			mostrar(club.entregarPremiosTorneo(entrada.texto("Codigo del torneo")));
		});

		seccion("Personas");
		opcion("Ver todas las personas", () -> mostrar(new ArrayList<>(club.getPersonas())));
		opcion("Crear socio", () -> System.out.println("Creado: " + club.crearSocio(entrada.texto("Nombre"),
				entrada.texto("Login"), entrada.texto("Password"), entrada.fecha("Fecha de nacimiento"))));
		opcion("Crear entrenador", () -> System.out.println("Creado: " + club.crearEntrenador(entrada.texto("Nombre"),
				entrada.texto("Login"), entrada.texto("Password"))));
		opcion("Crear fisioterapeuta", () -> System.out.println("Creado: " + club.crearFisioterapeuta(entrada.texto("Nombre"),
				entrada.texto("Login"), entrada.texto("Password"))));
		opcion("Dar de baja a una persona", () -> club.darDeBajaPersona(entrada.texto("Login")));
		opcion("Restablecer contrasena", () -> club.restablecerPassword(entrada.texto("Login"), entrada.texto("Nueva password")));

		seccion("Deportes e instalaciones");
		opcion("Crear equipo", () -> System.out.println("Creado: " + club.crearEquipo(entrada.texto("Deporte"),
				entrada.texto("Nombre"), entrada.opcion("Categoria", Categoria.class), entrada.entero("Cupo maximo"))));
		opcion("Dar de baja un equipo", () -> club.darDeBajaEquipo(entrada.texto("Deporte"), entrada.texto("Equipo")));
		opcion("Crear instalacion", this::crearInstalacion);
		opcion("Editar instalacion", () -> club.editarInstalacion(entrada.texto("Codigo"), entrada.texto("Nuevo nombre"),
				entrada.entero("Nueva capacidad")));
		opcion("Desactivar instalacion", () -> club.desactivarInstalacion(entrada.texto("Codigo")));
		opcion("Crear competencia", this::crearCompetencia);
		opcion("Finalizar competencia", () -> club.finalizarCompetencia(entrada.texto("Competencia"), entrada.entero("Temporada")));

		seccion("Catalogo e inventario");
		opcion("Crear articulo de la tienda", () -> System.out.println("Creado: " + club.crearArticulo(entrada.texto("Nombre"),
				entrada.texto("Categoria"), entrada.monto("Precio"))));
		opcion("Crear producto de la cafeteria", () -> System.out.println("Creado: " + club.crearProductoCafeteria(
				entrada.texto("Nombre"), entrada.monto("Precio"), entrada.siNo("Es bebida caliente"),
				entrada.lista("Alergenos (vacio si no tiene)"))));
		opcion("Cambiar precio de un producto", () -> club.cambiarPrecioProducto(entrada.texto("Producto"), entrada.monto("Nuevo precio")));
		opcion("Desactivar producto", () -> club.desactivarProducto(entrada.texto("Producto")));
		opcion("Reabastecer la tienda", () -> club.reabastecerTienda(entrada.texto("Articulo"), entrada.entero("Cantidad")));
		opcion("Mover articulos entre ubicaciones", () -> club.moverArticulo(entrada.texto("Articulo"),
				entrada.texto("Origen (ej. Bodega)"), entrada.texto("Destino (ej. Tienda)"), entrada.entero("Cantidad")));
		opcion("Consultar inventario", () -> mostrar(club.consultarInventario()));
		opcion("Ver y resolver sugerencias", () -> {
			mostrar(club.getSugerencias());
			String id = entrada.textoONulo("Id de la sugerencia a resolver");
			if (id != null) {
				if (entrada.siNo("Aprobar (s) o rechazar (n)")) {
					System.out.println("Agregado al catalogo: " + club.aprobarSugerencia(id));
				} else {
					club.rechazarSugerencia(id);
				}
			}
		});

		seccion("Turnos");
		opcion("Ver todos los turnos", () -> mostrar(club.getTurnos()));
		opcion("Asignar turno", () -> System.out.println("Asignado: " + club.asignarTurno(entrada.texto("Login del empleado"),
				entrada.opcion("Dia", DayOfWeek.class), entrada.hora("Hora de inicio"), entrada.hora("Hora de fin"))));
		opcion("Ver y resolver solicitudes de cambio de turno", () -> {
			mostrar(club.getSolicitudes());
			String id = entrada.textoONulo("Id de la solicitud a resolver");
			if (id != null) {
				if (entrada.siNo("Aprobar (s) o rechazar (n)")) {
					club.aprobarSolicitudCambioTurno(id);
				} else {
					club.rechazarSolicitudCambioTurno(id);
				}
			}
		});

		seccion("Historiales y reportes");
		opcion("Historial de reservas", () -> mostrar(club.historialReservas(entrada.textoONulo("Deporte"),
				entrada.fechaFiltro("Desde"), entrada.fechaFiltro("Hasta"), entrada.textoONulo("Codigo de instalacion"),
				entrada.textoONulo("Login del socio"))));
		opcion("Historial de partidos", () -> mostrar(club.historialPartidos(entrada.textoONulo("Deporte"),
				entrada.fechaFiltro("Desde"), entrada.fechaFiltro("Hasta"), entrada.textoONulo("Login de un jugador"))));
		opcion("Historial de sesiones de entrenamiento", () -> mostrar(club.historialSesiones(entrada.textoONulo("Deporte"),
				entrada.fechaFiltro("Desde"), entrada.fechaFiltro("Hasta"), entrada.textoONulo("Codigo de instalacion"),
				entrada.textoONulo("Login del entrenador o convocado"))));
		opcion("Reporte de ventas", () -> System.out.println(club.reporteVentas(entrada.fecha("Desde"), entrada.fecha("Hasta"),
				entrada.opcion("Agrupar por", TipoPeriodo.class))));
		opcion("Reporte de asistencias", () -> System.out.println(club.reporteAsistencias(entrada.fecha("Desde"), entrada.fecha("Hasta"))));
		opcion("Reporte de resultados de partidos", () -> System.out.println(club.reporteResultados(entrada.fecha("Desde"),
				entrada.fecha("Hasta"))));
		opcion("Reporte de evolucion de rankings", () -> System.out.println(club.reporteRankings(entrada.fecha("Desde"),
				entrada.fecha("Hasta"))));
	}

	//HU-T01: pide solo los datos que aplican al tipo de deporte y de torneo
	private void crearTorneo() {
		String deporte = entrada.texto("Deporte (ej. Tenis, Padel, Futbol)");
		boolean individual = club.buscarDeporte(deporte) instanceof DeporteIndividual;
		Categoria categoria = individual ? null : entrada.opcion("Categoria", Categoria.class);
		Nivel nivel = individual ? entrada.opcion("Nivel", Nivel.class) : null;
		Modalidad modalidad = individual ? entrada.opcion("Modalidad", Modalidad.class) : null;
		int cupos = entrada.entero("Cupos (potencia de 2: 4, 8, 16, 32...)");
		LocalDate fecha = entrada.fecha("Fecha del torneo (futura)");
		TipoTorneo tipo = entrada.opcion("Tipo", TipoTorneo.class);
		int bono = 0;
		long tarifa = 0;
		long premio = 0;
		if (tipo == TipoTorneo.RECREATIVO) {
			bono = entrada.entero("Porcentaje del bono de descuento para el campeon", 10);
		} else {
			tarifa = entrada.monto("Tarifa de inscripcion");
			premio = entrada.monto("Premio en efectivo (max. cupos x tarifa = $" + cupos * tarifa + ")");
		}
		Torneo t = club.crearTorneo(deporte, categoria, nivel, modalidad, cupos, fecha, tipo, bono, tarifa, premio);
		System.out.println("Creado: " + t);
		System.out.println("Cupos preferenciales: " + t.getCuposPreferenciales() + " - regulares: " + t.getCuposRegulares());
	}

	//HU-T03: muestra los encuentros pendientes y pide el ganador entre los dos rivales
	private void registrarResultado() {
		mostrar(club.consultarTorneos(EstadoTorneo.EN_CURSO));
		String codigo = entrada.texto("Codigo del torneo");
		Torneo torneo = club.consultarTorneo(codigo);
		List<Encuentro> pendientes = new ArrayList<>();
		for (Encuentro e : torneo.getEncuentros()) {
			if (!e.estaJugado() && e.tieneRivales()) {
				pendientes.add(e);
			}
		}
		if (pendientes.isEmpty()) {
			throw new IllegalStateException("No hay encuentros listos para jugarse en " + codigo);
		}
		mostrar(pendientes);
		String id = entrada.texto("Encuentro (ej. Cuartos 1, Semifinal 2, Final, Tercer puesto)");
		String ganador = entrada.texto("Ganador (nombre tal como aparece en el cuadro)");
		Encuentro e = club.registrarResultadoTorneo(codigo, id, ganador, entrada.texto("Marcador (ej. 6-4, 6-3)"));
		System.out.println("Registrado: " + e);
		if (torneo.getEstado() == EstadoTorneo.FINALIZADO) {
			System.out.println("El torneo termino. Posiciones:");
			mostrar(torneo.getPosiciones());
		}
	}

	private void crearInstalacion() {
		String deporte = entrada.texto("Deporte");
		if (club.buscarDeporte(deporte) instanceof DeporteIndividual) {
			System.out.println("Creada: " + club.crearInstalacionIndividual(entrada.texto("Codigo"), entrada.texto("Nombre"),
					deporte, entrada.entero("Capacidad (2 o 4)"), entrada.siNo("Es techada")));
		} else {
			System.out.println("Creada: " + club.crearInstalacionConjunto(entrada.texto("Codigo"), entrada.texto("Nombre"),
					deporte, entrada.entero("Capacidad")));
		}
	}

	private void crearCompetencia() {
		boolean ascun = entrada.siNo("Es de ASCUN (s) o del Torneo de los Cerros (n)");
		String nombre = entrada.texto("Nombre");
		int temporada = entrada.entero("Temporada");
		String deporte = entrada.texto("Deporte");
		Categoria categoria = entrada.opcion("Categoria", Categoria.class);
		List<String> instituciones = entrada.lista("Instituciones participantes");
		System.out.println("Creada: " + (ascun ? club.crearCompetenciaAscun(nombre, temporada, deporte, categoria, instituciones)
				: club.crearCompetenciaCerros(nombre, temporada, deporte, categoria, instituciones)));
	}
}
