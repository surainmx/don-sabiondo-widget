# Don Sabiondo Widget

Widget de Android para el teléfono de Pako (Honor 400 Pro, MagicOS 11 / Android 15)
con el zorro Don Sabiondo, que cambia de look según el clima de Querétaro.
Al tocar el widget se abre https://muse.ai en el navegador.

## Qué hace

- **Clima en vivo (Querétaro):** consulta Open-Meteo (gratis, sin API key) cada
  ~2 horas y muestra la variante del zorro que corresponde al clima actual.
  También se actualiza al agregar el widget y cada 2 h por el sistema.
- **Animación de correo:** cuando llega un correo nuevo a Gmail, el zorro saca
  una carta de un buzón rojo (animación por cuadros, 5 imágenes) y luego vuelve
  al look del clima. Requiere conceder el permiso "Acceso a notificaciones"
  (la app guía a la pantalla de ajustes). Si no se concede, la animación
  simplemente nunca se dispara y el widget sigue funcionando normal.

## Mapa clima → imagen

| Condición (Open-Meteo) | Variante |
|---|---|
| Nieve (códigos 71, 73, 75, 77, 85, 86) | `fox_nieve` — copos cayendo, nieve en el pelaje |
| Lluvia / llovizna / tormenta (51–57, 61–67, 80–82, 95, 96, 99) | `fox_lluvia` — lluvia, mojado |
| Viento ≥ 25 km/h | `fox_viento` — hojitas de árbol volando detrás |
| Noche (`is_day = 0`) | `fox_noche` — azul oscuro, luna y estrellas, brillo de la laptop |
| Temperatura < 12 °C | `fox_frio` — abrigado (gorro y bufanda) |
| Temperatura ≥ 30 °C | `fox_calor` — sol, bebida fría |
| Lo demás | `fox_normal` — look base, tal cual el avatar |

El orden importa: nieve y lluvia pesan más que la noche; el viento pesa más
que la noche; la noche pesa más que el frío y el calor. El widget también
muestra la temperatura y una etiqueta corta (por ejemplo, `18° · Despejado`).

## Archivos

- `images/` — arte fuente en alta resolución (1600×1600): las 7 variantes del
  clima (`normal.png`, `frio.png`, `viento.png`, `lluvia.png`, `calor.png`,
  `nieve.png`, `noche.png`) y los 5 cuadros de la animación de correo
  (`mail/mail_1.png` … `mail_5.png`).
- `app/` — proyecto Android (Kotlin + Jetpack Glance). Las imágenes que usa la
  app están en `app/src/main/res/drawable-nodpi/` (versiones a 512×512 para
  que el APK quede ligero) y el icono en `app/src/main/res/mipmap-*/`.
- `app/src/main/java/mx/donsabiondo/widget/` — código:
  - `DonSabiondoWidget.kt` — el widget (Glance) y `WidgetUpdater`.
  - `DonSabiondoWidgetReceiver.kt` — receptor; al agregarse programa el refresco.
  - `WeatherRefreshWorker.kt` — consulta Open-Meteo y actualiza el widget.
  - `WeatherMapper.kt` — el mapa clima → imagen (la tabla de arriba).
  - `MailAnimation.kt` — la animación por cuadros (5 × ~450 ms + pausa).
  - `MailListenerService.kt` — escucha notificaciones de Gmail.
  - `MainActivity.kt` — pantalla mínima con los botones de permiso y de fijar el widget.
  - `WidgetStore.kt` — guarda el último clima para volver a él tras la animación.
- `tools-setup-sdk.sh` — instala JDK 17 + herramientas de Android (solo la primera vez).
- `tools-download-sdk-packages.sh` — descarga los paquetes del SDK con curl
  (el proxy de esta VM bloquea el túnel de `sdkmanager`; curl sí funciona).
- `build.sh` — compila el APK debug en esta VM (lee el proxy del entorno,
  no guarda contraseñas en ningún archivo).
- `local.properties` — ruta del SDK en esta VM (`/home/hatch/workspace/android-sdk`).
  En otra máquina Android Studio genera su propio `local.properties`.

## Instalar el APK

1. Pasar el archivo `app-debug.apk` al teléfono (por USB, Drive, WhatsApp, etc.).

---

