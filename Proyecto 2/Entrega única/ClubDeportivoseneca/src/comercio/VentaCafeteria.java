package comercio;

import java.time.LocalDate;

import personas.Persona;

public class VentaCafeteria extends Venta {

	public static final int IMPUESTO_CONSUMO = 8;
	public static final int PROPINA_SUGERIDA = 10;

	private final int porcentajePropina;
	//Solo lo usa el bono de descuento de un torneo recreativo
	private final int porcentajeDescuento;

	//Constructores
	public VentaCafeteria(String id, LocalDate fecha, Persona comprador, long puntosRedimidos, int porcentajePropina) {
		this(id, fecha, comprador, puntosRedimidos, porcentajePropina, 0);
	}

	public VentaCafeteria(String id, LocalDate fecha, Persona comprador, long puntosRedimidos, int porcentajePropina,
			int porcentajeDescuento) {
		super(id, fecha, comprador, puntosRedimidos);
		if (porcentajePropina < 0) {
			throw new IllegalArgumentException("La propina no puede ser negativa");
		}
		if (porcentajeDescuento > 0 && puntosRedimidos > 0) {
			throw new IllegalArgumentException("El descuento no es acumulable con la redencion de puntos");
		}
		this.porcentajePropina = porcentajePropina;
		this.porcentajeDescuento = porcentajeDescuento;
	}

	//Metodos
	public int getPorcentajePropina() {
		return porcentajePropina;
	}

	public int getPorcentajeDescuento() {
		return porcentajeDescuento;
	}

	public boolean tieneBebidaCaliente() {
		for (DetalleVenta detalle : detalles) {
			if (((ProductoCafeteria) detalle.getProducto()).esBebidaCaliente()) {
				return true;
			}
		}
		return false;
	}

	@Override
	public String getRubro() {
		return "Cafeteria";
	}

	@Override
	public String getNombreImpuesto() {
		return "Impuesto al consumo " + IMPUESTO_CONSUMO + "%";
	}

	@Override
	public long getDescuento() {
		return porcentaje(getSubtotal(), porcentajeDescuento);
	}

	@Override
	public long getImpuesto() {
		return porcentaje(getBase(), IMPUESTO_CONSUMO);
	}

	@Override
	public long getPropina() {
		return porcentaje(getBase(), porcentajePropina);
	}
}
