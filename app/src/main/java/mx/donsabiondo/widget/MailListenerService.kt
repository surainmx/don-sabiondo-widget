package mx.donsabiondo.widget

import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification

/**
 * Escucha las notificaciones del teléfono. Cuando llega una notificación de
 * Gmail (paquete com.google.android.gm) dispara la animación del zorro
 * sacando la carta del buzón.
 *
 * Requiere el permiso "Acceso a notificaciones" (Ajustes > Aplicaciones >
 * Acceso especial > Acceso a notificaciones > Don Sabiondo Widget).
 * La app guía al usuario a esa pantalla desde MainActivity. Si el permiso
 * no está concedido, este servicio nunca recibe nada: el widget sigue
 * funcionando normal, solo sin la animación de correo.
 */
class MailListenerService : NotificationListenerService() {

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn?.packageName == "com.google.android.gm") {
            MailAnimation.play(applicationContext)
        }
    }
}
