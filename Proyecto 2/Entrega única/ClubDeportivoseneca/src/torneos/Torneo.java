package torneos;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import deportes.Categoria;
import deportes.Deporte;
import deportes.DeporteConjunto;
import deportes.DeporteIndividual;
import deportes.Nivel;
import global.Reloj;
import instalaciones.Modalidad;

/**
 * Torneo interno de eliminacion directa (HU-T01 a HU-T04).
 * Maneja los cupos (20% preferenciales), la siembra, el cuadro con byes y el partido por el tercer puesto.
 * Los permisos y las reglas que dependen de las personas (nivel, ranking, turnos) los valida el Club.
 */
public class Torneo {

	public static final int PORCENTAJE_PREFERENCIALES = 20;
	public static final int MAXIMO_CUPOS = 64;
	//Dias antes de la fecha en que los cupos preferenciales vacios pasan a ser regulares
	public static final int DIAS_LIBERACION = 2;

	//Atributos
	private final String codigo;
	private final Deporte deporte;
	private final Categoria categoria;
	private final Nivel nivel;
	private final Modalidad modalidad;
	private final int cupos;
	private final LocalDate fecha;
	private final TipoTorneo tipo;
	private final int porcentajeBono;
	private final long tarifa;
	private final long premio;
	private EstadoTorneo estado;
	private final List<ParticipanteTorneo> inscritos;
	private final List<ParticipanteTorneo> siembra;
	//Rondas eliminatorias en orden; la ultima es la final
	private final List<List<Encuentro>> rondas;
	private Encuentro tercerPuesto;
	private boolean premiosEntregados;
	private String beneficiarioPremio;
	private final List<String> premios;

	//Constructores (validan los datos de HU-T01)
	public Torneo(String codigo, Deporte deporte, Categoria categoria, Nivel nivel, Modalidad modalidad, int cupos,
			LocalDate fecha, TipoTorneo tipo, int porcentajeBono, long tarifa, long premio) {
		this(codigo, deporte, categoria, nivel, modalidad, cupos, fecha, tipo, porcentajeBono, tarifa, premio, true);
	}

	//Para la persistencia: un torneo guardado puede tener una fecha que ya paso
	public static Torneo restaurar(String codigo, Deporte deporte, Categoria categoria, Nivel nivel, Modalidad modalidad,
			int cupos, LocalDate fecha, TipoTorneo tipo, int porcentajeBono, long tarifa, long premio) {
		return new Torneo(codigo, deporte, categoria, nivel, modalidad, cupos, fecha, tipo, porcentajeBono, tarifa, premio,
				false);
	}

	private Torneo(String codigo, Deporte deporte, Categoria categoria, Nivel nivel, Modalidad modalidad, int cupos,
			LocalDate fecha, TipoTorneo tipo, int porcentajeBono, long tarifa, long premio, boolean validarFecha) {
		if (deporte instanceof DeporteConjunto) {
			if (categoria == null || nivel != null) {
				throw new IllegalArgumentException("Los deportes de conjunto se organizan por categoria, no por nivel");
			}
			if (modalidad == Modalidad.DOBLES) {
				throw new IllegalArgumentException("Solo los deportes individuales tienen modalidad de dobles");
			}
			modalidad = null;
		} else {
			if (nivel == null || categoria != null) {
				throw new IllegalArgumentException("Los deportes individuales se organizan por nivel, no por categoria");
			}
			if (modalidad == null) {
				throw new IllegalArgumentException("Debe indicar la modalidad: sencillos o dobles");
			}
			if (!((DeporteIndividual) deporte).permiteModalidad(modalidad)) {
				throw new IllegalArgumentException(deporte.getNombre() + " no se juega en " + modalidad);
			}
		}
		if (!esPotenciaDeDos(cupos) || cupos > MAXIMO_CUPOS) {
			throw new IllegalArgumentException("Los cupos deben ser una potencia de 2 entre 2 y " + MAXIMO_CUPOS);
		}
		if (fecha == null || (validarFecha && !fecha.isAfter(Reloj.hoy()))) {
			throw new IllegalArgumentException("La fecha del torneo debe ser futura");
		}
		if (tipo == null) {
			throw new IllegalArgumentException("Debe indicar si el torneo es recreativo o competitivo");
		}
		if (tipo == TipoTorneo.RECREATIVO) {
			validarRecreativo(porcentajeBono, tarifa, premio);
		} else {
			validarCompetitivo(cupos, tarifa, premio);
			porcentajeBono = 0;
		}
		this.codigo = codigo;
		this.deporte = deporte;
		this.categoria = categoria;
		this.nivel = nivel;
		this.modalidad = modalidad;
		this.cupos = cupos;
		this.fecha = fecha;
		this.tipo = tipo;
		this.porcentajeBono = porcentajeBono;
		this.tarifa = tarifa;
		this.premio = premio;
		this.estado = EstadoTorneo.INSCRIPCIONES_ABIERTAS;
		this.inscritos = new ArrayList<>();
		this.siembra = new ArrayList<>();
		this.rondas = new ArrayList<>();
		this.premios = new ArrayList<>();
	}

