package Taller04;

import java.util.ArrayList;

import Taller04.dominio.Audio;
import Taller04.dominio.Playlist;
import Taller04.reproductor.Reproductor;

/** Define las operaciones sobre la biblioteca. */
public interface Sistema {

	/** Agrega una fila valida a la biblioteca. */
	boolean agregarAudio(String tipo, String titulo, String artistaOPodcast, String extra,
			String rutaSonido, String rutaPortada);

	/** Retorna los audios cargados en el orden del archivo. */
	ArrayList<Audio> obtenerBiblioteca();

	/** Busca por titulo, artista o genero. */
	ArrayList<Audio> buscarAudios(String consulta);

	/** Crea una playlist con un nombre que no este ocupado. */
	Playlist crearPlaylist(String nombre);

	/** Devuelve las playlists creadas. */
	ArrayList<Playlist> obtenerPlaylists();

	/** Agrega el audio a la playlist si es una cancion. */
	boolean agregarCancion(Playlist playlist, Audio audio);

	/** Devuelve las canciones o episodios que se pueden recorrer desde el audio. */
	ArrayList<Audio> obtenerRecorrido(Audio audio);

	/** Devuelve el reproductor de la sesion. */
	Reproductor getReproductor();
}
