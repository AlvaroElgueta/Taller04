package Taller04.ecualizador;

import javax.sound.sampled.AudioFormat;

/** Ecualiza un WAV multiplicando sus tres bandas. */
public class PresetBandas implements PresetEcualizador {
	private String nombre;
	private double graves;
	private double medios;
	private double agudos;

	/** Guarda el nombre y los tres valores del preset. */
	public PresetBandas(String nombre, double graves, double medios, double agudos) {
		this.nombre = nombre;
		this.graves = graves;
		this.medios = medios;
		this.agudos = agudos;
	}

	/** Devuelve el multiplicador de graves. */
	@Override
	public double getGraves() {
		return graves;
	}

	/** Devuelve el multiplicador de medios. */
	@Override
	public double getMedios() {
		return medios;
	}

	/** Devuelve el multiplicador de agudos. */
	@Override
	public double getAgudos() {
		return agudos;
	}

	/** Separa y mezcla las bandas de cada canal usando el filtro del enunciado. */
	@Override
	public byte[] aplicar(byte[] original, AudioFormat formato) {
		if (graves == 1.0 && medios == 1.0 && agudos == 1.0) {
			return original;
		}
		byte[] resultado = original.clone();
		int canales = formato.getChannels();
		int bytesPorCuadro = formato.getFrameSize();
		double frecuencia = formato.getSampleRate();
		double kFuerte = 1 - Math.exp(-2 * Math.PI * 250 / frecuencia);
		double kLeve = 1 - Math.exp(-2 * Math.PI * 4000 / frecuencia);
		double[] suaveFuerte = new double[canales];
		double[] suaveLeve = new double[canales];

		for (int i = 0; i + bytesPorCuadro <= original.length; i += bytesPorCuadro) {
			for (int canal = 0; canal < canales; canal++) {
				int j = i + canal * 2;
				short muestra = (short) ((original[j + 1] << 8) | (original[j] & 0xFF));
				suaveFuerte[canal] += kFuerte * (muestra - suaveFuerte[canal]);
				suaveLeve[canal] += kLeve * (muestra - suaveLeve[canal]);
				double parteGrave = suaveFuerte[canal];
				double parteAguda = muestra - suaveLeve[canal];
				double parteMedia = muestra - parteGrave - parteAguda;
				double mezcla = parteGrave * graves + parteMedia * medios + parteAguda * agudos;
				int valor = (int) Math.round(Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, mezcla)));
				resultado[j] = (byte) valor;
				resultado[j + 1] = (byte) (valor >> 8);
			}
		}
		return resultado;
	}

	/** Muestra el nombre del preset en el selector. */
	@Override
	public String toString() {
		return nombre;
	}
}
