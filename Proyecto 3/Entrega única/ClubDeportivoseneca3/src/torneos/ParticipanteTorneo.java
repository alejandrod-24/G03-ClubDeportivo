package torneos;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import deportes.Equipo;
import personas.Persona;

/**
 * Lo que ocupa un cupo del torneo: un jugador, una pareja de dobles o un equipo.
 * Nombre: el login del jugador, "login1/login2" para la pareja o el nombre del equipo.
 */
public class ParticipanteTorneo {

	//Atributos
	private final List<Persona> integrantes;
	private final Equipo equipo;
	private final boolean preferencial;
	private final long tarifa;
	private final boolean recibePremioEnEfectivo;

	//Constructores
	private ParticipanteTorneo(List<Persona> integrantes, Equipo equipo, boolean preferencial, long tarifa,
			boolean recibePremioEnEfectivo) {
		this.integrantes = new ArrayList<>(integrantes);
		this.equipo = equipo;
		this.preferencial = preferencial;
		this.tarifa = tarifa;
		this.recibePremioEnEfectivo = recibePremioEnEfectivo;
	}

	public static ParticipanteTorneo jugadores(List<Persona> integrantes, boolean preferencial, long tarifa,
			boolean recibePremioEnEfectivo) {
		return new ParticipanteTorneo(integrantes, null, preferencial, tarifa, recibePremioEnEfectivo);
	}

	public static ParticipanteTorneo equipo(Equipo equipo, boolean preferencial, long tarifa) {
		return new ParticipanteTorneo(List.of(), equipo, preferencial, tarifa, true);
	}

	//Getters
	public String getNombre() {
		if (equipo != null) {
			return equipo.getNombre();
		}
		return String.join("/", getLogins());
	}

	//Logins de los jugadores (para un equipo, sus jugadores actuales)
	public List<String> getLogins() {
		List<String> logins = new ArrayList<>();
		for (Persona p : getIntegrantes()) {
			logins.add(p.getLogin());
		}
		return logins;
	}

	public List<Persona> getIntegrantes() {
		if (equipo != null) {
			return new ArrayList<>(equipo.getJugadores());
		}
		return Collections.unmodifiableList(integrantes);
	}

	public Equipo getEquipo() {
		return equipo;
	}

	public boolean esEquipo() {
		return equipo != null;
	}

	public boolean esPreferencial() {
		return preferencial;
	}

	public long getTarifa() {
		return tarifa;
	}

	public boolean recibePremioEnEfectivo() {
		return recibePremioEnEfectivo;
	}

	//Metodos
	//Para un jugador o pareja: si el login es uno de los integrantes inscritos
	public boolean incluye(String login) {
		if (equipo != null) {
			return false;
		}
		for (Persona p : integrantes) {
			if (p.getLogin().equalsIgnoreCase(login)) {
				return true;
			}
		}
		return false;
	}

	@Override
	public String toString() {
		return getNombre() + (preferencial ? " (cupo preferencial)" : "");
	}
}