	private static void validarRecreativo(int porcentajeBono, long tarifa, long premio) {
		if (tarifa != 0) {
			throw new IllegalArgumentException("Los torneos recreativos no tienen costo de inscripcion");
		}
		if (premio != 0) {
			throw new IllegalArgumentException("Los torneos recreativos premian con un bono, no con efectivo");
		}
		if (porcentajeBono <= 0 || porcentajeBono > 100) {
			throw new IllegalArgumentException("El bono de descuento debe estar entre 1% y 100%");
		}
	}

	private static void validarCompetitivo(int cupos, long tarifa, long premio) {
		if (tarifa == 0) {
			throw new IllegalArgumentException("Falta la tarifa de inscripcion del torneo competitivo");
		}
		if (tarifa < 0) {
			throw new IllegalArgumentException("La tarifa de inscripcion debe ser positiva");
		}
		if (premio == 0) {
			throw new IllegalArgumentException("Falta el premio en efectivo del torneo competitivo");
		}
		if (!esPremioValido(premio)) {
			throw new IllegalArgumentException("El premio $" + premio + " no tiene un formato valido (ej. 500000, 1500000)");
		}
		if (premio > cupos * tarifa) {
			throw new IllegalArgumentException("El premio supera lo maximo que se puede recaudar ($" + cupos * tarifa + ")");
		}
	}

	// ============================================================
	// Reglas (HU-T01)
	// ============================================================

	public static boolean esPotenciaDeDos(int cupos) {
		return cupos >= 2 && (cupos & (cupos - 1)) == 0;
	}

	//20% redondeado hacia arriba
	public static int calcularCuposPreferenciales(int cupos) {
		return (cupos * PORCENTAJE_PREFERENCIALES + 99) / 100;
	}

	//Menos de 6 digitos o 7 o mas: primer digito y ceros, o primer digito, un 5 y ceros.
	//6 digitos: solo el primer digito seguido de ceros.
	public static boolean esPremioValido(long premio) {
		if (premio <= 0) {
			return false;
		}
		String resto = String.valueOf(premio).substring(1);
		if (soloCeros(resto)) {
			return true;
		}
		return String.valueOf(premio).length() != 6 && resto.charAt(0) == '5' && soloCeros(resto.substring(1));
	}

	private static boolean soloCeros(String texto) {
		return texto.replace("0", "").isEmpty();
	}

	// ============================================================
	// Getters
	// ============================================================

	public String getCodigo() {
		return codigo;
	}

	public Deporte getDeporte() {
		return deporte;
	}

	public Categoria getCategoria() {
		return categoria;
	}

	public Nivel getNivel() {
		return nivel;
	}

	public Modalidad getModalidad() {
		return modalidad;
	}

	public int getCupos() {
		return cupos;
	}

	public LocalDate getFecha() {
		return fecha;
	}

