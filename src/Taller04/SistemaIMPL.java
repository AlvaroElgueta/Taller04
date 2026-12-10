package Taller04;

import java.util.ArrayList;
import java.util.Locale;

import Taller04.dominio.Audio;
import Taller04.factory.FactoryAudio;
import Taller04.reproductor.Reproductor;

/** Guarda las canciones y los episodios de la biblioteca. */
public class SistemaIMPL implements Sistema {

	private static SistemaIMPL instancia;
	private ArrayList<Audio> biblioteca = new ArrayList<>();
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

	/** Devuelve el reproductor compartido por la interfaz. */
	@Override
	public Reproductor getReproductor() {
		return reproductor;
	}
}
