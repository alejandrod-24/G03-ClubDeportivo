package torneos;

public enum EstadoTorneo {
	INSCRIPCIONES_ABIERTAS("Inscripciones abiertas"),
	EN_CURSO("En curso"),
	FINALIZADO("Finalizado");

	private final String etiqueta;

	EstadoTorneo(String etiqueta) {
		this.etiqueta = etiqueta;
	}

	@Override
	public String toString() {
		return etiqueta;
	}
}
