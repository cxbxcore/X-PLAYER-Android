# Prompt para el chat de Android: colores del waveform iguales a PC v1.4.2

Copia y pega todo lo que sigue en el chat donde desarrollas la versión de Android.

---

Necesito que el waveform de Android use exactamente los mismos colores que la versión de PC v1.4.2 (Python/PySide6). Ahora mismo `Waveform.kt` usa 3 bandas por frame de 1024 muestras y una paleta vieja (rojo/verde/azul fijos). Hay que cambiarlo a **8 bandas por frame de 256 muestras** y al modelo de color **`clasico_3_bandas`** con detalle de 8 bandas. No cambies nada más del waveform: peaks, zoom, playhead, rejilla de beats y marcas de compás quedan igual.

## 1. Análisis: 8 bandas cada 256 muestras (mono)

En `StreamAnalyzer.kt` añade un segundo análisis de bandas en paralelo al actual (el de `waveBands` de 3 bandas se queda como está para los paneles de MiniMeters). Constantes:

- `BAND8_HOP = 256`, `BAND8_NFFT = 2048`, `BAND8_GAIN = 4.0f`
- `BAND8_EDGES = [20, 80, 160, 320, 640, 1280, 2560, 5120, 16000]` Hz (8 bandas, grave → agudo)

Algoritmo por frame `i` (empieza en la muestra `i * 256` del audio mono = (L+R)/2):

1. Ventana Hann de 2048 muestras: `win[n] = 0.5 - 0.5*cos(2*pi*n/2047)` (float, como `numpy.hanning(2048)`).
2. FFT de 2048 puntos (real). Potencia por bin: `P[k] = (re^2 + im^2) * norm`, con `norm = 2.0 / (2048 * suma(win^2))` y `suma(win^2)` en float64.
3. Máscaras de banda sobre los bins `k` con frecuencia `k * sr / 2048`: la banda `j` toma los bins con frecuencia en `[edges[j], edges[j+1])` (el último hasta el final). Garantiza al menos 1 bin por banda y que no se solapen.
4. `bp[j] = suma de P[k] de la banda j`.
5. `amp[j] = sqrt(max(bp[j], 0) * 2) * 4.0`.
6. `out[j] = round(clip(amp[j], 0, 1) * 255)` → byte 0..255.

Número de frames: `nf = 1 + (n - 2048) / 256` (si `n < 2048`, rellena con ceros hasta 2048). El frame `i` cubre 2048 muestras y su centro en tiempo es `(i*256 + 1024) / sr`.

Guárdalo en `TrackAnalysis` como campos nuevos: `bands8: ByteArray` (`nf * 8` bytes, orden banda 0..7), `bands8Hop: Int = 256`, `bands8Nfft: Int = 2048`, `bands8Count: Int = 0`. No reutilices `waveBands`. Si hay caché en disco o versión de análisis, súbela.

## 2. Color por columna: modelo `clasico_3_bandas` con detalle de 8 bandas

Para cada columna de pantalla `c` que cubre el rango de tiempo `[t0, t1]`:

1. `f0 = floor((t0*sr - 1024) / 256)`, `f1 = ceil((t1*sr - 1024) / 256)`; limita `f0` a `[0, nf-1]`, `f1` a `[0, nf]` y `f1 = max(f1, f0+1)`.
2. `b8[j]` = media de los bytes de la banda `j` en los frames `f0 .. f1-1` (en 0..255).
3. Color = `waveColorFromBands8(b8)`.

Columna por píxel de ancho (como en PC), no 400 columnas fijas: usa `cols = round(w)` en píxeles (máximo ~1080 en pantallas muy densas). Si no, el detalle de color se ve grueso.

### Referencia Kotlin (copia tal cual)

