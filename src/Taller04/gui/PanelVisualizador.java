package Taller04.gui;

import java.awt.Graphics;
import java.util.ArrayList;

import javax.swing.JPanel;

/** Dibuja los decibeles de los ultimos cinco segundos de audio. */
public class PanelVisualizador extends JPanel {
	private static final long serialVersionUID = 1L;
	private static final long VENTANA = 5_000_000;
	private ArrayList<Long> tiempos = new ArrayList<>();
	private ArrayList<Double> decibeles = new ArrayList<>();

	/** Agrega una muestra y descarta las que ya quedan fuera del grafico. */
	public void agregarMuestra(long posicion, double nivel) {
		if (!tiempos.isEmpty()) {
			long anterior = tiempos.get(tiempos.size() - 1);
			if (posicion == anterior) {
				return;
			}
			if (posicion < anterior) {
				reiniciar();
			}
		}

		while (!tiempos.isEmpty() && posicion - tiempos.get(0) > VENTANA) {
			tiempos.remove(0);
			decibeles.remove(0);
		}
		tiempos.add(posicion);
		decibeles.add(nivel);
		repaint();
	}

	/** Limpia los valores cuando empieza otro audio. */
	public void reiniciar() {
		tiempos.clear();
		decibeles.clear();
		repaint();
	}

	/** Dibuja los ejes y une las muestras del historial. */
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		int izquierda = 30;
		int derecha = getWidth() - 10;
		int arriba = 24;
		int abajo = getHeight() - 36;
		if (derecha <= izquierda || abajo <= arriba) {
			return;
		}

		g.setColor(getForeground());
		g.drawLine(izquierda, arriba, izquierda, abajo);
		g.drawLine(izquierda, abajo, derecha, abajo);
		g.drawString("dB", 5, 13);
		g.drawString("0", 13, arriba + 4);
		g.drawString("-30", 5, (arriba + abajo) / 2 + 4);
		g.drawString("-60", 5, abajo + 4);
		g.drawString("-5", izquierda - 4, abajo + 14);
		g.drawString("0", derecha - 4, abajo + 14);
		g.drawString("Tiempo (s)", izquierda, abajo + 29);

		if (tiempos.isEmpty()) {
			return;
		}
		long ultimoTiempo = tiempos.get(tiempos.size() - 1);
		int xAnterior = 0;
		int yAnterior = 0;
		for (int i = 0; i < tiempos.size(); i++) {
			int x = derecha - (int) ((ultimoTiempo - tiempos.get(i)) * (derecha - izquierda) / VENTANA);
			int y = arriba + (int) Math.round((-decibeles.get(i) / 60.0) * (abajo - arriba));
			if (i == 0) {
				g.fillRect(x, y, 2, 2);
			} else {
				g.drawLine(xAnterior, yAnterior, x, y);
			}
			xAnterior = x;
			yAnterior = y;
		}
	}
}
