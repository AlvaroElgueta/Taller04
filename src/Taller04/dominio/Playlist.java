package Taller04.dominio;

import java.util.ArrayList;

/** Guarda el nombre y las canciones de una playlist. */
public class Playlist {
	private String nombre;
	private ArrayList<Cancion> canciones = new ArrayList<>();

	/** Crea una playlist sin canciones. */
	public Playlist(String nombre) {
		this.nombre = nombre;
	}

	/** Devuelve el nombre de la playlist. */
	public String getNombre() {
		return nombre;
	}

	/** Devuelve las canciones en el orden en que se agregaron. */
	public ArrayList<Cancion> getCanciones() {
		return new ArrayList<>(canciones);
	}

	/** Agrega una cancion al final de la playlist. */
	public void agregarCancion(Cancion cancion) {
		canciones.add(cancion);
	}

	/** Muestra el nombre en el selector de playlists. */
	@Override
	public String toString() {
		return nombre;
	}
}
