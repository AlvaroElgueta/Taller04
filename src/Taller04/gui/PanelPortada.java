package Taller04.gui;

import java.awt.BorderLayout;
import java.awt.Graphics;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.UIManager;

/** Muestra la portada o un icono de Swing cuando no se puede cargar la imagen. */
public class PanelPortada extends JPanel {
	private static final long serialVersionUID = 1L;
	private BufferedImage imagen;
	private JLabel sinPortada = new JLabel("Sin portada", UIManager.getIcon("FileView.fileIcon"),
			SwingConstants.CENTER);

	/** Configura el espacio para la portada. */
	public PanelPortada() {
		setLayout(new BorderLayout());
		add(sinPortada, BorderLayout.CENTER);
	}

	/** Intenta leer la imagen sin dejar la portada anterior. */
	public void cargarPortada(String ruta) {
		imagen = null;
		if (!ruta.isEmpty()) {
			try {
				File archivo = new File(ruta);
				if (archivo.isFile()) {
					imagen = ImageIO.read(archivo);
				}
			} catch (IOException e) {
				imagen = null;
			}
		}
		sinPortada.setVisible(imagen == null);
		repaint();
	}

	/** Dibuja la imagen ajustando su proporcion al panel. */
	@Override
	protected void paintComponent(Graphics g) {
		super.paintComponent(g);
		if (imagen == null) {
			return;
		}
		int ancho = getWidth();
		int alto = getHeight();
		double escala = Math.min((double) ancho / imagen.getWidth(), (double) alto / imagen.getHeight());
		int w = (int) (imagen.getWidth() * escala);
		int h = (int) (imagen.getHeight() * escala);
		g.drawImage(imagen, (ancho - w) / 2, (alto - h) / 2, w, h, this);
	}
}