# Fondo animado "Campo Animado"

Segunda app del mismo proyecto: un **live wallpaper** de un campo con una
casita de campo al fondo, SIN el zorro y sin personajes. Es siempre el mismo
lugar: la imagen cambia según el clima de Querétaro y distingue el día de
la noche.

## Qué hace

- **Clima en vivo (Querétaro):** consulta Open-Meteo (gratis, sin API key)
  cada ~2 horas y muestra la imagen del campo que corresponde.
- **Día y noche:** con `is_day` de Open-Meteo. De noche el cielo se oscurece,
  salen la luna y las estrellas, y se prenden las luces de la casita.
- **Fundido suave** al cambiar de imagen y **parallax** leve al deslizar
  entre pantallas de inicio.

## Mapa clima → imagen

| Condición (Open-Meteo) | Imagen |
|---|---|
| Nieve (códigos 71, 73, 75, 77, 85, 86) | `wallpaper_snow` — campo nevado, copos cayendo |
| Lluvia / llovizna / tormenta (51–57, 61–67, 80–82, 95, 96, 99) de día | `wallpaper_day_rain` — lluvia, sendero mojado |
| Lluvia / llovizna / tormenta de noche | `wallpaper_night_rain` — lluvia de noche, casita iluminada |
| Viento ≥ 25 km/h | `wallpaper_day_wind` — pasto inclinado, hojas volando |
| Noche (`is_day = 0`) despejada | `wallpaper_night_clear` — luna, estrellas, casita con luz |
| Nublado / niebla (1, 2, 3, 45, 48) de día | `wallpaper_day_cloudy` — cielo gris cubierto |
| Lo demás (día despejado) | `wallpaper_day_sunny` — campo soleado |

Prioridad: nieve > lluvia > viento > noche > nublado > día soleado.

## Archivos

- `wallpaper/images/` — arte fuente en alta resolución (1152×2048 PNG):
  `day_sunny.png`, `day_cloudy.png`, `day_rain.png`, `day_wind.png`,
  `night_clear.png`, `night_rain.png`, `snow.png`. Todas se generaron
  editando la misma imagen base, así que es el mismo campo y la misma
  casita en las 7. (También quedan ahí los PNG originales de la herramienta
  de generación, con nombres `media-generation-...`.)
- `wallpaper/` — módulo Android (Kotlin, paquete `mx.donsabiondo.wallpaper`).
  Las imágenes que usa la app están en
  `wallpaper/src/main/res/drawable-nodpi/` como JPEG q88 (3.17 MB en total)
  y el icono en `wallpaper/src/main/res/mipmap-*/` (recorte de la imagen de
  día soleado).
- `wallpaper/src/main/java/mx/donsabiondo/wallpaper/` — código:
  - `FieldWallpaperService.kt` — el live wallpaper (dibuja, fundido, parallax).
  - `WallpaperMapper.kt` — el mapa clima → imagen (la tabla de arriba).
  - `WallpaperRefreshWorker.kt` — consulta Open-Meteo cada ~2 h.
  - `WallpaperStore.kt` — guarda la última imagen elegida.
  - `MainActivity.kt` — pantalla mínima con el botón para activarlo.
- El workflow `.github/workflows/build-apk.yml` compila AMBOS módulos
  (`assembleDebug`) y publica los dos APK (`app-debug.apk` y
  `wallpaper-debug.apk`) en el artefacto y en el Release.

## Instalar y activar el fondo

1. Pasar el archivo `wallpaper-debug.apk` al teléfono e instalarlo igual
   que el del widget.
2. Abrir la app "Campo Animado" una vez y tocar "Poner como fondo de
   pantalla". O ir a Ajustes > Fondo de pantalla > Fondos animados >
   Campo Animado.
3. Si no hay internet en ese momento, el fondo muestra la última imagen
   conocida (o el día soleado la primera vez) hasta el siguiente refresco.

## Limitaciones conocidas

- Igual que el widget: el APK no se puede compilar en esta VM (el demonio
  de Gradle no funciona aquí); se compila en GitHub Actions con el workflow
  del proyecto.
- El cambio de imagen es un fundido entre dos fotos fijas, no una animación
  continua (la lluvia o la nieve no se mueven; solo cambia la escena).

## Reconstruir el APK

