# Taller 04 - SPOOtify

## Descripcion

SPOOtify es un reproductor de musica y podcasts en Java. En este primer avance
se carga `biblioteca.txt` y se muestran las canciones y episodios por consola.
Todavia no se abre la interfaz grafica ni se reproducen los audios.

## Integrantes

- Alvaro Elgueta - RUT: 21.806.097-8 - GitHub: AlvaroElgueta
- Catalina Fica - RUT: 21.779.663-6 - GitHub: panconmayo-pixel

## Estructura

- `Taller04`: `App` lee y muestra la biblioteca; `Sistema` y `SistemaIMPL` manejan la lista.
- `Taller04.dominio`: clases `Audio`, `Cancion` y `EpisodioPodcast`.
- `Taller04.factory`: `FactoryAudio` crea una cancion o un episodio segun la fila.
- `biblioteca.txt`: datos de prueba, en la raiz del proyecto.
