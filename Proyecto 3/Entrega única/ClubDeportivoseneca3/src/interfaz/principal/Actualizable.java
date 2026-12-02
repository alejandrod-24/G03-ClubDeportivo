package interfaz.principal;

/**
 * Un panel que vuelve a pedirle los datos al club cada vez que la ventana lo muestra
 * (por ejemplo, la lista de torneos o el catalogo de la tienda).
 * VentanaPrincipal.mostrarPanel llama a actualizar() si el panel implementa esta interfaz.
 */
public interface Actualizable {

	void actualizar();
}
