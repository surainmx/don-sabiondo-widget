package mx.donsabiondo.wallpaper

import android.content.Context
import android.content.Intent
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.net.HttpURLConnection
import java.net.URL
import java.util.concurrent.TimeUnit
import org.json.JSONObject
import kotlin.math.roundToInt

/**
 * Consulta el clima actual de Querétaro en Open-Meteo (gratis, sin API key)
 * y guarda qué imagen del campo toca mostrar. Avisa al live wallpaper con
 * un broadcast para que cambie la imagen (con un fundido suave).
 * Corre cada ~2 horas (trabajo periódico) y una vez al abrir la app.
 */
class WallpaperRefreshWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val (imageRes, text) = fetchWeather()
            WallpaperStore.saveWeather(applicationContext, imageRes, text)
            applicationContext.sendBroadcast(
                Intent(FieldWallpaperService.ACTION_WEATHER_UPDATED)
            )
            Result.success()
        } catch (e: Exception) {
            // Si falla (sin internet, etc.) no se reintenta agresivamente:
            // el próximo ciclo periódico lo intenta de nuevo y el fondo
            // conserva la última imagen conocida.
            Result.success()
        }
    }

    private fun fetchWeather(): Pair<Int, String> {
        val url = URL(
            "https://api.open-meteo.com/v1/forecast" +
                "?latitude=20.59&longitude=-100.39" +
                "&current=temperature_2m,apparent_temperature,weather_code,wind_speed_10m,is_day" +
                "&timezone=America%2FMexico_City"
        )
        val conn = url.openConnection() as HttpURLConnection
        conn.connectTimeout = 10_000
        conn.readTimeout = 10_000
        val json = conn.inputStream.bufferedReader().use { it.readText() }
        val current = JSONObject(json).getJSONObject("current")
        val temp = current.getDouble("temperature_2m")
        // Sensación térmica: temperatura aparente si viene, si no la normal.
        val feelsLike = if (current.has("apparent_temperature") &&
            !current.isNull("apparent_temperature")
        ) {
            current.getDouble("apparent_temperature")
        } else {
            temp
        }
        val code = current.getInt("weather_code")
        val wind = current.getDouble("wind_speed_10m")
        val isDay = current.getInt("is_day") == 1
        val imageRes = WallpaperMapper.map(code, wind, isDay, feelsLike)
        val text = "${temp.roundToInt()}° · ${WallpaperMapper.label(code, isDay, feelsLike)}"
        return imageRes to text
    }

    companion object {
        private const val UNIQUE_NAME = "wallpaper-weather-refresh"

        fun enqueue(context: Context, immediate: Boolean) {
            val workManager = WorkManager.getInstance(context)
            val periodic = PeriodicWorkRequestBuilder<WallpaperRefreshWorker>(2, TimeUnit.HOURS)
                .setConstraints(
                    Constraints.Builder()
                        .setRequiredNetworkType(NetworkType.CONNECTED)
                        .build()
                )
                .build()
            workManager.enqueueUniquePeriodicWork(
                UNIQUE_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                periodic
            )
            if (immediate) {
                workManager.enqueue(OneTimeWorkRequestBuilder<WallpaperRefreshWorker>().build())
            }
        }
    }
}
