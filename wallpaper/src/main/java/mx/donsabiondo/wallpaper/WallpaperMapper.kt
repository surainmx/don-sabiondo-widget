package mx.donsabiondo.wallpaper

/**
 * Mapea el clima actual de Querétaro (Open-Meteo) a una de las 7 imágenes
 * del campo con la casita. Es siempre EL MISMO lugar: solo cambia el clima
 * y la hora del día. Prioridad: nieve > lluvia > viento > noche > nublado
 * > día soleado. La noche es obvia: cielo oscuro, luna y estrellas, y las
 * ventanas de la casita prendidas.
 */
object WallpaperMapper {

    fun map(code: Int, windKmh: Double, isDay: Boolean): Int {
        return when {
            code in listOf(71, 73, 75, 77, 85, 86) -> R.drawable.wallpaper_snow
            code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99) ->
                if (isDay) R.drawable.wallpaper_day_rain else R.drawable.wallpaper_night_rain
            windKmh >= 25 -> R.drawable.wallpaper_day_wind
            !isDay -> R.drawable.wallpaper_night_clear
            code in listOf(1, 2, 3, 45, 48) -> R.drawable.wallpaper_day_cloudy
            else -> R.drawable.wallpaper_day_sunny
        }
    }

    /** Etiqueta corta en español para el código de clima WMO de Open-Meteo. */
    fun label(code: Int, isDay: Boolean): String {
        val base = when (code) {
            0 -> "Despejado"
            1, 2, 3 -> "Nublado"
            45, 48 -> "Niebla"
            51, 53, 55 -> "Llovizna"
            56, 57 -> "Llovizna helada"
            61, 63, 65 -> "Lluvia"
            66, 67 -> "Lluvia helada"
            71, 73, 75 -> "Nieve"
            77 -> "Granizo"
            80, 81, 82 -> "Chubascos"
            85, 86 -> "Chubascos de nieve"
            95 -> "Tormenta"
            96, 99 -> "Tormenta con granizo"
            else -> "Clima"
        }
        return if (isDay) base else "$base · noche"
    }
}