	public TipoTorneo getTipo() {
		return tipo;
	}

	public int getPorcentajeBono() {
		return porcentajeBono;
	}

	public long getTarifa() {
		return tarifa;
	}

	public long getPremio() {
		return premio;
	}

	public EstadoTorneo getEstado() {
		return estado;
	}

	public boolean esDeConjunto() {
		return deporte instanceof DeporteConjunto;
	}

	public boolean esDobles() {
		return modalidad == Modalidad.DOBLES;
	}

	public List<ParticipanteTorneo> getInscritos() {
		return Collections.unmodifiableList(inscritos);
	}

	public List<ParticipanteTorneo> getSiembra() {
		return Collections.unmodifiableList(siembra);
	}

	public boolean premiosEntregados() {
		return premiosEntregados;
	}

	//Quien recibio el premio en efectivo (null si no se entrego)
	public String getBeneficiarioPremioEfectivo() {
		return beneficiarioPremio;
	}

	public List<String> getPremios() {
		return Collections.unmodifiableList(premios);
	}

	// ============================================================
	// Cupos (HU-T06, T09, T10)
	// ============================================================

	public int getCuposPreferenciales() {
		return calcularCuposPreferenciales(cupos);
	}

	public int getCuposRegulares() {
		return cupos - getCuposPreferenciales();
	}

	//Faltando 2 dias los preferenciales vacios se vuelven regulares
	public boolean preferencialesLiberados() {
		return !Reloj.hoy().isBefore(fecha.minusDays(DIAS_LIBERACION));
	}

	public int getCuposPreferencialesLibres() {
		if (preferencialesLiberados()) {
			return 0;
		}
		return getCuposPreferenciales() - contarInscritos(true);
	}

	public int getCuposRegularesLibres() {
		if (preferencialesLiberados()) {
			return cupos - inscritos.size();
		}
		return getCuposRegulares() - contarInscritos(false);
	}

	private int contarInscritos(boolean preferencial) {
		int total = 0;
		for (ParticipanteTorneo p : inscritos) {
			if (p.esPreferencial() == preferencial) {
				total++;
			}
		}
		return total;
	}

	//Decide el cupo de un nuevo inscrito: regular si hay; si no, preferencial cuando le corresponde.
	//Devuelve true si el cupo es preferencial.
	public boolean asignarCupo(boolean elegiblePreferencial) {
		exigirInscripcionesAbiertas();
		if (getCuposRegularesLibres() > 0) {
			return false;
		}
		if (getCuposPreferencialesLibres() > 0) {
			if (elegiblePreferencial) {
				return true;
			}
			throw new IllegalStateException("No hay cupos regulares en " + codigo
					+ ": los cupos que quedan son preferenciales para los mejores del ranking");
		}
		throw new IllegalStateException("No quedan cupos en el torneo " + codigo);
	}

	public void inscribir(ParticipanteTorneo participante) {
		exigirInscripcionesAbiertas();
		inscritos.add(participante);
	}

	public void retirar(ParticipanteTorneo participante) {
		exigirInscripcionesAbiertas();
		if (!inscritos.remove(participante)) {
			throw new IllegalStateException(participante.getNombre() + " no esta inscrito en " + codigo);
		}
	}

	//Jugador o pareja en la que esta el login (null si no esta)
	public ParticipanteTorneo buscarParticipante(String login) {
		for (ParticipanteTorneo p : inscritos) {
			if (p.incluye(login)) {
				return p;
			}
		}
		return null;
	}

	public ParticipanteTorneo buscarParticipantePorNombre(String nombre) {
		for (ParticipanteTorneo p : inscritos) {
			if (p.getNombre().equalsIgnoreCase(nombre)) {
				return p;
			}
		}
		return null;
	}

	public void exigirInscripcionesAbiertas() {
		if (estado != EstadoTorneo.INSCRIPCIONES_ABIERTAS) {
			throw new IllegalStateException("El torneo " + codigo + " ya empezo (" + estado + "): las inscripciones estan cerradas");
		}
	}

