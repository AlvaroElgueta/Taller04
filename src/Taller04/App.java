// Integrante1: Alvaro Elgueta - Rut: 21.806.097-8 - Carrera: ICCI
// Integrante2: Catalina Fica - Rut: 21.779.663-6 - Carrera: ICCI

package Taller04;

import java.io.File;
import java.io.FileNotFoundException;
import java.util.Scanner;

import javax.swing.SwingUtilities;

import Taller04.gui.VentanaPrincipal;

/** Carga la biblioteca y abre SPOOtify. */
public class App {

	private static Scanner s;

	/** Inicia el sistema y abre la biblioteca. */
	public static void main(String[] args) {
		Sistema sistema = SistemaIMPL.getInstancia();
		String aviso = cargarBiblioteca(sistema);
		SwingUtilities.invokeLater(() -> new VentanaPrincipal(sistema, aviso).setVisible(true));
	}

	/** Lee la biblioteca y devuelve un aviso si no se pudo cargar completa. */
	static String cargarBiblioteca(Sistema sistema) {
		int invalidas = 0;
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
					invalidas++;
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
					invalidas++;
				}
			}
			s.close();
		} catch (FileNotFoundException e) {
			return "No se encontro biblioteca.txt";
		}
		return invalidas == 0 ? "" : "Filas descartadas de biblioteca.txt: " + invalidas;
	}
}
