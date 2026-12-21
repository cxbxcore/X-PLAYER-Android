package com.darklordreleases.xplayer.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.darklordreleases.xplayer.audio.TrackAnalysis
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/** Zoom base del waveform: un poco mas cerca que + x8 de la version de PC. */
private const val ZOOM_PLUS_8 = 62f
/** Zoom extra al tocar el waveform (un toque acerca, otro vuelve a la normalidad). */
private const val ZOOM_TAP = 2.2f
/** Posicion del playhead dentro de la vista (como en la version de PC). */
private const val FOLLOW_POS = 0.38f
/** Columnas: una por pixel de ancho (igual que la version de PC), con tope. */
private const val MAX_COLS = 1080
private const val FALLBACK_R = 70
private const val FALLBACK_G = 140
private const val FALLBACK_B = 255
private val EMPTY_FLOATS = FloatArray(0)
private val EMPTY_BYTES = ByteArray(0)

// Modelo de color `clasico_3_bandas` con detalle de 8 bandas (PC v1.4.2).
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
private fun waveColorFromBands8(b8: FloatArray): Int {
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

/**
 * Waveform estilo Serato como la version de PC: canales L (arriba) y R (abajo)
 * espejados desde la linea central, color por 8 bandas, tira superior de beats con
 * marcas de compas, rejilla de beats, playhead y zoom fijo equivalente a + x8.
 */
@Composable
fun WaveformView(
    analysis: TrackAnalysis?,
    positionMs: Long,
    durationMs: Long,
    modifier: Modifier = Modifier
) {
    var zoomed by remember(analysis) { mutableStateOf(false) }
    val peaks = analysis?.peaks ?: EMPTY_FLOATS
    val peakRate = analysis?.peakRate ?: 0f
    val sampleRate = analysis?.sampleRate ?: 44100
    val bands8 = analysis?.bands8 ?: EMPTY_BYTES
    val b8hop = analysis?.bands8Hop ?: 256
    val b8nfft = analysis?.bands8Nfft ?: 2048
    val b8count = analysis?.bands8Count ?: 0
    val bandsValid = b8count > 0 && bands8.size >= b8count * 8
    val beatOrigin = analysis?.beatOrigin ?: 0f
    val beatPeriod = analysis?.beatPeriod ?: 0f

    val durSec = if (durationMs > 0) durationMs / 1000f else 0f
    val posSec = if (durSec > 0f) (positionMs / 1000f).coerceIn(0f, durSec) else 0f
    val maxZoom = if (durSec > 0f) max(1f, durSec / 0.25f) else 1f
    val zoom = min(min(ZOOM_PLUS_8, maxZoom) * (if (zoomed) ZOOM_TAP else 1f), maxZoom)
    val span = if (durSec > 0f) durSec / zoom else 0f
    val viewStart = if (span > 0f) {
        (posSec - span * FOLLOW_POS).coerceIn(0f, max(0f, durSec - span))
    } else 0f

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                // Solo toque: alterna zoom cercano / normal. Sin arrastre ni seek.
                detectTapGestures { zoomed = !zoomed }
            }
    ) {
        val w = size.width
        val h = size.height
        val b8 = FloatArray(8)
        // Fondo negro puro, como Serato.
        drawRect(Color.Black)
        if (span <= 0f || durSec <= 0f) {
            val cy = h * 0.5f
            drawLine(Color.White.copy(alpha = 16f / 255f), Offset(0f, cy), Offset(w, cy), 1f)
            return@Canvas
        }
        val stripH = min(20.dp.toPx(), h * 0.35f)
        val top = stripH
        val avail = h - top
        val gap = 1.dp.toPx()
        val yc = top + avail / 2f
        val ycR = yc + gap
        val half = max(1f, min(yc - top, h - gap - yc) - 4.dp.toPx())
        val gain = 1.25f

        /** Brillo hacia las puntas: centro al 100 %, punta al 70 %. */
        fun shaded(base: Color, dl: Float): Color {
            val f = 1f - 0.3f * dl * dl
            return Color(
                (base.red * 255f * f).roundToInt().coerceIn(0, 255),
                (base.green * 255f * f).roundToInt().coerceIn(0, 255),
                (base.blue * 255f * f).roundToInt().coerceIn(0, 255)
            )
        }

        fun halfBand(base: Color, x: Float, wid: Float, center: Float, ampH: Float, up: Boolean) {
            val segs = 3
            val segH = ampH / segs
            for (s in 0 until segs) {
                val dl = (s + 0.5f) / segs
                val col = shaded(base, dl)
                val d0 = s * segH
                val d1 = d0 + segH
                val yA = if (up) center - d1 else center + d0
                val yB = if (up) center - d0 else center + d1
                val yTop = if (up) max(top, yA) else max(top, yA)
                val yBot = if (up) min(center, yB) else min(h, yB)
                if (yBot > yTop) drawRect(col, Offset(x, yTop), Size(wid, yBot - yTop))
            }
        }

        val blocks = peaks.size / 4
        if (blocks >= 1 && peakRate > 0f) {
            val cols = w.roundToInt().coerceIn(1, MAX_COLS)
            val colW = w / cols
            val colSpan = span / cols
            for (c in 0 until cols) {
                val t0 = viewStart + c * colSpan
                val t1 = t0 + colSpan
                val b0 = floor(t0 * peakRate).toInt()
                val b1 = max(b0 + 1, ceil(t1 * peakRate).toInt())
                var ampL = 0f
                var ampR = 0f
                var any = false
                for (b in b0 until b1) {
                    if (b < 0 || b >= blocks) continue
                    any = true
                    val k = b * 4
                    val al = max(abs(peaks[k]), abs(peaks[k + 1]))
                    val ar = max(abs(peaks[k + 2]), abs(peaks[k + 3]))
                    if (al > ampL) ampL = al
                    if (ar > ampR) ampR = ar
                }
                if (!any) continue
                ampL = (ampL * gain).coerceIn(0f, 1.3f)
                ampR = (ampR * gain).coerceIn(0f, 1.3f)
                var cr = FALLBACK_R
                var cg = FALLBACK_G
                var cb = FALLBACK_B
                if (bandsValid) {
                    val f0 = floor((t0 * sampleRate - b8nfft * 0.5f) / b8hop).toInt().coerceIn(0, b8count - 1)
                    var f1 = ceil((t1 * sampleRate - b8nfft * 0.5f) / b8hop).toInt().coerceIn(0, b8count)
                    if (f1 <= f0) f1 = f0 + 1
                    for (j in 0 until 8) b8[j] = 0f
                    for (f in f0 until f1) {
                        val o = f * 8
                        for (j in 0 until 8) b8[j] += (bands8[o + j].toInt() and 0xFF).toFloat()
                    }
                    val inv = 1f / (f1 - f0)
                    for (j in 0 until 8) b8[j] *= inv
                    val rgb = waveColorFromBands8(b8)
                    cr = (rgb shr 16) and 0xFF
                    cg = (rgb shr 8) and 0xFF
                    cb = rgb and 0xFF
                }
                val color = Color(cr, cg, cb)
                val x = c * colW
                halfBand(color, x, colW + 0.6f, yc, ampL * half, up = true)
                halfBand(color, x, colW + 0.6f, ycR, ampR * half, up = false)
            }
        }

        // Rejilla de beats y marcas en la tira superior.
        if (beatPeriod > 0f) {
            val viewEnd = viewStart + span
            var k = floor(((viewStart - beatOrigin) / beatPeriod).toDouble()).toLong().coerceAtLeast(0L)
            var t = beatOrigin + k * beatPeriod
            var guard = 0
            while (t < viewStart - 1e-4f && guard < 8) { k++; t += beatPeriod; guard++ }
            val gridCol = Color.White.copy(alpha = 70f / 255f)
            val tickW = 1.dp.toPx()
            while (t <= viewEnd + 1e-4f && k < 100000L) {
                if (t >= viewStart) {
                    val x = ((t - viewStart) / span * w).coerceIn(0f, w)
                    val bar = k % 4L == 0L
                    drawLine(gridCol, Offset(x, top), Offset(x, h), tickW)
                    val tickCol = if (bar) XAccent else Color(0xFF8A8AA2)
                    drawLine(
                        tickCol,
                        Offset(x, max(top, stripH - 8.dp.toPx())),
                        Offset(x, stripH - 1f),
                        tickW + if (bar) tickW else 0f
                    )
                }
                k++
                t += beatPeriod
            }
        }

        // Linea central sutil.
        val ycl = top + avail / 2f
        drawLine(Color.White.copy(alpha = 16f / 255f), Offset(0f, ycl), Offset(w, ycl), 1f)

        // Playhead con triangulo.
        val px = ((posSec - viewStart) / span * w).coerceIn(-3f, w + 3f)
        if (px >= -3f && px <= w + 3f) {
            drawLine(XAccent.copy(alpha = 70f / 255f), Offset(px, 0f), Offset(px, h), 5.dp.toPx())
            drawLine(Color.White, Offset(px, 0f), Offset(px, h), 1.6.dp.toPx())
            val tri = Path().apply {
                moveTo(px - 5.dp.toPx(), 0f)
                lineTo(px + 5.dp.toPx(), 0f)
                lineTo(px, 8.dp.toPx())
                close()
            }
            drawPath(tri, Color.White)
        }
    }
}
