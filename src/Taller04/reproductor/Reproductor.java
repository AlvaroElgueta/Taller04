package Taller04.reproductor;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;

import Taller04.dominio.Audio;
import Taller04.dominio.EpisodioPodcast;
import Taller04.dominio.Playlist;
import Taller04.ecualizador.PresetBandas;
import Taller04.ecualizador.PresetEcualizador;
import Taller04.wrapped.EstadisticasWrapped;
import Taller04.wrapped.Reproduccion;

/** Maneja el audio actual y su posicion sin depender de Swing. */
public class Reproductor {

	private ClipPreparado preparado;
	private boolean cerrado;
	private Audio audioActual;
	private ColaReproduccion cola = new ColaReproduccion();
	private boolean finAtendido;
	private PresetEcualizador preset = new PresetBandas("Flat", 1.0, 1.0, 1.0);
	private ArrayList<Reproduccion> historial = new ArrayList<>();
	private Reproduccion reproduccionActual;
	private long posicionRegistrada;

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

	/** Abre el siguiente audio por accion del usuario. */
	public String siguiente() {
		return avanzar(true);
	}

	/** Avanza por fin de pista sin registrar un salto. */
	public String avanzarAutomaticamente() {
		return avanzar(false);
	}

	/** Abre la siguiente pista y registra solo los saltos manuales exitosos. */
	private String avanzar(boolean manual) {
		Audio audio = cola.siguiente();
		if (audio == null) {
			return "No hay un audio siguiente";
		}
		Reproduccion saltada = manual ? obtenerSalto() : null;
		return abrirAudio(audio, cola::confirmarSiguiente, saltada);
	}

	/** Obtiene la reproduccion que aun no ha terminado. */
	private synchronized Reproduccion obtenerSalto() {
		Clip clip = obtenerClip();
		if (clip != null && clip.getFramePosition() < clip.getFrameLength()) {
			return reproduccionActual;
		}
		return null;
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
		return abrirAudio(audio, alAbrir, null);
	}

	/** Cierra el registro anterior al cambiar de pista. */
	private String abrirAudio(Audio audio, Runnable alAbrir, Reproduccion saltada) {
		File archivo = new File(audio.getRutaSonido());
		if (!archivo.isFile()) {
			return "No se encontro el audio: " + audio.getRutaSonido();
		}
		ClipPreparado nuevo;
		try {
			nuevo = prepararClip(archivo, getPreset());
		} catch (UnsupportedAudioFileException e) {
			return "Formato de audio no compatible";
		} catch (LineUnavailableException | IllegalArgumentException e) {
			return "No se pudo abrir la salida de audio para ese archivo";
		} catch (IOException e) {
			return "No se pudo leer el archivo de sonido";
		}
		synchronized (this) {
			if (cerrado) {
				nuevo.getClip().close();
				return "El reproductor esta cerrado";
			}
			liberarClip();
			if (saltada != null) {
				saltada.marcarSalto();
			}
			preparado = nuevo;
			audioActual = audio;
			iniciarRegistro();
			finAtendido = false;
			alAbrir.run();
			nuevo.getClip().start();
		}
		return null;
	}

	/** Abre el WAV original y aplica el preset solo si se pueden procesar sus muestras. */
	private ClipPreparado prepararClip(File archivo, PresetEcualizador actual)
			throws UnsupportedAudioFileException, IOException, LineUnavailableException {
		Clip nuevo = AudioSystem.getClip();
		byte[] procesado = null;
		try (AudioInputStream entrada = AudioSystem.getAudioInputStream(archivo)) {
			AudioFormat formato = entrada.getFormat();
			if (formato.getEncoding().equals(AudioFormat.Encoding.PCM_SIGNED)
					&& formato.getSampleSizeInBits() == 16 && !formato.isBigEndian()
					&& (formato.getChannels() == 1 || formato.getChannels() == 2)
					&& formato.getFrameSize() == formato.getChannels() * 2 && formato.getSampleRate() > 0) {
				byte[] original = entrada.readAllBytes();
				procesado = actual.aplicar(original, formato);
				nuevo.open(formato, procesado, 0, procesado.length);
			} else {
				nuevo.open(entrada);
			}
		} catch (UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException e) {
			nuevo.close();
			throw e;
		}
		return new ClipPreparado(nuevo, procesado);
	}

	/** Devuelve el preset elegido. */
	public synchronized PresetEcualizador getPreset() {
		return preset;
	}