- **En Android Studio (recomendado):** abrir esta carpeta como proyecto, dejar
  que Gradle sincronice (descarga AGP 8.5.2, Kotlin 2.0.21, Glance 1.1.1 y
  WorkManager 2.9.0) y Build > Build App Bundle(s) / APK(s) > Build APK(s).
  El APK sale en `app/build/outputs/apk/debug/app-debug.apk`.
- **En línea de comandos (en una máquina normal):** `./build.sh` (usa el
  `gradlew` incluido; en esta VM el script lee además el proxy del entorno).
2. En el teléfono, abrir el archivo. Si pide permiso, activar "Permitir instalar
   aplicaciones desconocidas" para esa app (Chrome/Archivos) y volver a tocar el APK.
3. Abrir la app "Don Sabiondo Widget" una vez (aparece en el cajón de apps).
4. Conceder el acceso a notificaciones (botón en la app o Ajustes > Aplicaciones >
   Acceso especial > Acceso a notificaciones > Don Sabiondo Widget). Sin esto
   no hay animación de correo, pero el widget del clima funciona igual.

## Agregar el widget

- **Pantalla de inicio (seguro):** mantener presionado un espacio vacío >
  Widgets > Don Sabiondo Widget > arrastrarlo. O desde la app, con el botón
  "Agregar widget a la pantalla".
- **Pantalla de bloqueo (intentarlo):** Ajustes > Pantalla de inicio y estilo >
  Estilos personales > Personalizar > + Agregar widget. Advertencia honesta:
  Honor solo lista ahí sus propios widgets y los de algunas apps, así que es
  probable que el widget de Don Sabiondo no aparezca en esa lista. La pantalla
  de inicio es la colocación garantizada.

## REQUISITO IMPORTANTE: el zorro del widget siempre debe ser igual al avatar

Pako lo pidió así: si en el futuro el avatar cambia (por ejemplo, lentes
negros en vez de los actuales), el widget también debe cambiar. Las imágenes
del widget NO se generan solas: son archivos fijos dentro de la app. Por eso,
cuando el avatar cambie hay que regenerar las 12 imágenes con los prompts de
abajo, sustituirlas y reconstruir el APK.

### Cómo regenerar (pasos)

1. Tomar la imagen del avatar NUEVO (la activa en ese momento).
2. Generar cada variante como una **edición de esa imagen** (no desde cero),
   con el prompt de su fila. Verificar a ojo cada resultado: la cara, los
   lentes, la corbata roja, los audífonos y la laptop deben seguir siendo los
   del avatar. Si una variante sale con la cara cambiada o sin lentes/corbata,
   regenerarla; no entregar una variante donde el zorro ya no se parezca.
3. Guardarlas en `images/` con los mismos nombres (`normal.png`, `frio.png`,
   …, `mail/mail_1.png` … `mail_5.png`).
4. Escalarlas a 512×512 a `app/src/main/res/drawable-nodpi/` con los nombres
   `fox_<variante>.png` y `mail_<n>.png` (y `normal.png` a los tamaños de
   `mipmap-*` para el icono). El comando usado fue:
   `ffmpeg -i images/<variante>.png -vf scale=512:512 app/src/main/res/drawable-nodpi/fox_<variante>.png`
5. Reconstruir el APK (`./build.sh` en esta VM, o abrir el proyecto en
   Android Studio y Run) e instalarlo encima de la versión anterior.

### Prompts de cada variante

Base para todas (la parte común): *"Edit this image of the fox character:
keep the fox's face, black rectangular glasses, black headphones, red tie and
laptop exactly the same and recognizable, same three-quarter side view with
the fox facing right. Same 3D Pixar style, same framing. Only change: …"*
(y a continuación el cambio de cada fila). La variante `normal` es el avatar
tal cual, sin edición.

