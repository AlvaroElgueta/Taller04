package Taller04.wrapped;

import Taller04.dominio.Cancion;
import Taller04.dominio.EpisodioPodcast;

/** Define que hace Wrapped con cada tipo de audio. */
public interface VisitanteAudio {
	/** Cuenta los datos de una cancion. */
	void visitar(Cancion cancion, long tiempo, boolean saltada);

	/** Cuenta los datos de un episodio. */
	void visitar(EpisodioPodcast episodio, long tiempo, boolean saltada);
}
