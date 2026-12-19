# ShortsGuard
UI en Jetpack Compose (Material 3, estilo Gemini), icono propio (adaptive + monocromo).
1. Abre la carpeta en Android Studio con Gradle JDK 17 o 21 (Settings > Build Tools > Gradle > Gradle JDK).
2. Sincroniza Gradle (descarga Compose) y compila assembleDebug o assembleRelease (ambos firmados con clave debug).
   APK en app/build/outputs/apk/
3. Instala, abre la app > "Activar protección" > ShortsGuard > activar.
4. Entra en Shorts / Reels y te devolverá a Inicio (o al launcher tras 3 intentos).
TikTok: al no tener sección "normal", te manda directamente al launcher.
Si deja de detectar tras una actualización de la app, revisa los IDs en Targets.kt.
