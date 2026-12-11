package Taller04.reproductor;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;

import javax.sound.sampled.AudioFileFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.UnsupportedAudioFileException;

import Taller04.dominio.Audio;
import Taller04.dominio.Cancion;

/** Maneja el orden de una playlist o el recorrido de la biblioteca. */
class ColaReproduccion {
	private ArrayList<Audio> recorrido = new ArrayList<>();
	private ArrayList<Cancion> pendientes = new ArrayList<>();
	private ArrayList<Cancion> historial = new ArrayList<>();
	private ModoReproduccion modo = ModoReproduccion.NORMAL;
	private Random azar = new Random();
	private boolean playlist;
	private boolean repetir;
	private int posicion = -1;
	private int indicePendiente = -1;

	/** Inicia la cola sin un audio seleccionado. */
	ColaReproduccion() {
	}

	/** Prepara el recorrido de un audio de biblioteca. */
	ColaReproduccion(ArrayList<Audio> audios, Audio primero, boolean repetir) {
		recorrido = new ArrayList<>(audios);
		posicion = recorrido.indexOf(primero);
		if (posicion == -1) {
			recorrido.add(primero);
			posicion = recorrido.size() - 1;
		}
		this.repetir = repetir;
	}

	/** Prepara una playlist con todas sus canciones pendientes. */
	ColaReproduccion(ArrayList<Cancion> canciones, ModoReproduccion modo) {
		playlist = true;
		pendientes = new ArrayList<>(canciones);
		this.modo = modo;
	}

	/** Cambia como se elige la siguiente cancion pendiente. */
	void cambiarModo(ModoReproduccion modo) {
		this.modo = modo;
	}

	/** Indica si se puede avanzar. */
	boolean tieneSiguiente() {
		if (playlist) {
			return posicion + 1 < historial.size() || !pendientes.isEmpty();
		}
		return !recorrido.isEmpty() && (repetir || posicion + 1 < recorrido.size());
	}

	/** Indica si se puede volver a un audio anterior. */
	boolean tieneAnterior() {
		return posicion > 0;
	}

	/** Indica si debe avanzar sin esperar al boton Siguiente. */
	boolean avanzaSola() {
		return (playlist || repetir) && tieneSiguiente();
	}

	/** Elige el siguiente audio sin mover la posicion todavia. */
	Audio siguiente() {
		if (!tieneSiguiente()) {
			return null;
		}
		if (!playlist) {
			return recorrido.get((posicion + 1) % recorrido.size());
		}
		if (posicion + 1 < historial.size()) {
			return historial.get(posicion + 1);
		}
		indicePendiente = elegirPendiente();
		return pendientes.get(indicePendiente);
	}

	/** Mueve la posicion cuando el siguiente audio ya se pudo abrir. */
	void confirmarSiguiente() {
		if (playlist) {
			if (posicion + 1 == historial.size()) {
				historial.add(pendientes.remove(indicePendiente));
			}
			posicion++;
		} else {
			posicion = (posicion + 1) % recorrido.size();
		}
	}

	/** Mira el audio anterior sin cambiar la posicion actual. */
	Audio anterior() {
		if (!tieneAnterior()) {
			return null;
		}
		if (playlist) {
			return historial.get(posicion - 1);
		}
		return recorrido.get(posicion - 1);
	}

	/** Retrocede cuando se pudo abrir el audio anterior. */
	void confirmarAnterior() {
		posicion--;
	}

	/** Elige un indice solo entre las canciones que faltan. */
	private int elegirPendiente() {
		switch (modo) {
		case ALEATORIO: {
			return azar.nextInt(pendientes.size());
		}
		case DURACION: {
			int indice = 0;
			long menor = duracion(pendientes.get(0));
			for (int i = 1; i < pendientes.size(); i++) {
				long duracionActual = duracion(pendientes.get(i));
				if (duracionActual < menor) {
					menor = duracionActual;
					indice = i;
				}
			}
			return indice;
		}
		default:
			return 0;
		}
	}

	/** Lee la duracion sin abrir una linea de reproduccion. */
	private long duracion(Cancion cancion) {
		try {
			AudioFileFormat formato = AudioSystem.getAudioFileFormat(new File(cancion.getRutaSonido()));
			int cuadros = formato.getFrameLength();
			float frecuencia = formato.getFormat().getFrameRate();
			if (cuadros > 0 && frecuencia > 0) {
				return Math.round(cuadros * 1_000_000.0 / frecuencia);
			}
		} catch (UnsupportedAudioFileException | IOException e) {
			return Long.MAX_VALUE;
		}
		return Long.MAX_VALUE;
	}
}
