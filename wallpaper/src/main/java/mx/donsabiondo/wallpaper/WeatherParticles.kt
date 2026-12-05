package mx.donsabiondo.wallpaper

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.sin
import kotlin.random.Random

/**
 * Partículas animadas sobre el fondo del campo: gotas de lluvia, copos de
 * nieve y hojas que cruzan con el viento. Las partículas son pocas y
 * translúcidas para que la casita siempre se siga viendo, y la animación
 * solo corre mientras el fondo está visible (la arranca y la para el
 * Engine). Velocidades y tamaños relativos a la altura de la superficie,
 * para que se vean igual en cualquier teléfono.
 */
class WeatherParticles {

    enum class Mode { NONE, RAIN, SNOW, LEAVES }

    private data class P(
        var x: Float,
        var y: Float,
        var vx: Float,
        var vy: Float,
        var size: Float,
        var phase: Float,
        var swayAmp: Float,
        var swayFreq: Float,
        var alpha: Int,
        var color: Int,
        var rot: Float,
        var rotSpeed: Float
    )

    private var mode = Mode.NONE
    private var width = 0
    private var height = 0
    private var timeSec = 0f
    private val parts = ArrayList<P>()
    private val paint = Paint().apply {
        isAntiAlias = true
        strokeCap = Paint.Cap.ROUND
    }
    private val leafRect = RectF()
    private val rnd = Random(System.nanoTime())

    fun currentMode(): Mode = mode

    /** Cambia el modo (y el tamaño) y siembra las partículas de nuevo. */
    fun setMode(newMode: Mode, w: Int, h: Int) {
        if (newMode == mode && w == width && h == height) return
        mode = newMode
        width = w
        height = h
        parts.clear()
        if (mode == Mode.NONE || w <= 0 || h <= 0) return
        val count = when (mode) {
            Mode.RAIN -> 70
            Mode.SNOW -> 50
            Mode.LEAVES -> 24
            Mode.NONE -> 0
        }
        repeat(count) { parts.add(spawn(randomY = true)) }
    }

    /** Avanza la animación dtSegundos (segundos desde el cuadro anterior). */
    fun update(dtSec: Float) {
        if (mode == Mode.NONE) return
        timeSec += dtSec
        val dt = dtSec.coerceIn(0f, 0.1f)
        val it = parts.iterator()
        while (it.hasNext()) {
            val p = it.next()
            // Vaivén lateral: seno sobre el tiempo, distinto por partícula.
            val sway = sin(timeSec * p.swayFreq * 2f * PI.toFloat() + p.phase) * p.swayAmp
            p.x += (p.vx + sway) * dt
            p.y += p.vy * dt
            p.rot += p.rotSpeed * dt
            if (isOffScreen(p)) {
                it.remove()
                parts.add(spawn(randomY = false))
            }
        }
    }

    /** Dibuja las partículas sobre el lienzo del fondo. */
    fun draw(canvas: Canvas) {
        if (mode == Mode.NONE) return
        when (mode) {
            Mode.RAIN -> {
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = (height * 0.0016f).coerceAtLeast(2f)
                for (p in parts) {
                    paint.color = p.color
                    paint.alpha = p.alpha
                    // Trazo fino ligeramente inclinado, como lluvia con viento.
                    canvas.drawLine(p.x, p.y, p.x - p.size * 0.16f, p.y - p.size, paint)
                }
            }
            Mode.SNOW -> {
                paint.style = Paint.Style.FILL
                for (p in parts) {
                    paint.color = p.color
                    paint.alpha = p.alpha
                    canvas.drawCircle(p.x, p.y, p.size, paint)
                }
            }
            Mode.LEAVES -> {
                paint.style = Paint.Style.FILL
                for (p in parts) {
                    paint.color = p.color
                    paint.alpha = p.alpha
                    val half = p.size / 2f
                    leafRect.set(-half, -half * 0.55f, half, half * 0.55f)
                    canvas.save()
                    canvas.translate(p.x, p.y)
                    canvas.rotate(p.rot)
                    canvas.drawOval(leafRect, paint)
                    canvas.restore()
                }
            }
            Mode.NONE -> Unit
        }
    }

    private fun isOffScreen(p: P): Boolean {
        val m = 60f
        return when (mode) {
            Mode.RAIN, Mode.SNOW -> p.y - p.size > height + m
            Mode.LEAVES -> p.x - p.size > width + m || p.y - p.size > height + m
            Mode.NONE -> true
        }
    }

    /** Crea una partícula nueva (arriba si entra por arriba, o a la izquierda). */
    private fun spawn(randomY: Boolean): P {
        val w = width.toFloat()
        val h = height.toFloat()
        return when (mode) {
            Mode.RAIN -> {
                val speed = h * rnd.nextFloat().let { 0.55f + it * 0.45f }
                P(
                    x = rnd.nextFloat() * (w + 80f) - 40f,
                    y = if (randomY) rnd.nextFloat() * h else -40f,
                    vx = speed * 0.16f,
                    vy = speed,
                    size = h * (0.018f + rnd.nextFloat() * 0.017f),
                    phase = rnd.nextFloat() * 2f * PI.toFloat(),
                    swayAmp = 0f,
                    swayFreq = 0f,
                    alpha = 110 + rnd.nextInt(60),
                    color = Color.rgb(200, 215, 235),
                    rot = 0f,
                    rotSpeed = 0f
                )
            }
            Mode.SNOW -> {
                P(
                    x = rnd.nextFloat() * w,
                    y = if (randomY) rnd.nextFloat() * h else -10f,
                    vx = 0f,
                    vy = h * (0.03f + rnd.nextFloat() * 0.04f),
                    size = h * (0.002f + rnd.nextFloat() * 0.0025f),
                    phase = rnd.nextFloat() * 2f * PI.toFloat(),
                    swayAmp = 10f + rnd.nextFloat() * 22f,
                    swayFreq = 0.4f + rnd.nextFloat() * 0.6f,
                    alpha = 170 + rnd.nextInt(60),
                    color = Color.WHITE,
                    rot = 0f,
                    rotSpeed = 0f
                )
            }
            Mode.LEAVES -> {
                val leafColors = intArrayOf(
                    0xFF8FAE5D.toInt(), 0xFFB7C95C.toInt(),
                    0xFFD9A441.toInt(), 0xFF7FA650.toInt()
                )
                P(
                    x = if (randomY) rnd.nextFloat() * w else -30f,
                    y = rnd.nextFloat() * h * 0.8f,
                    vx = w * (0.05f + rnd.nextFloat() * 0.09f),
                    vy = h * (0.008f + rnd.nextFloat() * 0.02f),
                    size = 12f + rnd.nextFloat() * 10f,
                    phase = rnd.nextFloat() * 2f * PI.toFloat(),
                    swayAmp = 12f + rnd.nextFloat() * 22f,
                    swayFreq = 0.6f + rnd.nextFloat() * 0.9f,
                    alpha = 190 + rnd.nextInt(50),
                    color = leafColors[rnd.nextInt(leafColors.size)],
                    rot = rnd.nextFloat() * 360f,
                    rotSpeed = (rnd.nextFloat() - 0.5f) * 240f
                )
            }
            Mode.NONE -> P(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 255, Color.WHITE, 0f, 0f)
        }
    }
}