	// ============================================================
	// Inicio y llaves (HU-T02)
	// ============================================================

	public int getMinimoParaIniciar() {
		return cupos / 2 + 1;
	}

	//Siembra: primero los que tienen ranking (de mayor a menor), despues el resto por orden de inscripcion
	public void iniciar(Function<ParticipanteTorneo, Integer> ranking) {
		if (estado != EstadoTorneo.INSCRIPCIONES_ABIERTAS) {
			throw new IllegalStateException("El torneo " + codigo + " ya empezo (" + estado + ")");
		}
		if (inscritos.size() < getMinimoParaIniciar()) {
			throw new IllegalStateException("Se necesitan al menos " + getMinimoParaIniciar() + " inscritos para iniciar "
					+ codigo + " (hay " + inscritos.size() + ")");
		}
		List<ParticipanteTorneo> conRanking = new ArrayList<>();
		List<ParticipanteTorneo> sinRanking = new ArrayList<>();
		for (ParticipanteTorneo p : inscritos) {
			(ranking.apply(p) != null ? conRanking : sinRanking).add(p);
		}
		conRanking.sort((a, b) -> ranking.apply(b) - ranking.apply(a));
		List<ParticipanteTorneo> orden = new ArrayList<>(conRanking);
		orden.addAll(sinRanking);
		restaurarInicio(orden);
	}

	//Tambien lo usa la persistencia con la siembra guardada
	public void restaurarInicio(List<ParticipanteTorneo> ordenSiembra) {
		siembra.clear();
		siembra.addAll(ordenSiembra);
		estado = EstadoTorneo.EN_CURSO;
		generarCuadro();
	}

	private void generarCuadro() {
		rondas.clear();
		for (int encuentros = cupos / 2; encuentros >= 1; encuentros /= 2) {
			Ronda ronda = Ronda.conEncuentros(encuentros);
			List<Encuentro> lista = new ArrayList<>();
			for (int i = 0; i < encuentros; i++) {
				lista.add(new Encuentro(encuentros == 1 ? ronda.getEtiqueta() : ronda.getEtiqueta() + " " + (i + 1), ronda));
			}
			rondas.add(lista);
		}
		tercerPuesto = cupos >= 4 ? new Encuentro(Ronda.TERCER_PUESTO.getEtiqueta(), Ronda.TERCER_PUESTO) : null;

		//Cruces clasicos: 1 contra el ultimo, 2 contra el penultimo... con 1 y 2 en mitades opuestas
		List<Integer> posiciones = posicionesDeSiembra(cupos);
		List<Encuentro> primera = rondas.get(0);
		for (int i = 0; i < primera.size(); i++) {
			primera.get(i).ubicar(sembrado(posiciones.get(2 * i)), true);
			primera.get(i).ubicar(sembrado(posiciones.get(2 * i + 1)), false);
		}
		for (int i = 0; i < primera.size(); i++) {
			if (!primera.get(i).tieneRivales()) {
				primera.get(i).declararBye();
				avanzar(0, i);
			}
		}
	}

	private ParticipanteTorneo sembrado(int posicion) {
		return posicion <= siembra.size() ? siembra.get(posicion - 1) : null;
	}

	//[1, 2] -> [1, 4, 2, 3] -> [1, 8, 4, 5, 2, 7, 3, 6] ...
	static List<Integer> posicionesDeSiembra(int cupos) {
		List<Integer> posiciones = new ArrayList<>(List.of(1));
		while (posiciones.size() < cupos) {
			int tamano = posiciones.size() * 2;
			List<Integer> siguiente = new ArrayList<>();
			for (int p : posiciones) {
				siguiente.add(p);
				siguiente.add(tamano + 1 - p);
			}
			posiciones = siguiente;
		}
		return posiciones;
	}

	// ============================================================
	// Encuentros y resultados (HU-T03)
	// ============================================================

