package persistencia;

import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import deportes.Categoria;
import deportes.Nivel;
import global.Club;
import instalaciones.Modalidad;
import personas.Persona;
import torneos.BonoDescuento;
import torneos.Encuentro;
import torneos.EstadoTorneo;
import torneos.ParticipanteTorneo;
import torneos.TipoTorneo;
import torneos.Torneo;

/**
 * torneos.txt:              codigo;deporte;categoria;nivel;modalidad;cupos;fecha;tipo;bono;tarifa;premio;premiosEntregados;beneficiario;premios
 * participantes_torneo.txt: codigo;JUGADORES|EQUIPO;logins|equipo;preferencial;tarifa;recibePremio;semilla (0 = sin sembrar)
 * encuentros_torneo.txt:    codigo;encuentro;ganador;marcador (en el orden en que se registran)
 * bonos.txt:                codigoTorneo;login;porcentaje;usado
 * El cuadro no se guarda: se vuelve a generar con la siembra y se repiten los resultados.
 * Los archivos son opcionales para poder cargar datos guardados antes de los torneos.
 */
public class PersistenciaTorneos {

	public static final String TORNEOS = "torneos.txt";
	public static final String PARTICIPANTES = "participantes_torneo.txt";
	public static final String ENCUENTROS = "encuentros_torneo.txt";
	public static final String BONOS = "bonos.txt";

	public void cargar(Club club, File carpeta) {
		Map<String, List<String>> premios = new TreeMap<>();
		Map<String, String> beneficiarios = new TreeMap<>();
		procesarSiExiste(new File(carpeta, TORNEOS), c -> {
			ArchivoTexto.exigirCampos(c, 14);
			Torneo t = Torneo.restaurar(c[0], club.buscarDeporte(c[1]),
					c[2].isEmpty() ? null : Categoria.valueOf(c[2]), c[3].isEmpty() ? null : Nivel.valueOf(c[3]),
					c[4].isEmpty() ? null : Modalidad.valueOf(c[4]), Integer.parseInt(c[5]), LocalDate.parse(c[6]),
					TipoTorneo.valueOf(c[7]), Integer.parseInt(c[8]), Long.parseLong(c[9]), Long.parseLong(c[10]));
			club.agregarTorneo(t);
			if (ArchivoTexto.leerBooleano(c[11])) {
				premios.put(t.getCodigo(), ArchivoTexto.separarLista(c[13]));
				beneficiarios.put(t.getCodigo(), c[12].isEmpty() ? null : c[12]);
			}
		});

		//Siembra de cada torneo iniciado: semilla -> participante
		Map<String, TreeMap<Integer, ParticipanteTorneo>> siembras = new TreeMap<>();
		procesarSiExiste(new File(carpeta, PARTICIPANTES), c -> {
			ArchivoTexto.exigirCampos(c, 7);
			Torneo t = club.buscarTorneo(c[0]);
			boolean preferencial = ArchivoTexto.leerBooleano(c[3]);
			long tarifa = Long.parseLong(c[4]);
			ParticipanteTorneo p;
			if (c[1].equals("EQUIPO")) {
				p = ParticipanteTorneo.equipo(club.buscarEquipo(t.getDeporte().getNombre(), c[2]), preferencial, tarifa);
			} else if (c[1].equals("JUGADORES")) {
				List<Persona> integrantes = new ArrayList<>();
				for (String login : ArchivoTexto.separarLista(c[2])) {
					integrantes.add(club.buscarPersona(login));
				}
				p = ParticipanteTorneo.jugadores(integrantes, preferencial, tarifa, ArchivoTexto.leerBooleano(c[5]));
			} else {
				throw new IllegalArgumentException("tipo de participante desconocido: " + c[1]);
			}
			t.inscribir(p);
			int semilla = Integer.parseInt(c[6]);
			if (semilla > 0) {
				siembras.computeIfAbsent(t.getCodigo(), k -> new TreeMap<>()).put(semilla, p);
			}
		});
		for (Map.Entry<String, TreeMap<Integer, ParticipanteTorneo>> e : siembras.entrySet()) {
			club.buscarTorneo(e.getKey()).restaurarInicio(new ArrayList<>(e.getValue().values()));
		}

		procesarSiExiste(new File(carpeta, ENCUENTROS), c -> {
			ArchivoTexto.exigirCampos(c, 4);
			club.buscarTorneo(c[0]).registrarResultado(c[1], c[2], c[3]);
		});
		for (Map.Entry<String, List<String>> e : premios.entrySet()) {
			club.buscarTorneo(e.getKey()).registrarPremios(e.getValue(), beneficiarios.get(e.getKey()));
		}

		procesarSiExiste(new File(carpeta, BONOS), c -> {
			ArchivoTexto.exigirCampos(c, 4);
			BonoDescuento bono = new BonoDescuento(c[0], club.buscarPersona(c[1]), Integer.parseInt(c[2]));
			if (ArchivoTexto.leerBooleano(c[3])) {
				bono.usar();
			}
			club.agregarBono(bono);
		});
	}

