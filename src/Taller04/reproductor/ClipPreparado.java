package Taller04.reproductor;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.Clip;

/** Guarda la salida de audio y las muestras que se mandaron al clip. */
class ClipPreparado {
	private Clip clip;
	private byte[] muestras;

	/** Guarda el clip junto con sus muestras PCM si estan disponibles. */
	ClipPreparado(Clip clip, byte[] muestras) {
		this.clip = clip;
		this.muestras = muestras;
	}

	/** Devuelve el clip de reproduccion. */
	Clip getClip() {
		return clip;
	}

	/** Obtiene el nivel de audio actual solo mientras suena. */
	double obtenerDecibeles() {
		if (muestras == null || !clip.isRunning()) {
			return Double.NaN;
		}
		return calcularDecibeles(muestras, clip.getFormat(), clip.getFramePosition());
	}

	/** Calcula el nivel RMS de los siguientes 30 ms de muestras. */
	static double calcularDecibeles(byte[] muestras, AudioFormat formato, int cuadro) {
		int bytesPorCuadro = formato.getFrameSize();
		long inicio = (long) cuadro * bytesPorCuadro;
		if (inicio < 0 || inicio >= muestras.length) {
			return Double.NaN;
		}
		int cuadros = Math.max(1, Math.round(formato.getSampleRate() * 0.03f));
		int fin = (int) Math.min(muestras.length, inicio + (long) cuadros * bytesPorCuadro);
		double suma = 0;
		int cantidad = 0;
		for (int i = (int) inicio; i < fin - 1; i += 2) {
			short muestra = (short) ((muestras[i + 1] << 8) | (muestras[i] & 0xFF));
			suma += (double) muestra * muestra;
			cantidad++;
		}
		if (cantidad == 0 || suma == 0) {
			return -60.0;
		}
		double rms = Math.sqrt(suma / cantidad);
		return Math.max(-60.0, 20 * Math.log10(rms / 32768.0));
	}
}
