package Taller04.wrapped;

import Taller04.dominio.Audio;

/** Guarda lo que ocurrio desde que se inicio una pista. */
public class Reproduccion {
	private Audio audio;
	private long tiempo;
	private boolean saltada;

	/** Inicia el registro de una pista. */
	public Reproduccion(Audio audio) {
		this.audio = audio;
	}

	/** Suma los microsegundos que realmente avanzaron. */
	public void sumarTiempo(long microsegundos) {
		tiempo += microsegundos;
	}

	/** Marca que el usuario paso a la siguiente pista antes del final. */
	public void marcarSalto() {
		saltada = true;
	}

	/** Entrega los datos al visitante usando el tipo real del audio. */
	public void aceptar(VisitanteAudio visitante) {
		audio.aceptar(visitante, tiempo, saltada);
	}
}
