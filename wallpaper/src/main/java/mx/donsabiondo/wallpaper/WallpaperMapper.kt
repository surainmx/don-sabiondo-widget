package mx.donsabiondo.wallpaper

/**
 * Mapea el clima actual de Querétaro (Open-Meteo) a una de las 10 imágenes
 * del campo con la casita. Es siempre EL MISMO lugar: solo cambia el clima
 * y la hora del día. Prioridad: nieve > lluvia > viento > frío (de día o
 * de noche) > calor (de día) > noche > nublado > día soleado. La noche es
 * obvia: cielo oscuro, luna y estrellas, y las ventanas de la casita
 * prendidas. Frío = sensación térmica < 12 °C; calor = >= 30 °C (mismos
 * umbrales que el widget del zorro). La sensación térmica es la
 * temperatura aparente de Open-Meteo, o la temperatura normal si no viene.
 */
object WallpaperMapper {

    fun map(code: Int, windKmh: Double, isDay: Boolean, feelsLikeC: Double): Int {
        return when {
            code in listOf(71, 73, 75, 77, 85, 86) -> R.drawable.wallpaper_snow
            code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99) ->
                if (isDay) R.drawable.wallpaper_day_rain else R.drawable.wallpaper_night_rain
            windKmh >= 25 -> R.drawable.wallpaper_day_wind
            !isDay && feelsLikeC < 12 -> R.drawable.wallpaper_night_cold
            isDay && feelsLikeC < 12 -> R.drawable.wallpaper_day_cold
            isDay && feelsLikeC >= 30 -> R.drawable.wallpaper_day_hot
            !isDay -> R.drawable.wallpaper_night_clear
            code in listOf(1, 2, 3, 45, 48) -> R.drawable.wallpaper_day_cloudy
            else -> R.drawable.wallpaper_day_sunny
        }
    }

    /** Etiqueta corta en español para el código de clima WMO de Open-Meteo. */
    fun label(code: Int, isDay: Boolean, feelsLikeC: Double? = null): String {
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
        val tempTag = when {
            feelsLikeC == null -> ""
            feelsLikeC < 12 -> " · Frío"
            feelsLikeC >= 30 -> " · Calor"
            else -> ""
        }
        val nightTag = if (isDay) "" else " · noche"
        return "$base$tempTag$nightTag"
    }
}
