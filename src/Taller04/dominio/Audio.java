package Taller04.dominio;

import java.util.Locale;

import Taller04.wrapped.VisitanteAudio;

/** Datos que comparten las canciones y los episodios. */
public abstract class Audio {

	private String titulo;
	private String rutaSonido;
	private String rutaPortada;

	/** Guarda el titulo y las rutas del audio. */
	protected Audio(String titulo, String rutaSonido, String rutaPortada) {
		this.titulo = titulo;
		this.rutaSonido = rutaSonido;
		this.rutaPortada = rutaPortada;
	}

	/** Devuelve el titulo del audio. */
	public String getTitulo() {
		return titulo;
	}

	/** Devuelve la ruta del archivo de sonido. */
	public String getRutaSonido() {
		return rutaSonido;
	}

	/** Devuelve la ruta de la portada, o vacio si no tiene. */
	public String getRutaPortada() {
		return rutaPortada;
	}

	/** Comprueba si el titulo contiene el texto buscado. */
	public boolean coincideCon(String consulta) {
		return titulo.toLowerCase(Locale.ROOT).contains(consulta);
	}

	/** Entrega los datos de reproduccion al visitante. */
	public abstract void aceptar(VisitanteAudio visitante, long tiempo, boolean saltada);
}