```kotlin
private val OVERLAP_3x8 = arrayOf(
    floatArrayOf(1.0f, 1.0f, 0.65f, 0.42f, 0.15f, 0.0f, 0.0f, 0.0f), // graves
    floatArrayOf(0.0f, 0.0f, 0.35f, 0.58f, 0.85f, 0.72f, 0.0f, 0.0f), // medios
    floatArrayOf(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.28f, 1.0f, 1.0f)     // agudos
)
// Paleta clasica: grave carmesi, medio calido (con rojo), agudo azul.
private val BASE_RGB = arrayOf(
    floatArrayOf(1.0f, 0.10f, 0.24f),
    floatArrayOf(0.55f, 1.0f, 0.46f),
    floatArrayOf(0.40f, 0.42f, 1.0f)
)
private val ENFASIS = floatArrayOf(1.0f, 1.05f, 2.5f)
private const val POTENCIA = 1.35f
private const val SAT_MAX = 0.58f
private const val SAT_LOW_MAX = 0.85f
private const val SAT_GANANCIA = 1.6f

/** b8: 8 bandas (0..255) de la columna. Devuelve RGB empaquetado 0xRRGGBB. */
fun waveColorFromBands8(b8: FloatArray): Int {
    // 1. respuesta cuadratica por banda y mezcla a 3 pesos (low, mid, high)
    val a2 = FloatArray(8) { val x = (b8[it] / 255f).coerceIn(0f, 1f); x * x }
    val w = FloatArray(3) { g ->
        var s = 0f
        for (j in 0 until 8) s += a2[j] * OVERLAP_3x8[g][j]
        kotlin.math.sqrt(max(s, 0f))
    }
    val tot = w[0] + w[1] + w[2]
    if (tot > 1e-9f) { w[0] /= tot; w[1] /= tot; w[2] /= tot } else { w[0] = 0.34f; w[1] = 0.34f; w[2] = 0.34f }

    // 2. enfasis por banda, potencia y normalizacion
    val we = FloatArray(3) { (w[it] * ENFASIS[it]) }
    var sw = we[0] + we[1] + we[2]
    if (sw < 1e-6f) sw = 1e-6f
    for (g in 0 until 3) we[g] = (we[g] / sw).coerceAtLeast(0f).pow(POTENCIA)
    sw = we[0] + we[1] + we[2]
    if (sw < 1e-6f) sw = 1e-6f
    for (g in 0 until 3) we[g] /= sw

    // 3. color base
    val v = FloatArray(3) { c -> we[0] * BASE_RGB[0][c] + we[1] * BASE_RGB[1][c] + we[2] * BASE_RGB[2][c] }

    // 4. HSV
    val mx = max(v[0], max(v[1], v[2]))
    val mn = min(v[0], min(v[1], v[2]))
    val d = max(mx - mn, 1e-6f)
    val hue: Float = when {
        mx == v[0] -> (((v[1] - v[2]) / d) % 6f + 6f) % 6f
        mx == v[1] -> (v[2] - v[0]) / d + 2f
        else -> (v[0] - v[1]) / d + 4f
    } * 60f
    var sat = d / max(mx, 1e-6f)
    // El grave admite mas saturacion: carmesi intenso.
    val lowW = we[0].coerceIn(0f, 1f)
    val satMax = SAT_MAX + (SAT_LOW_MAX - SAT_MAX) * (lowW * kotlin.math.sqrt(lowW))
    sat = min(sat * SAT_GANANCIA, satMax)
    val value = 1f

    // 5. HSV -> RGB (0..360, 0..1, 0..1), truncando como la version de PC
    val h6 = ((hue / 60f) % 6f + 6f) % 6f
    val i = floor(h6).toInt() % 6
    val f = h6 - floor(h6)
    val p = value * (1f - sat)
    val q = value * (1f - sat * f)
    val t = value * (1f - sat * (1f - f))
    val rgb = when (i) {
        0 -> floatArrayOf(value, t, p)
        1 -> floatArrayOf(q, value, p)
        2 -> floatArrayOf(p, value, t)
        3 -> floatArrayOf(p, q, value)
        4 -> floatArrayOf(t, p, value)
        else -> floatArrayOf(value, p, q)
    }
    fun ch(x: Float) = (x * 255f).toInt().coerceIn(0, 255)
    return (ch(rgb[0]) shl 16) or (ch(rgb[1]) shl 8) or ch(rgb[2])
}
```

## 3. Dibujo (solo estilo Serato)

- Fondo negro puro `#000000` (no el degradado actual `#06060A`→`#09090F`).
- Amplitud: igual que ahora (peaks, `gain = 1.25`, clip 1.3). Canal L arriba desde `yc`, canal R abajo desde `ycR`.
- Color: el de la columna, igual para los dos canales.
- Brillo hacia las puntas (como Serato): para cada píxel del canal L a distancia `y` de `yc`, con altura `al`, `dl = clamp((yc - y) / al, 0, 1)` y multiplica el color por `1.0 - 0.3 * dl^2`. Para el canal R: `dr = clamp((y - ycR) / ar, 0, 1)` y el mismo factor. El centro del canal queda al 100 % y la punta al 70 %.
- Rejilla de beats (blanco alpha 70/255), marcas de la tira superior, línea central (blanco alpha 16/255), playhead rosa `#FF2D95` alpha 70 + línea blanca y triángulo: se quedan como están.
- El modo "humano" (blanco/negro) no existe en Android; no hace falta.

## 4. Criterio de aceptación

- Una pista con graves fuertes se ve carmesí intenso; medios, rojizos/rosados; agudos, azul violáceo; las transiciones son suaves por columna.
- El color cambia dentro de cada beat con el detalle de 256 muestras (no hay bloques planos de 1024).
- El fondo del waveform es negro puro y las puntas de las barras son algo más oscuras que el centro.
- Compila y el resto de la UI (BPM, KEY, paneles, controles) queda igual.