	//Por rondas y al final el partido por el tercer puesto
	public List<Encuentro> getEncuentros() {
		List<Encuentro> todos = new ArrayList<>();
		for (List<Encuentro> ronda : rondas) {
			todos.addAll(ronda);
		}
		if (tercerPuesto != null) {
			todos.add(tercerPuesto);
		}
		return todos;
	}

	public Encuentro buscarEncuentro(String id) {
		for (Encuentro e : getEncuentros()) {
			if (e.getId().equalsIgnoreCase(id)) {
				return e;
			}
		}
		return null;
	}

	public Encuentro registrarResultado(String idEncuentro, String nombreGanador, String marcador) {
		if (estado != EstadoTorneo.EN_CURSO) {
			throw new IllegalStateException("El torneo " + codigo + " no esta en curso (" + estado + ")");
		}
		Encuentro e = buscarEncuentro(idEncuentro);
		if (e == null) {
			throw new IllegalArgumentException("El encuentro '" + idEncuentro + "' no existe en " + codigo);
		}
		if (e.esBye()) {
			throw new IllegalStateException(e.getId() + " es un bye: no se juega");
		}
		if (e.estaJugado()) {
			throw new IllegalStateException(e.getId() + " ya tiene resultado");
		}
		if (!e.tieneRivales()) {
			throw new IllegalStateException("Todavia no se conocen los rivales de " + e.getId());
		}
		if (marcador == null || marcador.isBlank() || marcador.contains(";")) {
			throw new IllegalArgumentException("Debe indicar el marcador (ej. 6-4, 6-3) sin ';'");
		}
		ParticipanteTorneo ganador;
		if (e.getParticipanteA().getNombre().equalsIgnoreCase(nombreGanador)) {
			ganador = e.getParticipanteA();
		} else if (e.getParticipanteB().getNombre().equalsIgnoreCase(nombreGanador)) {
			ganador = e.getParticipanteB();
		} else {
			throw new IllegalArgumentException(nombreGanador + " no juega " + e.getId() + " ("
					+ e.getParticipanteA().getNombre() + " vs " + e.getParticipanteB().getNombre() + ")");
		}
		e.registrar(ganador, marcador.trim());
		for (int k = 0; k < rondas.size(); k++) {
			int i = rondas.get(k).indexOf(e);
			if (i >= 0) {
				avanzar(k, i);
			}
		}
		revisarFin();
		return e;
	}

	//El ganador pasa al siguiente encuentro y el perdedor de semifinal al tercer puesto
	private void avanzar(int k, int i) {
		Encuentro e = rondas.get(k).get(i);
		if (k + 1 < rondas.size()) {
			rondas.get(k + 1).get(i / 2).ubicar(e.getGanador(), i % 2 == 0);
		}
		if (tercerPuesto != null && rondas.get(k).size() == 2) {
			if (e.getPerdedor() != null) {
				tercerPuesto.ubicar(e.getPerdedor(), i == 0);
			}
			revisarTercerPuesto();
		}
	}

	//Si una semifinal fue bye, el perdedor de la otra queda tercero sin jugar
	private void revisarTercerPuesto() {
		List<Encuentro> semifinales = rondas.get(rondas.size() - 2);
		boolean resueltas = semifinales.get(0).estaJugado() && semifinales.get(1).estaJugado();
		boolean hayBye = semifinales.get(0).esBye() || semifinales.get(1).esBye();
		if (resueltas && hayBye && !tercerPuesto.estaJugado()
				&& (tercerPuesto.getParticipanteA() != null || tercerPuesto.getParticipanteB() != null)) {
			tercerPuesto.declararBye();
		}
	}

	private void revisarFin() {
		Encuentro fin = rondas.get(rondas.size() - 1).get(0);
		if (fin.estaJugado() && (tercerPuesto == null || tercerPuesto.estaJugado())) {
			estado = EstadoTorneo.FINALIZADO;
		}
	}

	public ParticipanteTorneo getCampeon() {
		return estado == EstadoTorneo.FINALIZADO ? rondas.get(rondas.size() - 1).get(0).getGanador() : null;
	}

