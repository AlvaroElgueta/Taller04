package Taller04.reproductor;

import java.io.File;
import java.io.IOException;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import Taller04.dominio.Audio;

/** Maneja el audio actual y su posicion sin depender de Swing. */
public class Reproductor {

	private Clip clip;
	private boolean cerrado;

	/** Inicia el audio seleccionado o devuelve un mensaje de error. */
	public String reproducir(Audio audio) {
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
			nuevo.start();
			clip = nuevo;
		}
		return null;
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
