package mx.donsabiondo.widget

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView

/**
 * Pantalla mínima de la app. No es lo principal (lo principal es el widget):
 * explica qué hace, abre los ajustes de acceso a notificaciones para la
 * animación de correo y ofrece fijar el widget en la pantalla de inicio.
 */
class MainActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 64, 48, 64)
        }

        val title = TextView(this).apply {
            text = "Don Sabiondo Widget"
            textSize = 24f
        }
        val info = TextView(this).apply {
            text = "El zorro cambia según el clima de Querétaro: frío, viento, " +
                "lluvia, calor, nieve, noche o normal. Se actualiza cada 2 horas. " +
                "Al tocar el widget se abre muse.ai.\n\n" +
                "Si llega un correo nuevo a Gmail, el zorro saca una carta del buzón. " +
                "Para eso hay que permitir el acceso a notificaciones.\n\n" +
                "Para poner el widget: mantén presionada la pantalla de inicio > " +
                "Widgets > Don Sabiondo Widget. También puedes intentarlo en la " +
                "pantalla de bloqueo (Ajustes > Pantalla de inicio y estilo > " +
                "Personalizar > + Agregar widget), aunque Honor solo lista ahí " +
                "sus propios widgets y los de algunas apps."
            textSize = 16f
            setPadding(0, 24, 0, 24)
        }
        val btnNotif = Button(this).apply {
            text = "Permitir acceso a notificaciones"
            setOnClickListener {
                startActivity(Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))
            }
        }
        val btnPin = Button(this).apply {
            text = "Agregar widget a la pantalla"
            setOnClickListener { pinWidget() }
        }

        layout.addView(title)
        layout.addView(info)
        layout.addView(btnNotif)
        layout.addView(btnPin)
        setContentView(layout)
    }

    private fun pinWidget() {
        val manager = getSystemService(AppWidgetManager::class.java)
        val provider = ComponentName(this, DonSabiondoWidgetReceiver::class.java)
        if (manager.isRequestPinAppWidgetSupported) {
            manager.requestPinAppWidget(provider, null, null)
        }
    }
}
