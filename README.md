# Taller 04 - SPOOtify

## Descripcion

SPOOtify es un reproductor de musica y podcasts en Java. La biblioteca se carga
desde `biblioteca.txt` y se puede buscar desde la ventana. Cuando el WAV existe
en su ruta, se puede reproducir, pausar y ver el progreso.
Se pueden crear playlists con canciones y reproducirlas en orden normal,
aleatorio o por duracion. Los episodios avanzan dentro del mismo podcast.
El ecualizador muestra los valores de sus tres bandas y permite cambiar de preset
sin reiniciar el audio.
El visualizador dibuja los decibeles del audio junto a la portada.
Wrapped muestra las estadisticas de la sesion actual: minutos, cancion mas
escuchada, cancion mas saltada, artista mas escuchado y genero favorito.

## Integrantes

- Alvaro Elgueta - RUT: 21.806.097-8 - GitHub: AlvaroElgueta
- Catalina Fica - RUT: 21.779.663-6 - GitHub: panconmayo-pixel

## Estructura

- `Taller04`: `App` carga la biblioteca y abre la ventana; `Sistema` y `SistemaIMPL` manejan la biblioteca y las playlists.
- `Taller04.dominio`: clases `Audio`, `Cancion`, `EpisodioPodcast` y `Playlist`.
- `Taller04.factory`: `FactoryAudio` crea una cancion o un episodio segun la fila.
- `Taller04.gui`: ventana de la biblioteca, portada y visualizador.
- `Taller04.reproductor`: abre los archivos de audio y controla el clip actual.
- `Taller04.ecualizador`: estrategias para procesar las bandas del audio.
- `Taller04.wrapped`: historial y visitante para calcular las estadisticas.
- `biblioteca.txt`: plantilla en la raiz del proyecto. Reemplazar las rutas de ejemplo por las de los archivos agregados.
- `sonidos/`: los WAV se agregan manualmente.
- `portadas/`: las imagenes se agregan manualmente. Si no hay una portada, se muestra el icono por defecto.

## Instrucciones de ejecucion

1. Importar el proyecto en Eclipse con `File > Import > Existing Projects into Workspace`.
2. Usar Java 21 y ejecutar `Taller04.App` con `Run As > Java Application`.
3. Dejar la carpeta del proyecto como directorio de trabajo para que se encuentre `biblioteca.txt`.
4. Seleccionar un audio en Biblioteca y presionar `Reproducir`. Hay un WAV y una portada de ejemplo listos para usar.
