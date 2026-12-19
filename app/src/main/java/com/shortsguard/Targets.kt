package com.shortsguard

/** Apps vigiladas y los IDs de vista que delatan la sección de vídeos cortos. */
object Targets {
    const val YOUTUBE = "com.google.android.youtube"
    const val INSTAGRAM = "com.instagram.android"
    const val TIKTOK = "com.zhiliaoapp.musically"
    const val TIKTOK_ALT = "com.ss.android.ugc.trill"

    val LABELS = linkedMapOf(
        YOUTUBE to "YouTube Shorts",
        INSTAGRAM to "Instagram Reels",
        TIKTOK to "TikTok (bloquea toda la app)"
    )

    // IDs que Meta/Google pueden cambiar entre versiones. Si dejan de funcionar,
    // inspecciónalos con Android Studio > Layout Inspector o `uiautomator dump`.
    val YOUTUBE_IDS = listOf(
        "reel_recycler",
        "reel_player_page_container",
        "reel_watch_fragment_root",
        "shorts_container"
    ).map { "$YOUTUBE:id/$it" }

    val INSTAGRAM_IDS = listOf(
        "clips_viewer_view_pager",
        "clips_viewer_fragment_container",
        "clips_swipe_refresh_container"
    ).map { "$INSTAGRAM:id/$it" }

    // Textos/descripciones de la pestaña de inicio en varios idiomas
    val HOME_LABELS = listOf("Inicio", "Inici", "Home", "Início", "Accueil", "Startseite")

    fun prefKey(pkg: String) = if (pkg == TIKTOK_ALT) TIKTOK else pkg
}
