package Taller04.factory;

import Taller04.dominio.Audio;
import Taller04.dominio.Cancion;
import Taller04.dominio.EpisodioPodcast;

/** Crea la subclase de audio que indica el archivo. */
public class FactoryAudio {

	/** Retorna el audio de la fila, o null si sus datos no son validos. */
	public static Audio crearAudio(String tipo, String titulo, String artistaOPodcast, String extra,
			String rutaSonido, String rutaPortada) {
		if (titulo.isEmpty() || artistaOPodcast.isEmpty() || extra.isEmpty() || rutaSonido.isEmpty()) {
			return null;
		}
		if (tipo.equalsIgnoreCase("cancion")) {
			return new Cancion(titulo, artistaOPodcast, extra, rutaSonido, rutaPortada);
		} else if (tipo.equalsIgnoreCase("podcast")) {
			try {
				int numeroEpisodio = Integer.parseInt(extra);
				if (numeroEpisodio > 0) {
					return new EpisodioPodcast(titulo, artistaOPodcast, numeroEpisodio, rutaSonido, rutaPortada);
				}
			} catch (NumberFormatException e) {
				return null;
			}
		}
		return null;
	}
}
