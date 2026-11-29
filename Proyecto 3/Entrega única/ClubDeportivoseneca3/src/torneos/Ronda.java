package torneos;

/**
 * Rondas del cuadro de eliminacion. La etiqueta forma el id del encuentro ("Cuartos 1", "Final").
 */
public enum Ronda {
	TREINTAIDOSAVOS("Treintaidosavos", 32),
	DIECISEISAVOS("Dieciseisavos", 16),
	OCTAVOS("Octavos", 8),
	CUARTOS("Cuartos", 4),
	SEMIFINAL("Semifinal", 2),
	FINAL("Final", 1),
	TERCER_PUESTO("Tercer puesto", 1);

	private final String etiqueta;
	private final int encuentros;

	Ronda(String etiqueta, int encuentros) {
		this.etiqueta = etiqueta;
		this.encuentros = encuentros;
	}

	public String getEtiqueta() {
		return etiqueta;
	}

	//Ronda eliminatoria que tiene esa cantidad de encuentros
	public static Ronda conEncuentros(int encuentros) {
		for (Ronda r : values()) {
			if (r != TERCER_PUESTO && r.encuentros == encuentros) {
				return r;
			}
		}
		throw new IllegalArgumentException("No hay una ronda con " + encuentros + " encuentros");
	}
}