	private static void procesarSiExiste(File archivo, java.util.function.Consumer<String[]> accion) {
		if (archivo.exists()) {
			ArchivoTexto.procesar(archivo, accion);
		}
	}

	public void salvar(Club club, File carpeta) {
		List<String> torneos = new ArrayList<>();
		List<String> participantes = new ArrayList<>();
		List<String> encuentros = new ArrayList<>();
		List<String> bonos = new ArrayList<>();
		for (Torneo t : club.getTorneos()) {
			torneos.add(ArchivoTexto.unir(t.getCodigo(), t.getDeporte().getNombre(), texto(t.getCategoria()),
					texto(t.getNivel()), texto(t.getModalidad()), t.getCupos(), t.getFecha(), t.getTipo(),
					t.getPorcentajeBono(), t.getTarifa(), t.getPremio(), t.premiosEntregados(),
					texto(t.getBeneficiarioPremioEfectivo()), ArchivoTexto.unirLista(t.getPremios())));
			for (ParticipanteTorneo p : t.getInscritos()) {
				participantes.add(ArchivoTexto.unir(t.getCodigo(), p.esEquipo() ? "EQUIPO" : "JUGADORES",
						p.esEquipo() ? p.getNombre() : ArchivoTexto.unirLista(p.getLogins()), p.esPreferencial(),
						p.getTarifa(), p.recibePremioEnEfectivo(), t.getSiembra().indexOf(p) + 1));
			}
			if (t.getEstado() != EstadoTorneo.INSCRIPCIONES_ABIERTAS) {
				for (Encuentro e : t.getEncuentros()) {
					if (e.estaJugado() && !e.esBye()) {
						encuentros.add(ArchivoTexto.unir(t.getCodigo(), e.getId(), e.getGanador().getNombre(), e.getMarcador()));
					}
				}
			}
		}
		for (BonoDescuento b : club.getBonos()) {
			bonos.add(ArchivoTexto.unir(b.getCodigoTorneo(), b.getTitular().getLogin(), b.getPorcentaje(), !b.estaDisponible()));
		}
		ArchivoTexto.escribir(new File(carpeta, TORNEOS), "codigo;deporte;categoria;nivel;modalidad;cupos;fecha;tipo;bono;tarifa;premio;premiosEntregados;beneficiario;premios", torneos);
		ArchivoTexto.escribir(new File(carpeta, PARTICIPANTES), "codigo;JUGADORES|EQUIPO;logins|equipo;preferencial;tarifa;recibePremio;semilla", participantes);
		ArchivoTexto.escribir(new File(carpeta, ENCUENTROS), "codigo;encuentro;ganador;marcador", encuentros);
		ArchivoTexto.escribir(new File(carpeta, BONOS), "codigoTorneo;login;porcentaje;usado", bonos);
	}

	private static String texto(Object valor) {
		return valor == null ? "" : valor.toString();
	}
}
