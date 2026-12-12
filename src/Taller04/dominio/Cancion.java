package Taller04.dominio;

import java.util.Locale;

import Taller04.wrapped.VisitanteAudio;

/** Representa una cancion de la biblioteca. */
public class Cancion extends Audio {

	private String artista;
	private String genero;

	/** Guarda los datos de la cancion. */
	public Cancion(String titulo, String artista, String genero, String rutaSonido, String rutaPortada) {
		super(titulo, rutaSonido, rutaPortada);
		this.artista = artista;
		this.genero = genero;
	}

	/** Devuelve el artista de la cancion. */
	public String getArtista() {
		return artista;
	}

	/** Devuelve el genero de la cancion. */
	public String getGenero() {
		return genero;
	}

	/** Comprueba el titulo, el artista y el genero de la cancion. */
	@Override
	public boolean coincideCon(String consulta) {
		return super.coincideCon(consulta) || artista.toLowerCase(Locale.ROOT).contains(consulta)
				|| genero.toLowerCase(Locale.ROOT).contains(consulta);
	}

	/** Permite al visitante registrar esta cancion. */
	@Override
	public void aceptar(VisitanteAudio visitante, long tiempo, boolean saltada) {
		visitante.visitar(this, tiempo, saltada);
	}

	/** Muestra la informacion de la cancion en la biblioteca. */
	@Override
	public String toString() {
		return "Cancion: " + getTitulo() + " | " + artista + " | " + genero;
	}
}