	/** Cambia el preset y conserva la posicion y la pausa del clip actual. */
	public String cambiarPreset(PresetEcualizador nuevoPreset) {
		Audio audio;
		synchronized (this) {
			if (cerrado) {
				return "El reproductor esta cerrado";
			}
			if (preset == nuevoPreset) {
				return null;
			}
			if (preparado == null) {
				preset = nuevoPreset;
				return null;
			}
			audio = audioActual;
		}

		ClipPreparado nuevo;
		try {
			nuevo = prepararClip(new File(audio.getRutaSonido()), nuevoPreset);
		} catch (UnsupportedAudioFileException | IOException | LineUnavailableException | IllegalArgumentException e) {
			return "No se pudo cambiar el preset del audio";
		}
		synchronized (this) {
			if (cerrado || audioActual != audio) {
				nuevo.getClip().close();
				return "El audio actual cambio";
			}
			Clip clip = preparado.getClip();
			boolean estabaSonando = clip.isRunning();
			clip.stop();
			int posicion = clip.getFramePosition();
			actualizarTiempo(clip);
			clip.close();
			preparado = nuevo;
			clip = nuevo.getClip();
			preset = nuevoPreset;
			clip.setFramePosition(Math.min(posicion, clip.getFrameLength()));
			posicionRegistrada = clip.getMicrosecondPosition();
			if (estabaSonando && clip.getFramePosition() < clip.getFrameLength()) {
				clip.start();
			}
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
		Clip clip = obtenerClip();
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
		Clip clip = obtenerClip();
		if (clip == null) {
			return;
		}
		if (clip.isRunning()) {
			clip.stop();
			actualizarTiempo(clip);
		} else {
			if (clip.getFramePosition() >= clip.getFrameLength()) {
				actualizarTiempo(clip);
				clip.setFramePosition(0);
				iniciarRegistro();
				finAtendido = false;
			}
			clip.start();
		}
	}

	/** Indica si el clip esta reproduciendose. */
	public synchronized boolean estaReproduciendo() {
		Clip clip = obtenerClip();
		return clip != null && clip.isRunning();
	}

	/** Devuelve la posicion del clip en microsegundos. */
	public synchronized long getPosicion() {
		Clip clip = obtenerClip();
		return clip == null ? 0 : clip.getMicrosecondPosition();
	}

	/** Devuelve la duracion del clip en microsegundos. */
	public synchronized long getDuracion() {
		Clip clip = obtenerClip();
		return clip == null ? 0 : clip.getMicrosecondLength();
	}

	/** Devuelve los decibeles del audio que suena o NaN si no se puede graficar. */
	public synchronized double obtenerDecibeles() {
		return preparado == null ? Double.NaN : preparado.obtenerDecibeles();
	}

	/** Registra una nueva escucha al comenzar desde el inicio. */
	private void iniciarRegistro() {
		reproduccionActual = new Reproduccion(audioActual);
		historial.add(reproduccionActual);
		posicionRegistrada = 0;
	}

	/** Acumula solo el avance del clip desde la ultima medicion. */
	private void actualizarTiempo(Clip clip) {
		if (clip != null && reproduccionActual != null) {
			long posicion = clip.getMicrosecondPosition();
			if (posicion > posicionRegistrada) {
				reproduccionActual.sumarTiempo(posicion - posicionRegistrada);
			}
			posicionRegistrada = posicion;
		}
	}

	/** Actualiza los minutos y calcula el Wrapped visitando el historial. */
	public synchronized String obtenerWrapped() {
		actualizarTiempo(obtenerClip());
		EstadisticasWrapped estadisticas = new EstadisticasWrapped();
		for (int i = 0; i < historial.size(); i++) {
			historial.get(i).aceptar(estadisticas);
		}
		return estadisticas.mostrarResumen();
	}

	/** Obtiene el clip actual si hay un audio abierto. */
	private Clip obtenerClip() {
		return preparado == null ? null : preparado.getClip();
	}

	/** Cierra el reproductor al salir de la ventana. */
	public synchronized void cerrar() {
		cerrado = true;
		liberarClip();
		audioActual = null;
	}

	/** Detiene el clip anterior y libera la linea de audio. */
	private void liberarClip() {
		Clip clip = obtenerClip();
		if (clip != null) {
			clip.stop();
			actualizarTiempo(clip);
			clip.close();
			preparado = null;
		}
	}
}
