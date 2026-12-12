package Taller04.gui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import java.util.concurrent.ExecutionException;
import java.util.function.Supplier;

import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import javax.swing.Timer;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;

import Taller04.Sistema;
import Taller04.dominio.Audio;
import Taller04.dominio.Cancion;
import Taller04.dominio.Playlist;
import Taller04.ecualizador.PresetBandas;
import Taller04.ecualizador.PresetEcualizador;
import Taller04.reproductor.ModoReproduccion;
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
	private JButton agregarAPlaylist = new JButton("Agregar a playlist");
	private JTextField nombrePlaylist = new JTextField();
	private JButton crearPlaylist = new JButton("Crear playlist");
	private JComboBox<Playlist> selectorPlaylist = new JComboBox<>();
	private DefaultListModel<Cancion> modeloPlaylist = new DefaultListModel<>();
	private JButton reproducirPlaylist = new JButton("Reproducir playlist");
	private JLabel actual = new JLabel("Ningun audio en reproduccion");
	private JLabel aviso = new JLabel(" ");
	private JProgressBar progreso = new JProgressBar(0, 100);
	private JButton reproducir = new JButton("Reproducir");
	private JButton pausa = new JButton("Pausar");
	private JButton anterior = new JButton("Anterior");
	private JButton siguiente = new JButton("Siguiente");
	private JComboBox<ModoReproduccion> modo = new JComboBox<>(ModoReproduccion.values());
	private JComboBox<PresetEcualizador> selectorPreset = new JComboBox<>();
	private JProgressBar graves = new JProgressBar(0, 20);
	private JProgressBar medios = new JProgressBar(0, 20);
	private JProgressBar agudos = new JProgressBar(0, 20);
	private JTextArea wrapped = new JTextArea();
	private long ultimoWrapped;
	private PanelPortada portada = new PanelPortada();
	private PanelVisualizador visualizador = new PanelVisualizador();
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
		JTabbedPane pestanas = new JTabbedPane();
		pestanas.addTab("Biblioteca", crearBiblioteca());
		pestanas.addTab("Playlists", crearPanelPlaylists());
		pestanas.addTab("Ecualizador", crearEcualizador());
		pestanas.addTab("Wrapped", crearWrapped());
		pestanas.addChangeListener(e -> actualizarWrapped());
		principal.add(pestanas, BorderLayout.CENTER);
		principal.add(crearPanelAudio(), BorderLayout.EAST);
		setContentPane(principal);
		setLocationRelativeTo(null);

		aviso.setText(avisoInicial.isEmpty() ? " " : avisoInicial);
		actualizarBiblioteca();
		conectarControles();
		reloj = new Timer(50, e -> actualizarProgreso());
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
		JPanel abajo = new JPanel(new BorderLayout());
		abajo.add(avisoBiblioteca, BorderLayout.WEST);
		abajo.add(agregarAPlaylist, BorderLayout.EAST);
		panel.add(abajo, BorderLayout.SOUTH);
		return panel;
	}

	/** Crea los controles para nombrar, ver y reproducir playlists. */
	private JPanel crearPanelPlaylists() {
		JPanel panel = new JPanel(new BorderLayout(0, 4));
		JPanel arriba = new JPanel(new GridLayout(2, 1, 0, 4));
		JPanel nueva = new JPanel(new BorderLayout(4, 0));
		nueva.add(nombrePlaylist, BorderLayout.CENTER);
		nueva.add(crearPlaylist, BorderLayout.EAST);
		arriba.add(nueva);
		arriba.add(selectorPlaylist);
		panel.add(arriba, BorderLayout.NORTH);
		panel.add(new JScrollPane(new JList<>(modeloPlaylist)), BorderLayout.CENTER);
		panel.add(reproducirPlaylist, BorderLayout.SOUTH);
		ArrayList<Playlist> playlists = sistema.obtenerPlaylists();
		for (int i = 0; i < playlists.size(); i++) {
			selectorPlaylist.addItem(playlists.get(i));
		}
		actualizarPlaylist();
		return panel;
	}

	/** Agrega los presets del enunciado y muestra los valores de sus bandas. */
	private JPanel crearEcualizador() {
		selectorPreset.addItem(reproductor.getPreset());
		selectorPreset.addItem(new PresetBandas("Bass Boost", 2.0, 1.0, 1.0));
		selectorPreset.addItem(new PresetBandas("High Boost", 1.0, 1.0, 2.0));
		selectorPreset.addItem(new PresetBandas("Vocal", 0.6, 1.6, 0.8));
		selectorPreset.addItem(new PresetBandas("Cl\u00e1sica", 1.2, 1.0, 1.5));
		selectorPreset.addItem(new PresetBandas("Jazz", 1.4, 0.8, 1.2));
		selectorPreset.addItem(new PresetBandas("Pop", 0.8, 1.4, 1.2));
		selectorPreset.addItem(new PresetBandas("Rock", 1.8, 0.7, 1.6));

		JPanel panel = new JPanel(new BorderLayout());
		JPanel controles = new JPanel(new GridLayout(4, 2, 4, 4));
		controles.add(new JLabel("Preset"));
		controles.add(selectorPreset);
		controles.add(new JLabel("Graves"));
		controles.add(graves);
		controles.add(new JLabel("Medios"));
		controles.add(medios);
		controles.add(new JLabel("Agudos"));
		controles.add(agudos);
		panel.add(controles, BorderLayout.NORTH);
		actualizarBandas();
		return panel;
	}

	/** Muestra los tres multiplicadores del preset activo. */
	private void actualizarBandas() {
		PresetEcualizador preset = reproductor.getPreset();
		mostrarBanda(graves, preset.getGraves());
		mostrarBanda(medios, preset.getMedios());
		mostrarBanda(agudos, preset.getAgudos());
	}

	/** Muestra el valor numerico y lo representa en la barra. */
	private void mostrarBanda(JProgressBar barra, double valor) {
		barra.setValue((int) Math.round(valor * 10));
		barra.setString(valor + "x");
		barra.setStringPainted(true);
	}

	/** Aplica el preset seleccionado sin bloquear la ventana. */
	private void cambiarEcualizador() {
		PresetEcualizador nuevo = (PresetEcualizador) selectorPreset.getSelectedItem();
		if (!cargando && nuevo != null && nuevo != reproductor.getPreset()) {
			cargarAudio(() -> reproductor.cambiarPreset(nuevo), true);
		}
	}

	/** Crea la pestana que muestra las estadisticas de la sesion. */
	private JScrollPane crearWrapped() {
		wrapped.setEditable(false);
		wrapped.setLineWrap(true);
		wrapped.setWrapStyleWord(true);
		return new JScrollPane(wrapped);
	}

	/** Refresca las estadisticas visibles de Wrapped. */
	private void actualizarWrapped() {
		if (wrapped.isShowing()) {
			String resumen = reproductor.obtenerWrapped();
			if (!resumen.equals(wrapped.getText())) {
				wrapped.setText(resumen);
			}
			ultimoWrapped = System.currentTimeMillis();
		}
	}

	/** Crea la portada, el visualizador y los controles del audio. */
	private JPanel crearPanelAudio() {
		JPanel panel = new JPanel(new BorderLayout(0, 4));
		panel.setPreferredSize(new Dimension(300, 0));
		panel.add(actual, BorderLayout.NORTH);
		JPanel muestras = new JPanel(new GridLayout(1, 2, 4, 0));
		muestras.add(portada);
		muestras.add(visualizador);
		panel.add(muestras, BorderLayout.CENTER);

		JPanel abajo = new JPanel(new BorderLayout());
		abajo.add(progreso, BorderLayout.NORTH);

		JPanel controles = new JPanel(new GridLayout(3, 1));
		JPanel botones = new JPanel(new FlowLayout(FlowLayout.LEFT));
		botones.add(reproducir);
		botones.add(pausa);
		controles.add(botones);
		JPanel navegacion = new JPanel(new FlowLayout(FlowLayout.LEFT));
		navegacion.add(anterior);
		navegacion.add(siguiente);
		controles.add(navegacion);
		JPanel modos = new JPanel(new FlowLayout(FlowLayout.LEFT));
		modos.add(new JLabel("Modo"));
		modos.add(modo);
		controles.add(modos);
		abajo.add(controles, BorderLayout.CENTER);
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
		crearPlaylist.addActionListener(e -> crearPlaylist());
		agregarAPlaylist.addActionListener(e -> agregarAPlaylist());
		selectorPlaylist.addActionListener(e -> actualizarPlaylist());
		reproducirPlaylist.addActionListener(e -> reproducirPlaylist());
		anterior.addActionListener(e -> cargarAudio(reproductor::anterior));
		siguiente.addActionListener(e -> cargarAudio(reproductor::siguiente));
		modo.addActionListener(e -> reproductor.cambiarModo((ModoReproduccion) modo.getSelectedItem()));
		selectorPreset.addActionListener(e -> cambiarEcualizador());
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

	/** Crea una playlist con el nombre ingresado. */
	private void crearPlaylist() {
		Playlist playlist = sistema.crearPlaylist(nombrePlaylist.getText());
		if (playlist == null) {
			JOptionPane.showMessageDialog(this, "Ingrese un nombre para la playlist");
			return;
		}
		selectorPlaylist.addItem(playlist);
		selectorPlaylist.setSelectedItem(playlist);
		nombrePlaylist.setText("");
	}

	/** Agrega la cancion seleccionada a una playlist elegida. */
	private void agregarAPlaylist() {
		Audio audio = lista.getSelectedValue();
		if (!(audio instanceof Cancion)) {
			return;
		}
		ArrayList<Playlist> playlists = sistema.obtenerPlaylists();
		if (playlists.isEmpty()) {
			JOptionPane.showMessageDialog(this, "Primero cree una playlist");
			return;
		}
		Playlist elegida = (Playlist) JOptionPane.showInputDialog(this, "Elija una playlist", "Agregar cancion",
				JOptionPane.PLAIN_MESSAGE, null, playlists.toArray(), selectorPlaylist.getSelectedItem());
		if (elegida != null && sistema.agregarCancion(elegida, audio)) {
			selectorPlaylist.setSelectedItem(elegida);
			actualizarPlaylist();
		}
	}

	/** Muestra las canciones de la playlist seleccionada. */
	private void actualizarPlaylist() {
		modeloPlaylist.clear();
		Playlist playlist = (Playlist) selectorPlaylist.getSelectedItem();
		if (playlist != null) {
			ArrayList<Cancion> canciones = playlist.getCanciones();
			for (int i = 0; i < canciones.size(); i++) {
				modeloPlaylist.addElement(canciones.get(i));
			}
		}
		actualizarBotones();
	}

	/** Inicia el audio seleccionado en la biblioteca. */
	private void reproducirSeleccion() {
		Audio audio = lista.getSelectedValue();
		if (audio != null) {
			ArrayList<Audio> recorrido = sistema.obtenerRecorrido(audio);
			cargarAudio(() -> reproductor.reproducir(audio, recorrido));
		}
	}

	/** Inicia la playlist usando el modo seleccionado. */
	private void reproducirPlaylist() {
		Playlist playlist = (Playlist) selectorPlaylist.getSelectedItem();
		ModoReproduccion modoActual = (ModoReproduccion) modo.getSelectedItem();
		if (playlist != null) {
			cargarAudio(() -> reproductor.reproducirPlaylist(playlist, modoActual));
		}
	}

	/** Abre el WAV fuera del hilo de la ventana. */
	private void cargarAudio(Supplier<String> accion) {
		cargarAudio(accion, false);
	}

	/** Abre o ecualiza el audio fuera del hilo de la ventana. */
	private void cargarAudio(Supplier<String> accion, boolean cambioPreset) {
		if (cargando) {
			return;
		}
		cargando = true;
		aviso.setText(cambioPreset ? "Aplicando preset..." : "Abriendo audio...");
		actualizarBotones();
		SwingWorker<String, Void> carga = new SwingWorker<>() {
			/** Prepara el archivo y comienza la reproduccion. */
			@Override
			protected String doInBackground() {
				return accion.get();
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
						if (!cambioPreset) {
							Audio audio = reproductor.getAudioActual();
							actual.setText(audio.toString());
							actual.setToolTipText(audio.toString());
							portada.cargarPortada(audio.getRutaPortada());
							visualizador.reiniciar();
						}
						aviso.setText(" ");
					} else {
						aviso.setText(error);
					}
				} catch (InterruptedException e) {
					Thread.currentThread().interrupt();
					aviso.setText("Carga interrumpida");
				} catch (ExecutionException e) {
					aviso.setText(cambioPreset ? "No se pudo cambiar el preset" : "No se pudo reproducir el audio");
				}
				if (cambioPreset) {
					selectorPreset.setSelectedItem(reproductor.getPreset());
					actualizarBandas();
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
		agregarAPlaylist.setEnabled(!cargando && lista.getSelectedValue() instanceof Cancion);
		reproducirPlaylist.setEnabled(!cargando && !modeloPlaylist.isEmpty());
		pausa.setEnabled(!cargando && reproductor.getDuracion() > 0);
		anterior.setEnabled(!cargando && reproductor.tieneAnterior());
		siguiente.setEnabled(!cargando && reproductor.tieneSiguiente());
		modo.setEnabled(!cargando);
		selectorPreset.setEnabled(!cargando);
	}

	/** Refresca la barra y la onda usando la posicion real del clip. */
	private void actualizarProgreso() {
		long duracion = reproductor.getDuracion();
		long posicion = reproductor.getPosicion();
		progreso.setValue(duracion == 0 ? 0 : (int) (posicion * 100 / duracion));
		if (!cargando) {
			double nivel = reproductor.obtenerDecibeles();
			if (!Double.isNaN(nivel)) {
				visualizador.agregarMuestra(posicion, nivel);
			}
		}
		pausa.setText(reproductor.estaReproduciendo() ? "Pausar" : "Reanudar");
		actualizarBotones();
		if (System.currentTimeMillis() - ultimoWrapped >= 500) {
			actualizarWrapped();
		}
		if (!cargando && reproductor.debeAvanzar()) {
			cargarAudio(reproductor::avanzarAutomaticamente);
		}
	}
}
