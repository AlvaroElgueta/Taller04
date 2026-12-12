package Taller04.dominio;

import Taller04.wrapped.VisitanteAudio;

/** Representa un episodio perteneciente a un podcast. */
public class EpisodioPodcast extends Audio {

	private String nombrePodcast;
	private int numeroEpisodio;

	/** Guarda el nombre del podcast y el numero del episodio. */
	public EpisodioPodcast(String titulo, String nombrePodcast, int numeroEpisodio,
			String rutaSonido, String rutaPortada) {
		super(titulo, rutaSonido, rutaPortada);
		this.nombrePodcast = nombrePodcast;
		this.numeroEpisodio = numeroEpisodio;
	}

	/** Devuelve el podcast al que pertenece el episodio. */
	public String getNombrePodcast() {
		return nombrePodcast;
	}

	/** Devuelve el numero del episodio dentro del podcast. */
	public int getNumeroEpisodio() {
		return numeroEpisodio;
	}

	/** Permite al visitante registrar este episodio. */
	@Override
	public void aceptar(VisitanteAudio visitante, long tiempo, boolean saltada) {
		visitante.visitar(this, tiempo, saltada);
	}

	/** Muestra la informacion del episodio en la biblioteca. */
	@Override
	public String toString() {
		return "Podcast: " + nombrePodcast + " | Episodio " + numeroEpisodio + " | " + getTitulo();
	}
}
