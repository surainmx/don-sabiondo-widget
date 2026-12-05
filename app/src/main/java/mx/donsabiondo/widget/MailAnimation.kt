package mx.donsabiondo.widget

import android.content.Context
import android.os.Handler
import android.os.Looper
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/**
 * Animación de correo: cuando llega un correo nuevo, el zorro saca una carta
 * del buzón. Los widgets no pueden reproducir video, así que es una animación
 * por cuadros: se van mostrando las 5 imágenes (mail_1..mail_5) con pausas
 * de ~450 ms y al final se vuelve al look del clima.
 *
 * Se dispara desde MailListenerService. Si el usuario no concedió el acceso
 * a notificaciones, la animación simplemente nunca se dispara y el widget
 * sigue funcionando normal.
 */
object MailAnimation {
    private val handler = Handler(Looper.getMainLooper())
    private var playing = false

    private val frames = listOf(
        R.drawable.mail_1,
        R.drawable.mail_2,
        R.drawable.mail_3,
        R.drawable.mail_4,
        R.drawable.mail_5
    )

    fun play(context: Context) {
        if (playing) return
        playing = true
        val appContext = context.applicationContext
        var index = 0
        val step = object : Runnable {
            override fun run() {
                CoroutineScope(Dispatchers.IO).launch {
                    if (index < frames.size) {
                        WidgetUpdater.updateImageOnly(appContext, frames[index])
                        index++
                        handler.postDelayed(this@step, 450)
                    } else {
                        // Pausa con la carta en alto y luego vuelve al clima.
                        kotlinx.coroutines.delay(1200)
                        WidgetUpdater.updateImageOnly(
                            appContext,
                            WidgetStore.getWeatherImage(appContext)
                        )
                        playing = false
                    }
                }
            }
        }
        handler.post(step)
    }
}
