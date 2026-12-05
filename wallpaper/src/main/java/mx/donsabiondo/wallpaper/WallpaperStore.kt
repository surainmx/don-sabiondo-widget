package mx.donsabiondo.wallpaper

import android.content.Context
import android.content.SharedPreferences

/**
 * Guarda la última imagen de fondo elegida según el clima, para que el
 * live wallpaper la dibuje aunque el worker no haya corrido todavía.
 */
object WallpaperStore {
    private const val NAME = "campo_wallpaper"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun saveWeather(context: Context, imageRes: Int, text: String) {
        prefs(context).edit()
            .putInt("last_wallpaper_image", imageRes)
            .putString("last_wallpaper_text", text)
            .apply()
    }

    fun getWeatherImage(context: Context): Int =
        prefs(context).getInt("last_wallpaper_image", R.drawable.wallpaper_day_sunny)

    fun getWeatherText(context: Context): String =
        prefs(context).getString("last_wallpaper_text", "Campo · día soleado")
            ?: "Campo · día soleado"
}
