package Taller04.wrapped;

import java.util.ArrayList;

import Taller04.dominio.Cancion;
import Taller04.dominio.EpisodioPodcast;

/** Recorre el historial y calcula las cinco estadisticas. */
public class EstadisticasWrapped implements VisitanteAudio {
	private long tiempoTotal;
	private ArrayList<Cancion> canciones = new ArrayList<>();
	private ArrayList<Integer> escuchas = new ArrayList<>();
	private ArrayList<Integer> saltos = new ArrayList<>();
	private ArrayList<String> artistas = new ArrayList<>();
	private ArrayList<Integer> escuchasArtistas = new ArrayList<>();
	private ArrayList<String> generos = new ArrayList<>();
	private ArrayList<Integer> escuchasGeneros = new ArrayList<>();

	/** Registra tiempo, escuchas y saltos de canciones. */
	@Override
	public void visitar(Cancion cancion, long tiempo, boolean saltada) {
		tiempoTotal += tiempo;
		if (tiempo == 0 && !saltada) {
			return;
		}
		int indice = canciones.indexOf(cancion);
		if (indice == -1) {
			indice = canciones.size();
			canciones.add(cancion);
			escuchas.add(0);
			saltos.add(0);
		}
		if (tiempo > 0) {
			escuchas.set(indice, escuchas.get(indice) + 1);
			contarGrupo(artistas, escuchasArtistas, cancion.getArtista());
			contarGrupo(generos, escuchasGeneros, cancion.getGenero());
		}
		if (saltada) {
			saltos.set(indice, saltos.get(indice) + 1);
		}
	}

	/** Al escuchar un episodio solo se suma tiempo al Wrapped. */
	@Override
	public void visitar(EpisodioPodcast episodio, long tiempo, boolean saltada) {
		tiempoTotal += tiempo;
	}

	/** Suma una escucha al artista o al genero, en orden de aparicion. */
	private void contarGrupo(ArrayList<String> nombres, ArrayList<Integer> cantidades, String nombre) {
		for (int i = 0; i < nombres.size(); i++) {
			if (nombres.get(i).equalsIgnoreCase(nombre)) {
				cantidades.set(i, cantidades.get(i) + 1);
				return;
			}
		}
		nombres.add(nombre);
		cantidades.add(1);
	}

	/** Busca el primer mayor valor sin elegir elementos con cero. */
	private int buscarMayor(ArrayList<Integer> cantidades) {
		int indice = -1;
		int mayor = 0;
		for (int i = 0; i < cantidades.size(); i++) {
			if (cantidades.get(i) > mayor) {
				mayor = cantidades.get(i);
				indice = i;
			}
		}
		return indice;
	}

	/** Devuelve el nombre de la cancion con mas escuchas o saltos. */
	private String cancionMayor(ArrayList<Integer> cantidades) {
		int indice = buscarMayor(cantidades);
		if (indice == -1) {
			return "Sin datos";
		}
		Cancion cancion = canciones.get(indice);
		return cancion.getTitulo() + " - " + cancion.getArtista();
	}

	/** Devuelve el artista o genero con mas escuchas. */
	private String grupoMayor(ArrayList<String> nombres, ArrayList<Integer> cantidades) {
		int indice = buscarMayor(cantidades);
		return indice == -1 ? "Sin datos" : nombres.get(indice);
	}

	/** Arma el texto de la pestana Wrapped. */
	public String mostrarResumen() {
		return "Minutos reproducidos: " + String.format("%.2f", tiempoTotal / 60_000_000.0)
				+ "\nCancion mas escuchada: " + cancionMayor(escuchas)
				+ "\nCancion mas saltada: " + cancionMayor(saltos)
				+ "\nArtista mas escuchado: " + grupoMayor(artistas, escuchasArtistas)
				+ "\nGenero favorito: " + grupoMayor(generos, escuchasGeneros);
	}
}
