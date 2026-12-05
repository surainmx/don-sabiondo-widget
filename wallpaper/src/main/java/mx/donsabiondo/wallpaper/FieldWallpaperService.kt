package mx.donsabiondo.wallpaper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import androidx.core.content.ContextCompat

/**
 * Live wallpaper: un campo con una casita al fondo. Es siempre EL MISMO
 * lugar; la imagen cambia según el clima actual de Querétaro (Open-Meteo,
 * consultado cada ~2 h por [WallpaperRefreshWorker]) y distingue el día
 * de la noche (is_day de Open-Meteo). Al cambiar el clima, la imagen
 * nueva entra con un fundido suave. Al deslizar entre pantallas, el fondo
 * se mueve un poco (parallax).
 */
class FieldWallpaperService : WallpaperService() {

    companion object {
        const val ACTION_WEATHER_UPDATED = "mx.donsabiondo.wallpaper.WEATHER_UPDATED"
    }

    override fun onCreateEngine(): Engine = FieldEngine()

    inner class FieldEngine : Engine() {

        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint()

        private var currentBitmap: Bitmap? = null
        private var currentRes = 0
        private var nextBitmap: Bitmap? = null
        private var fadeProgress = 1f
        private var fading = false
        private var xOffset = 0.5f
        private var surfaceW = 0
        private var surfaceH = 0

        // Partículas animadas (lluvia, nieve, hojas) sobre la imagen.
        private val particles = WeatherParticles()
        private var visible = false
        private var lastFrameMs = 0L
        private var nextRes = 0

        private val weatherReceiver = object : BroadcastReceiver() {
            override fun onReceive(context: Context, intent: Intent) {
                refreshImage(fade = true)
            }
        }

        private val fadeStep = object : Runnable {
            override fun run() {
                if (!fading) return
                fadeProgress += 0.08f
                if (fadeProgress >= 1f) {
                    fadeProgress = 1f
                    fading = false
                    currentBitmap?.recycle()
                    currentBitmap = nextBitmap
                    nextBitmap = null
                    currentRes = nextRes
                }
                draw()
                if (fading) handler.postDelayed(this, 40)
            }
        }

        // Bucle de partículas: ~30 fps, solo mientras el fondo está visible.
        private val particleStep = object : Runnable {
            override fun run() {
                if (!visible || particles.currentMode() == WeatherParticles.Mode.NONE) return
                val now = SystemClock.uptimeMillis()
                val dt = if (lastFrameMs == 0L) 0.033f
                else ((now - lastFrameMs) / 1000f).coerceIn(0f, 0.1f)
                lastFrameMs = now
                particles.update(dt)
                draw()
                handler.postDelayed(this, 33)
            }
        }

        override fun onCreate(holder: SurfaceHolder) {
            super.onCreate(holder)
            ContextCompat.registerReceiver(
                this@FieldWallpaperService,
                weatherReceiver,
                IntentFilter(ACTION_WEATHER_UPDATED),
                ContextCompat.RECEIVER_NOT_EXPORTED
            )
            refreshImage(fade = false)
        }

        override fun onDestroy() {
            super.onDestroy()
            try {
                unregisterReceiver(weatherReceiver)
            } catch (_: IllegalArgumentException) {
                // Ya no estaba registrado.
            }
            handler.removeCallbacks(fadeStep)
            handler.removeCallbacks(particleStep)
            currentBitmap?.recycle()
            nextBitmap?.recycle()
            currentBitmap = null
            nextBitmap = null
        }

        override fun onSurfaceChanged(
            holder: SurfaceHolder, format: Int, width: Int, height: Int
        ) {
            super.onSurfaceChanged(holder, format, width, height)
            surfaceW = width
            surfaceH = height
            // Re-escalar las imágenes al nuevo tamaño de superficie.
            currentBitmap = currentBitmap?.let { rescale(it) }
            nextBitmap = nextBitmap?.let { rescale(it) }
            // Re-sembrar las partículas al nuevo tamaño.
            particles.setMode(particles.currentMode(), surfaceW, surfaceH)
            draw()
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            handler.removeCallbacks(fadeStep)
            handler.removeCallbacks(particleStep)
            fading = false
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            this.visible = visible
            if (visible) {
                // Al volver a verse, comprobar si el clima cambió mientras
                // el fondo no estaba visible.
                refreshImage(fade = false)
                draw()
                startParticles()
            } else {
                // Invisible: parar la animación para no gastar batería.
                stopParticles()
            }
        }

        override fun onOffsetsChanged(
            xOffset: Float, yOffset: Float,
            xOffsetStep: Float, yOffsetStep: Float,
            xPixelOffset: Int, yPixelOffset: Int
        ) {
            super.onOffsetsChanged(
                xOffset, yOffset, xOffsetStep, yOffsetStep, xPixelOffset, yPixelOffset
            )
            this.xOffset = xOffset
            draw()
        }

        /** Lee la imagen que toca del clima guardado y la prepara. */
        private fun refreshImage(fade: Boolean) {
            val res = WallpaperStore.getWeatherImage(this@FieldWallpaperService)
            if (res == currentRes && currentBitmap != null) return
            val decoded = decode(res) ?: return
            val scaled = rescale(decoded)
            if (decoded !== scaled) decoded.recycle()
            if (fade && currentBitmap != null && surfaceW > 0) {
                nextBitmap?.recycle()
                nextBitmap = scaled
                nextRes = res
                fadeProgress = 0f
                fading = true
                handler.removeCallbacks(fadeStep)
                handler.post(fadeStep)
                updateParticlesFor(res)
            } else {
                currentBitmap?.recycle()
                nextBitmap?.recycle()
                nextBitmap = null
                fading = false
                currentBitmap = scaled
                currentRes = res
                updateParticlesFor(res)
                draw()
            }
        }

        private fun decode(res: Int): Bitmap? {
            val options = BitmapFactory.Options().apply {
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            return BitmapFactory.decodeResource(resources, res, options)
        }

        /** Escala el bitmap para cubrir toda la superficie (recorte centrado). */
        private fun rescale(src: Bitmap): Bitmap {
            if (surfaceW <= 0 || surfaceH <= 0) return src
            val scale = maxOf(
                surfaceW.toFloat() / src.width,
                surfaceH.toFloat() / src.height
            )
            val w = (src.width * scale).toInt()
            val h = (src.height * scale).toInt()
            return if (w == src.width && h == src.height) src
            else Bitmap.createScaledBitmap(src, w, h, true)
        }

        private fun draw() {
            val holder = surfaceHolder
            val current = currentBitmap ?: return
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas == null) return
                drawBitmap(canvas, current, 1f)
                val next = nextBitmap
                if (fading && next != null) {
                    drawBitmap(canvas, next, fadeProgress)
                }
                // Partículas animadas (lluvia, nieve u hojas) encima.
                particles.draw(canvas)
            } finally {
                if (canvas != null) {
                    try {
                        holder.unlockCanvasAndPost(canvas)
                    } catch (_: IllegalArgumentException) {
                        // La superficie ya no existe.
                    }
                }
            }
        }