	//Del 1 al 4 cuando el torneo termino (vacia si no)
	public List<ParticipanteTorneo> getPosiciones() {
		List<ParticipanteTorneo> posiciones = new ArrayList<>();
		if (estado != EstadoTorneo.FINALIZADO) {
			return posiciones;
		}
		Encuentro fin = rondas.get(rondas.size() - 1).get(0);
		posiciones.add(fin.getGanador());
		posiciones.add(fin.getPerdedor());
		if (tercerPuesto != null) {
			posiciones.add(tercerPuesto.getGanador());
			if (tercerPuesto.getPerdedor() != null) {
				posiciones.add(tercerPuesto.getPerdedor());
			}
		}
		return posiciones;
	}

	// ============================================================
	// Premios (HU-T04)
	// ============================================================

	public void exigirPremiosPendientes() {
		if (estado != EstadoTorneo.FINALIZADO) {
			throw new IllegalStateException("El torneo " + codigo + " no ha terminado (" + estado + ")");
		}
		if (premiosEntregados) {
			throw new IllegalStateException("Los premios del torneo " + codigo + " ya fueron entregados");
		}
	}

	//entregados: lo que se le muestra al administrador. beneficiario: quien recibe el efectivo o null
	public void registrarPremios(List<String> entregados, String beneficiario) {
		premios.clear();
		premios.addAll(entregados);
		beneficiarioPremio = beneficiario;
		premiosEntregados = true;
	}

	// ============================================================
	// Consultas (HU-T12, T13)
	// ============================================================

	public String getDescripcion() {
		String texto = deporte.getNombre() + " " + (esDeConjunto() ? categoria : nivel);
		return modalidad == null ? texto : texto + " " + modalidad;
	}

	public String generarHistorial() {
		StringBuilder sb = new StringBuilder();
		sb.append("Torneo ").append(codigo).append(" - ").append(getDescripcion()).append("\n");
		sb.append("  Tipo: ").append(tipo);
		if (tipo == TipoTorneo.RECREATIVO) {
			sb.append(" (bono del ").append(porcentajeBono).append("% para el campeon)");
		} else {
			sb.append(" (tarifa $").append(tarifa).append(", premio $").append(premio).append(")");
		}
		sb.append("\n  Fecha: ").append(fecha).append(" - Estado: ").append(estado).append("\n");
		sb.append("  Cupos: ").append(inscritos.size()).append("/").append(cupos).append(" (")
				.append(getCuposPreferenciales()).append(" preferenciales)\n");
		sb.append("Participantes:\n");
		if (inscritos.isEmpty()) {
			sb.append("  Todavia no hay inscritos\n");
		}
		if (siembra.isEmpty()) {
			for (ParticipanteTorneo p : inscritos) {
				sb.append("  ").append(p).append("\n");
			}
		} else {
			for (int i = 0; i < siembra.size(); i++) {
				sb.append("  ").append(i + 1).append(". ").append(siembra.get(i)).append("\n");
			}
		}
		sb.append("Encuentros:\n");
		if (rondas.isEmpty()) {
			sb.append("  Todavia no hay encuentros\n");
		}
		for (Encuentro e : getEncuentros()) {
			sb.append("  ").append(e).append("\n");
		}
		List<ParticipanteTorneo> posiciones = getPosiciones();
		if (!posiciones.isEmpty()) {
			sb.append("Posiciones:\n");
			for (int i = 0; i < posiciones.size(); i++) {
				sb.append("  ").append(i + 1).append(". ").append(posiciones.get(i).getNombre()).append("\n");
			}
		}
		if (premiosEntregados) {
			sb.append("Premios entregados:\n");
			for (String linea : premios) {
				sb.append("  ").append(linea).append("\n");
			}
		}
		return sb.toString().stripTrailing();
	}

	@Override
	public String toString() {
		return codigo + " | " + getDescripcion() + " | " + tipo + " | " + fecha + " | " + estado + " | "
				+ inscritos.size() + "/" + cupos + " cupos";
	}
}
