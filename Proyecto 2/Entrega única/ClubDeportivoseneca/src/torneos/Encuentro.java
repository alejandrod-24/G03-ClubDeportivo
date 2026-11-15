package torneos;

/**
 * Un encuentro del cuadro. Si a un sembrado le toca un cupo vacio el encuentro es un bye:
 * pasa directo y no se juega.
 */
public class Encuentro {

	//Atributos
	private final String id;
	private final Ronda ronda;
	private ParticipanteTorneo participanteA;
	private ParticipanteTorneo participanteB;
	private ParticipanteTorneo ganador;
	private String marcador;
	private boolean bye;

	//Constructor
	public Encuentro(String id, Ronda ronda) {
		this.id = id;
		this.ronda = ronda;
	}

	//Getters
	public String getId() {
		return id;
	}

	public Ronda getRonda() {
		return ronda;
	}

	public ParticipanteTorneo getParticipanteA() {
		return participanteA;
	}

	public ParticipanteTorneo getParticipanteB() {
		return participanteB;
	}

	public ParticipanteTorneo getGanador() {
		return ganador;
	}

	public String getMarcador() {
		return marcador;
	}

	public boolean esBye() {
		return bye;
	}

	public boolean estaJugado() {
		return ganador != null;
	}

	public boolean tieneRivales() {
		return participanteA != null && participanteB != null;
	}

	//El que no gano (null en un bye o si no se ha jugado)
	public ParticipanteTorneo getPerdedor() {
		if (ganador == null || bye) {
			return null;
		}
		return ganador == participanteA ? participanteB : participanteA;
	}

	//Metodos (los usa Torneo, que valida el estado del cuadro)
	void ubicar(ParticipanteTorneo participante, boolean ladoA) {
		if (ladoA) {
			participanteA = participante;
		} else {
			participanteB = participante;
		}
	}

	//El unico participante pasa sin jugar
	void declararBye() {
		bye = true;
		ganador = participanteA != null ? participanteA : participanteB;
	}

	void registrar(ParticipanteTorneo ganador, String marcador) {
		this.ganador = ganador;
		this.marcador = marcador;
	}

	@Override
	public String toString() {
		String a = participanteA == null ? "por definir" : participanteA.getNombre();
		String b = participanteB == null ? "por definir" : participanteB.getNombre();
		if (bye) {
			return id + ": " + ganador.getNombre() + " pasa directo (bye)";
		}
		String texto = id + ": " + a + " vs " + b;
		if (ganador != null) {
			texto += " -> gana " + ganador.getNombre() + " (" + marcador + ")";
		} else if (tieneRivales()) {
			texto += " -> pendiente";
		}
		return texto;
	}
}
