package Taller04.reproductor;

/** Modos para elegir entre las canciones pendientes de una playlist. */
public enum ModoReproduccion {
	NORMAL("Normal"), ALEATORIO("Aleatorio"), DURACION("Segun duracion");

	private String nombre;

	/** Guarda el texto que se muestra en la ventana. */
	ModoReproduccion(String nombre) {
		this.nombre = nombre;
	}

	/** Devuelve el nombre visible del modo. */
	@Override
	public String toString() {
		return nombre;
	}
}
