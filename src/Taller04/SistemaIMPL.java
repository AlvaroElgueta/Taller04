package Taller04;

import java.util.ArrayList;
import java.util.Locale;

import Taller04.dominio.Audio;
import Taller04.dominio.Cancion;
import Taller04.dominio.EpisodioPodcast;
import Taller04.dominio.Playlist;
import Taller04.factory.FactoryAudio;
import Taller04.reproductor.Reproductor;

/** Guarda las canciones y los episodios de la biblioteca. */
public class SistemaIMPL implements Sistema {

	private static SistemaIMPL instancia;
	private ArrayList<Audio> biblioteca = new ArrayList<>();
	private ArrayList<Playlist> playlists = new ArrayList<>();
	private Reproductor reproductor = new Reproductor();

	/** Evita crear otro sistema desde las ventanas. */
	private SistemaIMPL() {
	}

	/** Retorna la unica instancia del sistema. */
	public static SistemaIMPL getInstancia() {
		if (instancia == null) {
			instancia = new SistemaIMPL();
		}
		return instancia;
	}

	/** Pide el audio a la fabrica y lo guarda si se pudo crear. */
	@Override
	public boolean agregarAudio(String tipo, String titulo, String artistaOPodcast, String extra,
			String rutaSonido, String rutaPortada) {
		Audio audio = FactoryAudio.crearAudio(tipo, titulo, artistaOPodcast, extra, rutaSonido, rutaPortada);
		if (audio == null) {
			return false;
		}
		biblioteca.add(audio);
		return true;
	}

	/** Devuelve una copia de la lista de audios. */
	@Override
	public ArrayList<Audio> obtenerBiblioteca() {
		return new ArrayList<>(biblioteca);
	}

	/** Filtra sin cambiar el orden de la biblioteca. */
	@Override
	public ArrayList<Audio> buscarAudios(String consulta) {
		ArrayList<Audio> resultados = new ArrayList<>();
		String texto = consulta.trim().toLowerCase(Locale.ROOT);
		for (int i = 0; i < biblioteca.size(); i++) {
			Audio audio = biblioteca.get(i);
			if (audio.coincideCon(texto)) {
				resultados.add(audio);
			}
		}
		return resultados;
	}

	/** Valida el nombre y guarda la playlist nueva. */
	@Override
	public Playlist crearPlaylist(String nombre) {
		nombre = nombre.trim();
		if (nombre.isEmpty()) {
			return null;
		}
		Playlist playlist = new Playlist(nombre);
		playlists.add(playlist);
		return playlist;
	}

	/** Devuelve una copia de la lista de playlists. */
	@Override
	public ArrayList<Playlist> obtenerPlaylists() {
		return new ArrayList<>(playlists);
	}

	/** No permite guardar un podcast en una playlist. */
	@Override
	public boolean agregarCancion(Playlist playlist, Audio audio) {
		if (!playlists.contains(playlist) || !(audio instanceof Cancion)) {
			return false;
		}
		playlist.agregarCancion((Cancion) audio);
		return true;
	}

	/** Separa las canciones de los episodios del mismo podcast. */
	@Override
	public ArrayList<Audio> obtenerRecorrido(Audio audio) {
		ArrayList<Audio> recorrido = new ArrayList<>();
		if (audio instanceof EpisodioPodcast) {
			EpisodioPodcast episodio = (EpisodioPodcast) audio;
			for (int i = 0; i < biblioteca.size(); i++) {
				Audio actual = biblioteca.get(i);
				if (actual instanceof EpisodioPodcast) {
					EpisodioPodcast otro = (EpisodioPodcast) actual;
					if (otro.getNombrePodcast().equalsIgnoreCase(episodio.getNombrePodcast())) {
						int j = 0;
						while (j < recorrido.size()
								&& ((EpisodioPodcast) recorrido.get(j)).getNumeroEpisodio() <= otro.getNumeroEpisodio()) {
							j++;
						}
						recorrido.add(j, otro);
					}
				}
			}
		} else {
			for (int i = 0; i < biblioteca.size(); i++) {
				if (biblioteca.get(i) instanceof Cancion) {
					recorrido.add(biblioteca.get(i));
				}
			}
		}
		return recorrido;
	}

	/** Devuelve el reproductor compartido por la interfaz. */
	@Override
	public Reproductor getReproductor() {
		return reproductor;
	}
}
