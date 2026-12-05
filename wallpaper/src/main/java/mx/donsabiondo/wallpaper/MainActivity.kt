package mx.donsabiondo.wallpaper

import android.app.Activity
import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Pantalla mínima de la app. No es lo principal (lo principal es el fondo
 * animado): explica qué hace, muestra el clima actual que está dibujando
 * y abre el selector de fondos de pantalla para activarlo.
 */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Al abrir la app, pedir el clima actual y programar el refresco.
        WallpaperRefreshWorker.enqueue(this, immediate = true)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }

        val title = TextView(this).apply {
            text = "Campo Animado"
            textSize = 24f
        }
        val info = TextView(this).apply {
            text = "Un campo con una casita al fondo, que cambia con el clima " +
                "de Querétaro: día soleado, nublado, lluvia, viento, nieve, " +
                "frío y calor, y de noche el cielo se oscurece y se prenden " +
                "las luces de la casita. Cuando llueve caen gotas, cuando " +
                "nieva caen copos y con viento vuelan hojas por el campo. " +
                "Siempre es el mismo lugar, solo cambia el clima. " +
                "Se actualiza solo cada 2 horas.\n\n" +
                "Clima actual: ${WallpaperStore.getWeatherText(this@MainActivity)}"
            textSize = 16f
            setPadding(0, 24, 0, 24)
        }
        val btnSet = Button(this).apply {
            text = "Poner como fondo de pantalla"
            setOnClickListener { openLiveWallpaperPicker() }
        }

        layout.addView(title)
        layout.addView(info)
        layout.addView(btnSet)
        setContentView(layout)
    }

    private fun openLiveWallpaperPicker() {
        val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
            putExtra(
                WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                ComponentName(this@MainActivity, FieldWallpaperService::class.java)
            )
        }
        startActivity(intent)
    }
}
