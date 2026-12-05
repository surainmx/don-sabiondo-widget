package mx.donsabiondo.widget

/**
 * Mapea el clima actual de Querétaro (Open-Meteo) a una de las 7 variantes
 * del zorro. Prioridad: nieve > lluvia > viento > noche > frío > calor > normal.
 * Así, por ejemplo, una noche fría muestra la variante de noche (que es el
 * dato más visible), y un día con viento fuerte muestra viento aunque haga calor.
 */
object WeatherMapper {

    fun map(code: Int, tempC: Double, windKmh: Double, isDay: Boolean): Int {
        return when {
            code in listOf(71, 73, 75, 77, 85, 86) -> R.drawable.fox_nieve
            code in listOf(51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82, 95, 96, 99) ->
                R.drawable.fox_lluvia
            windKmh >= 25 -> R.drawable.fox_viento
            !isDay -> R.drawable.fox_noche
            tempC < 12 -> R.drawable.fox_frio
            tempC >= 30 -> R.drawable.fox_calor
            else -> R.drawable.fox_normal
        }
    }

    /** Etiqueta corta en español para el código de clima WMO de Open-Meteo. */
    fun label(code: Int): String = when (code) {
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
}
