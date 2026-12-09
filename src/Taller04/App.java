// Integrante1: Alvaro Elgueta - Rut: 21.806.097-8 - Carrera: ICCI
// Integrante2: Catalina Fica - Rut: 21.779.663-6 - Carrera: ICCI

package Taller04;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.ArrayList;
import java.util.Scanner;

import Taller04.dominio.Audio;

/** Carga y muestra la biblioteca de SPOOtify. */
public class App {

	private static Scanner s;

	/** Inicia el sistema y prueba la carga del archivo. */
	public static void main(String[] args) {
		Sistema sistema = new SistemaIMPL();
		cargarBiblioteca(sistema);
		mostrarBiblioteca(sistema);
	}

	/** Lee cada linea de biblioteca.txt y avisa si no se pudo cargar. */
	private static void cargarBiblioteca(Sistema sistema) {
		try {
			s = new Scanner(new File("biblioteca.txt"), "UTF-8");
			int numeroLinea = 0;
			while (s.hasNextLine()) {
				String linea = s.nextLine();
				numeroLinea++;
				if (numeroLinea == 1 && linea.startsWith("\uFEFF")) {
					linea = linea.substring(1);
				}
				if (linea.trim().isEmpty()) {
					continue;
				}
				String[] datos = linea.split(";", -1);
				if (datos.length != 6) {
					System.out.println("Linea invalida en biblioteca.txt: " + numeroLinea);
					continue;
				}

				String tipo = datos[0].trim();
				String titulo = datos[1].trim();
				String artistaOPodcast = datos[2].trim();
				String extra = datos[3].trim();
				String rutaSonido = datos[4].trim();
				String rutaPortada = datos[5].trim();

				if (!sistema.agregarAudio(tipo, titulo, artistaOPodcast, extra, rutaSonido, rutaPortada)) {
					System.out.println("Linea invalida en biblioteca.txt: " + numeroLinea);
				}
			}
			s.close();
		} catch (FileNotFoundException e) {
			System.out.println("No se encontro biblioteca.txt");
		}
	}

	/** Muestra los audios que quedaron guardados. */
	private static void mostrarBiblioteca(Sistema sistema) {
		ArrayList<Audio> biblioteca = sistema.obtenerBiblioteca();
		System.out.println("=== Biblioteca SPOOtify ===");
		for (int i = 0; i < biblioteca.size(); i++) {
			System.out.println((i + 1) + ") " + biblioteca.get(i));
		}
		System.out.println("Audios cargados: " + biblioteca.size());
	}
}