        /** Qué animación toca según la imagen del clima actual. */
        private fun modeFor(res: Int): WeatherParticles.Mode = when (res) {
            R.drawable.wallpaper_day_rain,
            R.drawable.wallpaper_night_rain -> WeatherParticles.Mode.RAIN
            R.drawable.wallpaper_snow -> WeatherParticles.Mode.SNOW
            R.drawable.wallpaper_day_wind -> WeatherParticles.Mode.LEAVES
            else -> WeatherParticles.Mode.NONE
        }

        /** Ajusta las partículas a la imagen nueva y arranca o para el bucle. */
        private fun updateParticlesFor(res: Int) {
            particles.setMode(modeFor(res), surfaceW, surfaceH)
            if (particles.currentMode() == WeatherParticles.Mode.NONE) stopParticles()
            else startParticles()
        }

        private fun startParticles() {
            if (!visible || particles.currentMode() == WeatherParticles.Mode.NONE) return
            handler.removeCallbacks(particleStep)
            lastFrameMs = 0L
            handler.post(particleStep)
        }

        private fun stopParticles() {
            handler.removeCallbacks(particleStep)
        }

        /** Dibuja el bitmap cubriendo la superficie, con parallax horizontal. */
        private fun drawBitmap(canvas: Canvas, bitmap: Bitmap, alpha: Float) {
            paint.alpha = (alpha * 255).toInt().coerceIn(0, 255)
            val extraW = (bitmap.width - surfaceW).coerceAtLeast(0)
            val left = -(extraW * xOffset)
            val top = ((surfaceH - bitmap.height) / 2).toFloat()
            canvas.drawBitmap(bitmap, left, top, paint)
        }
    }
}
