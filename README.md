<p align="center">
  <img src="assets/xplayer_logo.png" alt="X-PLAYER" width="340">
</p>

# X-PLAYER-Mobile

[English version](README.en.md)

**Reproductor de audio local, simple y ligero para móvil, con waveform estilo Serato, BPM, key y visualizadores en tiempo real.** La versión instalable hoy es la de Android; además, el código del port para iPhone/iOS ya está en este mismo repositorio, en la carpeta [`ios/`](ios/), como paquete Swift en desarrollo (ver [ios/README.md](ios/README.md)). Todavía no es una app de iOS instalable.

Soy músico, no programador. No sé programar y no tenía recursos para pagar a un desarrollador, así que hice este programa con inteligencia artificial, como pude, a partir de una idea que tenía desde hace mucho tiempo: no quería abrir MiniMeters, Serato y OBS solo para grabar el espectro de una canción. Lo que más me importaba era reconstruir la waveform al estilo Serato, y ese es el corazón de X-PLAYER. El resto —el estilo Rekordbox, los meters tipo MiniMeters y el Mega Osciloscopio— es un plus. Los meters son genéricos: funcionan, pero no son una copia exacta de nada. Es código abierto porque así debe ser. Úsalo, mejóralo, hazlo tuyo.

## ¿Qué es X-PLAYER-Mobile?

