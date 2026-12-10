package Taller04.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import Taller04.Sistema;
import Taller04.dominio.Audio;
import Taller04.reproductor.Reproductor;

/** Biblioteca y controles basicos del reproductor. */
public class VentanaPrincipal extends JFrame {
	private static final long serialVersionUID = 1L;
	private Sistema sistema;
	private Reproductor reproductor;
	private JTextField busqueda = new JTextField();
	private DefaultListModel<Audio> modelo = new DefaultListModel<>();
	private JList<Audio> lista = new JList<>(modelo);
	private JLabel avisoBiblioteca = new JLabel(" ");
	private JLabel actual = new JLabel("Ningun audio en reproduccion");
	private JLabel aviso = new JLabel(" ");
	private JProgressBar progreso = new JProgressBar(0, 100);
	private JButton reproducir = new JButton("Reproducir");
	private JButton pausa = new JButton("Pausar");
	private PanelPortada portada = new PanelPortada();
	private Timer reloj;
	private boolean cargando;

	/** Arma la ventana y conecta la biblioteca con el reproductor. */
	public VentanaPrincipal(Sistema sistema, String avisoInicial) {
		this.sistema = sistema;
		this.reproductor = sistema.getReproductor();
		setTitle("SPOOtify");
		setDefaultCloseOperation(DISPOSE_ON_CLOSE);
		setMinimumSize(new Dimension(650, 350));
		setSize(800, 460);

		JPanel principal = new JPanel(new BorderLayout(8, 0));
		principal.add(crearBiblioteca(), BorderLayout.CENTER);
		principal.add(crearPanelAudio(), BorderLayout.EAST);
		setContentPane(principal);
		setLocationRelativeTo(null);

		aviso.setText(avisoInicial.isEmpty() ? " " : avisoInicial);
		actualizarBiblioteca();
		conectarControles();
		reloj = new Timer(120, e -> actualizarProgreso());
		reloj.start();
		addWindowListener(new WindowAdapter() {
			/** Libera el clip y detiene las actualizaciones al salir. */
			@Override
			public void windowClosed(WindowEvent e) {
				reloj.stop();
				reproductor.cerrar();
			}
		});
	}

	/** Crea la lista de audios y su buscador. */
	private JPanel crearBiblioteca() {
		JPanel panel = new JPanel(new BorderLayout(0, 4));
		JPanel filtro = new JPanel(new BorderLayout(4, 0));
		JLabel etiqueta = new JLabel("Buscar");
		etiqueta.setLabelFor(busqueda);
		filtro.add(etiqueta, BorderLayout.WEST);
		filtro.add(busqueda, BorderLayout.CENTER);
		panel.add(filtro, BorderLayout.NORTH);

		lista.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
		panel.add(new JScrollPane(lista), BorderLayout.CENTER);
		panel.add(avisoBiblioteca, BorderLayout.SOUTH);
		return panel;
	}

	/** Crea la portada, el progreso y los botones del audio actual. */
	private JPanel crearPanelAudio() {
		JPanel panel = new JPanel(new BorderLayout(0, 4));
		panel.setPreferredSize(new Dimension(300, 0));
		panel.add(actual, BorderLayout.NORTH);
		panel.add(portada, BorderLayout.CENTER);

		JPanel abajo = new JPanel(new BorderLayout());
		abajo.add(progreso, BorderLayout.NORTH);

		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		botones.add(reproducir);
		botones.add(pausa);
		abajo.add(botones, BorderLayout.CENTER);
		abajo.add(aviso, BorderLayout.SOUTH);
		panel.add(abajo, BorderLayout.SOUTH);
		return panel;
	}

	/** Actualiza la lista y escucha los controles. */
	private void conectarControles() {
		busqueda.getDocument().addDocumentListener(new DocumentListener() {
			/** Vuelve a filtrar al escribir o pegar. */
			@Override
			public void insertUpdate(DocumentEvent e) {
				actualizarBiblioteca();
			}

			/** Vuelve a filtrar al borrar texto. */
			@Override
			public void removeUpdate(DocumentEvent e) {
				actualizarBiblioteca();
			}

			/** Vuelve a filtrar si cambia el documento. */
			@Override
			public void changedUpdate(DocumentEvent e) {
				actualizarBiblioteca();
			}
		});
		lista.addListSelectionListener(e -> actualizarBotones());
		reproducir.addActionListener(e -> reproducirSeleccion());
		pausa.addActionListener(e -> {
			reproductor.pausarOReanudar();
			actualizarProgreso();
		});
		actualizarBotones();
	}

	/** Muestra solo los audios que devuelve la busqueda. */
	private void actualizarBiblioteca() {
		ArrayList<Audio> resultados = sistema.buscarAudios(busqueda.getText());
		modelo.clear();
		for (int i = 0; i < resultados.size(); i++) {
			modelo.addElement(resultados.get(i));
		}
		avisoBiblioteca.setText(resultados.isEmpty() ? "Sin audios para mostrar" : " ");
		if (!modelo.isEmpty()) {
			lista.setSelectedIndex(0);
		}
		actualizarBotones();
	}

	/** Abre el WAV fuera del hilo de la ventana para mantener los controles activos. */
	private void reproducirSeleccion() {
		Audio audio = lista.getSelectedValue();
		if (audio == null || cargando) {
			return;
		}
		cargando = true;
		aviso.setText("Abriendo audio...");
		actualizarBotones();
		SwingWorker<String, Void> carga = new SwingWorker<>() {
			/** Prepara el archivo y comienza la reproduccion. */
			@Override
			protected String doInBackground() {
				return reproductor.reproducir(audio);
			}

			/** Muestra el resultado en la ventana. */
			@Override
			protected void done() {
				cargando = false;
				if (!isDisplayable()) {
					return;
				}
				try {
					String error = get();
					if (error == null) {
						actual.setText(audio.toString());
						actual.setToolTipText(audio.toString());
						portada.cargarPortada(audio.getRutaPortada());
						aviso.setText(" ");
					} else {
						aviso.setText(error);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					aviso.setText("Carga interrumpida");
				} catch (ExecutionException e) {
					aviso.setText("No se pudo reproducir el audio");
				}
				aviso.setToolTipText(aviso.getText());
				actualizarProgreso();
			}
		};
		carga.execute();
	}

	/** Habilita los botones que se pueden usar en el estado actual. */
	private void actualizarBotones() {
		reproducir.setEnabled(!cargando && lista.getSelectedIndex() >= 0);
		pausa.setEnabled(!cargando && reproductor.getDuracion() > 0);
	}

	/** Refresca la barra usando la posicion real del clip. */
	private void actualizarProgreso() {
		long duracion = reproductor.getDuracion();
		long posicion = reproductor.getPosicion();
		progreso.setValue(duracion == 0 ? 0 : (int) (posicion * 100 / duracion));
		pausa.setText(reproductor.estaReproduciendo() ? "Pausar" : "Reanudar");
		actualizarBotones();
	}
}
