package consola;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import global.Reloj;

/**
 * Lectura y validacion de las entradas de la consola. Cada metodo insiste hasta recibir
 * un valor con el formato correcto; las reglas del negocio las valida el Club.
 */
public class Entrada {

	//Atributos
	private final Scanner scanner;

	//Constructor
	public Entrada(Scanner scanner) {
		this.scanner = scanner;
	}

	//Metodos
	public int leerOpcion() {
		try {
			return Integer.parseInt(texto("Opcion"));
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	public String texto(String mensaje) {
		String texto = textoOpcional(mensaje);
		while (texto.isEmpty()) {
			texto = textoOpcional(mensaje + " (obligatorio)");
		}
		return texto;
	}

	public String textoOpcional(String mensaje) {
		System.out.print(mensaje + ": ");
		if (!scanner.hasNextLine()) {
			throw new FinDeEntrada();
		}
		return scanner.nextLine().trim();
	}

	//Vacio = null (filtros y datos opcionales)
	public String textoONulo(String mensaje) {
		String texto = textoOpcional(mensaje + " (vacio = ninguno)");
		return texto.isEmpty() ? null : texto;
	}

	public int entero(String mensaje) {
		while (true) {
			try {
				return Integer.parseInt(texto(mensaje));
			} catch (NumberFormatException e) {
				System.out.println("Debe ser un numero entero");
			}
		}
	}

	//Si se deja vacio devuelve el valor por defecto
	public int entero(String mensaje, int porDefecto) {
		while (true) {
			String texto = textoOpcional(mensaje + " (vacio = " + porDefecto + ")");
			if (texto.isEmpty()) {
				return porDefecto;
			}
			try {
				return Integer.parseInt(texto);
			} catch (NumberFormatException e) {
				System.out.println("Debe ser un numero entero");
			}
		}
	}

	//Montos en pesos: acepta puntos de miles (50.000)
	public long monto(String mensaje) {
		while (true) {
			String texto = texto(mensaje + " (ej. 50000)").replace(".", "").replace(",", "");
			try {
				long valor = Long.parseLong(texto);
				if (valor >= 0) {
					return valor;
				}
			} catch (NumberFormatException e) {
				//se vuelve a pedir
			}
			System.out.println("Debe ser un monto entero mayor o igual a cero");
		}
	}

	public boolean siNo(String mensaje) {
		while (true) {
			String texto = texto(mensaje + " (s/n)").toLowerCase();
			if (texto.equals("s") || texto.equals("si")) {
				return true;
			}
			if (texto.equals("n") || texto.equals("no")) {
				return false;
			}
			System.out.println("Responda s o n");
		}
	}

	public List<String> lista(String mensaje) {
		List<String> valores = new ArrayList<>();
		for (String v : textoOpcional(mensaje + " (separados por coma)").split(",")) {
			if (!v.isBlank()) {
				valores.add(v.trim());
			}
		}
		return valores;
	}

	public <E extends Enum<E>> E opcion(String mensaje, Class<E> tipo) {
		return opcion(mensaje, tipo, false);
	}

	//Con opcional en true se puede dejar vacio y devuelve null
	public <E extends Enum<E>> E opcion(String mensaje, Class<E> tipo, boolean opcional) {
		E[] valores = tipo.getEnumConstants();
		StringBuilder opciones = new StringBuilder();
		for (int i = 0; i < valores.length; i++) {
			opciones.append(i + 1).append("=").append(valores[i]).append(i + 1 < valores.length ? ", " : "");
		}
		while (true) {
			String texto = textoOpcional(mensaje + " [" + opciones + "]" + (opcional ? " (vacio = ninguno)" : ""));
			if (texto.isEmpty() && opcional) {
				return null;
			}
			try {
				int n = Integer.parseInt(texto);
				if (n >= 1 && n <= valores.length) {
					return valores[n - 1];
				}
			} catch (NumberFormatException e) {
				//se vuelve a pedir
			}
			System.out.println("Elija un numero de la lista");
		}
	}

	public LocalDate fecha(String mensaje) {
		while (true) {
			String texto = textoOpcional(mensaje + " (AAAA-MM-DD, vacio = hoy " + Reloj.hoy() + ")");
			if (texto.isEmpty()) {
				return Reloj.hoy();
			}
			try {
				return LocalDate.parse(texto);
			} catch (RuntimeException e) {
				System.out.println("Formato de fecha invalido");
			}
		}
	}

	//Vacio = sin limite (null)
	public LocalDate fechaFiltro(String mensaje) {
		while (true) {
			String texto = textoOpcional(mensaje + " (AAAA-MM-DD, vacio = sin limite)");
			if (texto.isEmpty()) {
				return null;
			}
			try {
				return LocalDate.parse(texto);
			} catch (RuntimeException e) {
				System.out.println("Formato de fecha invalido");
			}
		}
	}

	public LocalTime hora(String mensaje) {
		while (true) {
			String texto = texto(mensaje + " (HH:MM o solo la hora, ej. 9)");
			try {
				return texto.contains(":") ? LocalTime.parse(texto.length() == 4 ? "0" + texto : texto)
						: LocalTime.of(Integer.parseInt(texto), 0);
			} catch (RuntimeException e) {
				System.out.println("Formato de hora invalido");
			}
		}
	}

	public LocalDateTime fechaHora() {
		return fecha("Fecha").atTime(hora("Hora"));
	}

	//Producto -> cantidad, uno por uno hasta dejar el nombre vacio
	public Map<String, Integer> productos() {
		Map<String, Integer> productos = new LinkedHashMap<>();
		System.out.println("Escriba los productos uno por uno (vacio para terminar).");
		while (true) {
			String nombre = textoOpcional("Producto");
			if (nombre.isEmpty()) {
				return productos;
			}
			int cantidad = entero("Cantidad");
			while (cantidad <= 0) {
				System.out.println("La cantidad debe ser mayor a cero");
				cantidad = entero("Cantidad");
			}
			productos.put(nombre, cantidad);
		}
	}

	/**
	 * Se lanza cuando se acaba la entrada estandar (por ejemplo, al redirigir un archivo).
	 * La consola la usa para guardar y terminar.
	 */
	public static class FinDeEntrada extends RuntimeException {
		private static final long serialVersionUID = 1L;

		public FinDeEntrada() {
			super("Se acabo la entrada");
		}
	}
}
