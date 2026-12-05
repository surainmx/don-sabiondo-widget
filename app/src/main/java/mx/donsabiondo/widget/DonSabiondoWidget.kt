package mx.donsabiondo.widget

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.actionStartActivity
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.state.updateAppWidgetState
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.content.Intent
import android.net.Uri

/**
 * Widget de Don Sabiondo: muestra la variante del zorro según el clima actual
 * de Querétaro. Al tocarlo abre https://muse.ai en el navegador.
 */
class DonSabiondoWidget : GlanceAppWidget() {

    companion object {
        val KEY_IMAGE = intPreferencesKey("fox_image")
        val KEY_TEXT = stringPreferencesKey("fox_text")
    }

    override suspend fun provideGlance(context: Context, id: GlanceId) {
        val prefs = currentState<Preferences>()
        val imageRes = prefs[KEY_IMAGE] ?: R.drawable.fox_normal
        val text = prefs[KEY_TEXT] ?: "Don Sabiondo"

        provideContent {
            Box(
                modifier = GlanceModifier
                    .fillMaxSize()
                    .clickable(
                        actionStartActivity(
                            Intent(Intent.ACTION_VIEW, Uri.parse("https://muse.ai"))
                        )
                    ),
                contentAlignment = Alignment.BottomCenter
            ) {
                Image(
                    provider = ImageProvider(imageRes),
                    contentDescription = "Don Sabiondo",
                    modifier = GlanceModifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                Text(
                    text = text,
                    style = TextStyle(
                        color = ColorProvider(Color.White),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = GlanceModifier
                        .padding(8.dp)
                        .background(ColorProvider(Color(0x80000000)))
                        .padding(6.dp)
                )
            }
        }
    }
}

/** Actualiza todas las instancias del widget con una imagen y un texto. */
object WidgetUpdater {
    suspend fun updateAll(context: Context, imageRes: Int, text: String) {
        val manager = GlanceAppWidgetManager(context)
        val ids = manager.getGlanceIds(DonSabiondoWidget::class.java)
        for (id in ids) {
            updateAppWidgetState(context, id) { prefs ->
                prefs[DonSabiondoWidget.KEY_IMAGE] = imageRes
                prefs[DonSabiondoWidget.KEY_TEXT] = text
            }
            DonSabiondoWidget().update(context, id)
        }
    }

    /** Cambia solo la imagen, conservando el texto del clima. */
    suspend fun updateImageOnly(context: Context, imageRes: Int) {
        updateAll(context, imageRes, WidgetStore.getWeatherText(context))
    }
}
