package mx.donsabiondo.widget

import android.content.Context
import android.content.SharedPreferences

/**
 * Guarda el último clima conocido en SharedPreferences para que la animación
 * de correo pueda volver al look del clima cuando termina.
 */
object WidgetStore {
    private const val NAME = "don_sabiondo_widget"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun saveWeather(context: Context, imageRes: Int, text: String) {
        prefs(context).edit()
            .putInt("last_weather_image", imageRes)
            .putString("last_weather_text", text)
            .apply()
    }

    fun getWeatherImage(context: Context): Int =
        prefs(context).getInt("last_weather_image", R.drawable.fox_normal)

    fun getWeatherText(context: Context): String =
        prefs(context).getString("last_weather_text", "Don Sabiondo") ?: "Don Sabiondo"
}