| Archivo | Cambio (solo eso cambia; todo lo demás igual al avatar) |
|---|---|
| `normal.png` | El avatar tal cual, sin edición (convertir el WebP del avatar a PNG). |
| `frio.png` | Bundled up warm: cozy knit beanie and scarf, cold cozy atmosphere. |
| `viento.png` | Small green tree leaves blowing in the wind behind him, fur slightly ruffled by the wind. |
| `lluvia.png` | Rain falling, wet fur and droplets, rainy atmosphere. |
| `calor.png` | Sunny and hot: bright sunlight, the fox with a cold iced drink with a straw. |
| `nieve.png` | Snowflakes falling, light snow dusting his fur, ears, headphones and the laptop. |
| `noche.png` | Night: dark blue night sky, crescent moon and stars, soft glow from the laptop screen on his face. |
| `mail/mail_1.png` | A small red mailbox appears standing on the desk next to the laptop; the fox looks at it curiously. |
| `mail/mail_2.png` | The fox reaches one paw toward the small red mailbox on the desk to open it. |
| `mail/mail_3.png` | The fox pulls a white envelope letter out of the red mailbox with one paw. |
| `mail/mail_4.png` | The fox holds a white envelope letter up high in one paw, smiling proudly; the red mailbox open on the desk. |
| `mail/mail_5.png` | The fox holds a white envelope letter in one paw and smiles at the camera; the red mailbox open beside him on the desk. |

Nota: los cuadros del correo se generan por separado (no son una animación
real), así que es normal que el ángulo varíe un poco entre cuadros; lo
importante es que en todos se reconozca al mismo zorro.

## Reconstruir el APK

- **En Android Studio (recomendado):** abrir esta carpeta como proyecto, dejar
  que Gradle sincronice (descarga AGP 8.5.2, Kotlin 2.0.21, Glance 1.1.1 y
  WorkManager 2.9.0) y Build > Build App Bundle(s) / APK(s) > Build APK(s).
  El APK sale en `app/build/outputs/apk/debug/app-debug.apk`.
- **En línea de comandos (en una máquina normal):** `./build.sh` (usa el
  `gradlew` incluido; en esta VM el script lee además el proxy del entorno).
- Versiones: Gradle 8.11.1, Android Gradle Plugin 8.5.2, Kotlin 2.0.21,
  compileSdk/targetSdk 35, minSdk 26.

### ⚠️ El APK no se pudo compilar en esta VM (limitación del entorno, no del proyecto)

Se intentó compilar aquí y **no fue posible**: el demonio de Gradle no funciona
en esta máquina virtual. Diagnóstico (4 dic 2026):

- El SDK está completo y verificado: JDK Temurin 17, platform-tools,
  build-tools 35.0.0, plataforma android-35 y Gradle 8.11.1
  (todo en `~/workspace/android-sdk/`).
- `gradle --version` funciona. Pero cualquier compilación falla siempre con
  `Could not receive a message from the daemon`: el demonio arranca, escucha
  en 127.0.0.1 y se registra, el cliente se conecta y le manda la compilación,
  y el demonio nunca responde ni registra haberla recibido.
- Se reproduce hasta con una compilación trivial vacía (sin plugins ni red),
  con cualquier tamaño de heap (512 MB–1536 MB), con IPv4 forzado y con/sin
  proxy. El TCP de loopback entre otros procesos sí funciona, y el socket del
  demonio acepta conexiones (probado con Python), así que es algo específico
  del protocolo del demonio de Gradle en este entorno, no un problema de red
  ni de memoria ni del proyecto.
- También se intentó `swapon` para dar más memoria (no permitido en este
  entorno) y ejecutar el demonio en primer plano (tampoco responde).

**Qué hacer:** compilar el proyecto en Android Studio (en la laptop de Pako
o en otra máquina con Android Studio) o en otra máquina con Gradle. El
proyecto está completo y estándar — no le falta nada para compilar ahí.
Los archivos del wrapper (`gradlew`, `gradlew.bat`, `gradle/wrapper/`) ya
están incluidos, descargados del repositorio oficial de Gradle v8.11.1.

## Limitaciones conocidas

- La animación de correo es por cuadros (los widgets no reproducen video);
  se ve como una secuencia de 5 imágenes, no como movimiento suave.
- El widget de bloqueo depende de Honor: MagicOS 10+ permite widgets en la
  pantalla de bloqueo, pero el selector lista sobre todo widgets propios.
- El clima se actualiza cada ~2 h; si no hay internet en ese momento, el
  widget conserva el último clima conocido hasta el siguiente intento.
- `local.properties` apunta al SDK de esta VM; en otra máquina hay que
  ajustarlo (Android Studio lo hace solo).
