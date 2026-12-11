package Taller04.ecualizador;

import javax.sound.sampled.AudioFormat;

/** Estrategia que procesa las muestras sin modificar el audio original. */
public interface PresetEcualizador {

	/** Devuelve el multiplicador de graves. */
	double getGraves();

	/** Devuelve el multiplicador de medios. */
	double getMedios();

	/** Devuelve el multiplicador de agudos. */
	double getAgudos();

	/** Devuelve las muestras procesadas de un WAV PCM de 16 bits. */
	byte[] aplicar(byte[] original, AudioFormat formato);
}
