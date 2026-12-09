package Taller04.dominio;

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

	/** Muestra la informacion de la cancion en la biblioteca. */
	@Override
	public String toString() {
		return "Cancion: " + getTitulo() + " | " + artista + " | " + genero;
	}
}