X-PLAYER-Mobile es el repositorio de la versión móvil de X-PLAYER: hoy la versión instalable es la de Android —el port de iOS está en desarrollo en `ios/`—, reducida y ligera frente a [X-PLAYER para PC](https://github.com/cxbxcore/X-Player). Es un reproductor más simple y simplificado: no pretende reemplazar a los reproductores genéricos ni ser un programa de DJ completo. Sirve prácticamente para lo mismo que el X-PLAYER de PC —escuchar tu música local viendo su waveform, su BPM, su key y sus visualizadores—, pero adaptado a la pantalla y al uso de un teléfono.

Es enteramente local: tu música no se sube a ninguna parte. No tiene playlist y no usa APIs de YouTube ni de Spotify. Es, a propósito, una herramienta pequeña y directa para mirar y escuchar tus canciones.

> X-PLAYER es un proyecto independiente. No usa código de Serato, MiniMeters ni Rekordbox y no está afiliado a esas marcas; solo se inspira en su forma de mostrar la música.

## Características (versión de Android disponible hoy)

- **Waveform estilo Serato** de color estático: no cambia de colores.
- **Zoom estático del waveform**: un tap sobre el waveform cambia de 1x a 2x, y otro tap vuelve a 1x. Sin arrastrar.
- **Visualizadores en tiempo real**: espectrograma, estereoscopio, espectro, osciloscopio y waveform.
- **Ventanitas de meters no redimensionables**: en el teléfono tienen un tamaño fijo, pensado para que todo quepa y se lea bien sin andar ajustando paneles.
- **Detección de BPM y key**, editables: con un doble tap rápido donde está el key o el BPM puedes corregirlos a mano.
- **Función repeat** para repetir la canción.
- **Análisis de biblioteca sin guardar caché**, para ahorrar espacio de caché en el teléfono. El progreso del escaneo se muestra a la derecha del botón de siguiente canción, y el análisis toma unos segundos de espera por canción.
- **Sin grabador interno**: cada teléfono ya graba la pantalla, así que no hace falta duplicar esa función dentro de la app. Graba la pantalla con la herramienta de tu teléfono mientras suena la canción.
- **Sin playlist** y **sin APIs de YouTube ni Spotify**: enteramente local.

## Diferencias con la versión de PC

La versión de Android es reducida y ligera a propósito. Frente a [X-PLAYER para PC](https://github.com/cxbxcore/X-Player):

| | PC (Windows y macOS) | Android |
| --- | --- | --- |
| Grabador de video interno | Sí | No: usa la grabación de pantalla del teléfono |
| Ventanitas de meters | Redimensionables y flotantes | Tamaño fijo, no redimensionables |
| Waveform | Varios estilos y colores | Color estático estilo Serato, sin cambiar de colores |
| Zoom del waveform | Ajustable | Estático: tap para alternar 1x / 2x, sin arrastrar |
| Playlist | Biblioteca con carpetas | Sin playlist |
| Análisis de biblioteca | Con caché local | Sin guardar caché, para ahorrar espacio |

## Descarga e instalación

**Android:** descarga el APK de la última versión, **la versión de Android v1.0.0**, desde [Releases](https://github.com/cxbxcore/X-PLAYER-Mobile/releases): el archivo es **`X-PLAYER-Android.apk`** (21.5 MB, APK debug). Ábrelo en tu teléfono y sigue la instalación (Android puede pedir permiso para instalar aplicaciones desde esa fuente).

También puedes compilar la app de Android desde el código fuente de este repositorio con Android Studio, o clonarla y hacerla a tu gusto (ver «De un artista para artistas»).

**iPhone/iOS:** el port ya está en el repo, en [`ios/`](ios/), como paquete Swift (`XPlayerCore`) con CI en GitHub Actions ([.github/workflows/build-ios.yml](.github/workflows/build-ios.yml)), pero todavía no hay app instalable: no hay release de iOS ni `.ipa`, y este repositorio no enlaza ninguna publicación en la App Store. Lo que hoy sí puedes hacer es clonar el repo y compilar y probar el núcleo Swift en un Mac con `cd ios`, `swift build` y `swift test` (ver [ios/README.md](ios/README.md)). Para convertirlo en una app instalable en un iPhone hace falta crear el proyecto de Xcode, completar la interfaz y la reproducción, y compilar y firmar en un Mac con Xcode; el plan está en [docs/IOS_PORT_PLAN.md](docs/IOS_PORT_PLAN.md).

## Uso y controles (Android)

- **Modificar el BPM y el key:** si el BPM o el key no están bien detectados, haz doble tap rápido donde está el key o donde está el BPM y modifícalo a gusto.
- **Zoom del waveform:** el zoom es estático: con un tap en el waveform cambia de 1x a 2x y con otro tap vuelve de regreso a 1x. No se puede arrastrar el waveform ni modificar mucho el zoom.
- **Repeat:** usa la función repeat para reproducir la canción en repeat.
- **Análisis de la biblioteca:** analiza la biblioteca sin guardar caché, para ahorrar caché. Cada canción espera unos segundos mientras se escanea, con el progreso de escaneo a la derecha del botón de siguiente canción; termina de escanear y ya está. Igual con todas las canciones.


## Versión para PC

La versión completa para Windows y macOS está en su propio repositorio: **https://github.com/cxbxcore/X-Player**

## De un artista para artistas

X-PLAYER fue hecho por un artista, para artistas. No es el producto de una gran empresa: es una idea personal, hecha con cariño y con ayuda de la IA, para resolver algo que yo mismo necesitaba al hacer mi música y mi contenido.

Si te sirve, úsalo. Y si quieres ir más lejos, **clónalo y hazlo a tu gusto**: cambia lo que quieras, agrégale lo que te falte, dale tu propio estilo. Solo te pido una cosa: **compártemelo**. Quiero ver cuánto cariño y desarrollo le das a mi idea, qué se te ocurre y hasta dónde la llevas. Ver crecer esta idea en manos de otros artistas es la mejor parte de haberla compartido.

## Licencia

Este proyecto está bajo la licencia MIT. Consulta el archivo [LICENSE](LICENSE) para más detalles.

## Autor

Hecho por **CXB & Dark Lord Releases**.

- Instagram: https://instagram.com/cxb.core
- SoundCloud: https://soundcloud.com/cxbxcore
- Spotify: https://open.spotify.com/artist/5gcwcJitEUrfcz32kiSyIp
- Linktree: https://linktr.ee/cxbxcore
- TikTok: https://tiktok.com/@cxbxcore
- X: https://twitter.com/Iamcxb
- YouTube: https://www.youtube.com/channel/UCDb-eTr3iWKXv0ukQEW-Azg
- Discord: https://discord.gg/AdPUXS4cKF

Apoya el proyecto: http://paypal.me/saul.dxsgn
