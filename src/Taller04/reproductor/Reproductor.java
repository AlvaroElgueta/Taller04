package Taller04.reproductor;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import Taller04.dominio.Audio;
import Taller04.dominio.EpisodioPodcast;
import Taller04.dominio.Playlist;

/** Maneja el audio actual y su posicion sin depender de Swing. */
public class Reproductor {

	private Clip clip;
	private boolean cerrado;
	private Audio audioActual;
	private ColaReproduccion cola = new ColaReproduccion();
	private boolean finAtendido;

	/** Inicia el audio seleccionado en la biblioteca. */
	public String reproducir(Audio audio, ArrayList<Audio> recorrido) {
		ColaReproduccion nueva = new ColaReproduccion(recorrido, audio, audio instanceof EpisodioPodcast);
		return abrirAudio(audio, () -> cola = nueva);
	}

	/** Inicia la playlist con el modo seleccionado. */
	public String reproducirPlaylist(Playlist playlist, ModoReproduccion modo) {
		ColaReproduccion nueva = new ColaReproduccion(playlist.getCanciones(), modo);
		Audio audio = nueva.siguiente();
		if (audio == null) {
			return "La playlist no tiene canciones";
		}
		return abrirAudio(audio, () -> {
			nueva.confirmarSiguiente();
			cola = nueva;
		});
	}

	/** Abre el siguiente audio de la cola actual. */
	public String siguiente() {
		Audio audio = cola.siguiente();
		if (audio == null) {
			return "No hay un audio siguiente";
		}
		return abrirAudio(audio, cola::confirmarSiguiente);
	}

	/** Abre el audio anterior de la cola actual. */
	public String anterior() {
		Audio audio = cola.anterior();
		if (audio == null) {
			return "No hay un audio anterior";
		}
		return abrirAudio(audio, cola::confirmarAnterior);
	}

	/** Cambia el audio y la posicion de la cola solo si se pudo abrir el archivo. */
	private String abrirAudio(Audio audio, Runnable alAbrir) {
		File archivo = new File(audio.getRutaSonido());
		if (!archivo.isFile()) {
			return "No se encontro el audio: " + audio.getRutaSonido();
		}
		Clip nuevo = null;
		try (AudioInputStream entrada = AudioSystem.getAudioInputStream(archivo)) {
			nuevo = AudioSystem.getClip();
			nuevo.open(entrada);
		} catch (UnsupportedAudioFileException e) {
			return "Formato de audio no compatible";
		} catch (LineUnavailableException | IllegalArgumentException e) {
			if (nuevo != null) {
				nuevo.close();
			}
			return "No se pudo abrir la salida de audio para ese archivo";
		} catch (IOException e) {
			if (nuevo != null) {
				nuevo.close();
			}
			return "No se pudo leer el archivo de sonido";
		}
		synchronized (this) {
			if (cerrado) {
				nuevo.close();
				return "El reproductor esta cerrado";
			}
			liberarClip();
			clip = nuevo;
			audioActual = audio;
			finAtendido = false;
			alAbrir.run();
			clip.start();
		}
		return null;
	}

	/** Devuelve el audio abierto en el reproductor. */
	public synchronized Audio getAudioActual() {
		return audioActual;
	}

	/** Indica si se puede avanzar al siguiente audio. */
	public synchronized boolean tieneSiguiente() {
		return cola.tieneSiguiente();
	}

	/** Indica si se puede regresar al audio anterior. */
	public synchronized boolean tieneAnterior() {
		return cola.tieneAnterior();
	}

	/** Cambia el modo sin interrumpir el audio actual. */
	public synchronized void cambiarModo(ModoReproduccion modo) {
		cola.cambiarModo(modo);
	}

	/** Detecta una sola vez que termino el audio y corresponde avanzar. */
	public synchronized boolean debeAvanzar() {
		if (clip == null || clip.isRunning() || finAtendido || !cola.avanzaSola()) {
			return false;
		}
		if (clip.getFrameLength() > 0 && clip.getFramePosition() >= clip.getFrameLength()) {
			finAtendido = true;
			return true;
		}
		return false;
	}

	/** Pausa sin perder la posicion o continua desde donde quedo. */
	public synchronized void pausarOReanudar() {
		if (clip == null) {
			return;
		}
		if (clip.isRunning()) {
			clip.stop();
		} else {
			if (clip.getFramePosition() >= clip.getFrameLength()) {
				clip.setFramePosition(0);
				finAtendido = false;
			}
			clip.start();
		}
	}

	/** Indica si el clip esta reproduciendose. */
	public synchronized boolean estaReproduciendo() {
		return clip != null && clip.isRunning();
	}

	/** Devuelve la posicion del clip en microsegundos. */
	public synchronized long getPosicion() {
		return clip == null ? 0 : clip.getMicrosecondPosition();
	}

	/** Devuelve la duracion del clip en microsegundos. */
	public synchronized long getDuracion() {
		return clip == null ? 0 : clip.getMicrosecondLength();
	}

	/** Cierra el reproductor al salir de la ventana. */
	public synchronized void cerrar() {
		cerrado = true;
		liberarClip();
		audioActual = null;
	}

	/** Detiene el clip anterior y libera la linea de audio. */
	private void liberarClip() {
		if (clip != null) {
			clip.stop();
			clip.close();
			clip = null;
		}
	}
}
