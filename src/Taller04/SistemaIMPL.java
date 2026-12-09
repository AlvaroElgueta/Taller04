package Taller04;

import java.util.ArrayList;

import Taller04.dominio.Audio;
import Taller04.factory.FactoryAudio;

/** Guarda las canciones y los episodios de la biblioteca. */
public class SistemaIMPL implements Sistema {

	private ArrayList<Audio> biblioteca = new ArrayList<>();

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
}
