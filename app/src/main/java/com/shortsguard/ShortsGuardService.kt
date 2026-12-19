package com.shortsguard

import android.accessibilityservice.AccessibilityService
import android.content.Context
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityNodeInfo

class ShortsGuardService : AccessibilityService() {

    private var lastAction = 0L
    private var strikes = 0

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        val pkg = event.packageName?.toString() ?: return
        if (pkg !in setOf(Targets.YOUTUBE, Targets.INSTAGRAM, Targets.TIKTOK, Targets.TIKTOK_ALT)) return

        val prefs = getSharedPreferences("prefs", Context.MODE_PRIVATE)
        if (!prefs.getBoolean("enabled_" + Targets.prefKey(pkg), true)) return

        val now = SystemClock.elapsedRealtime()
        if (now - lastAction < 1200) return // evita bucles de acciones

        val root = rootInActiveWindow ?: return
        if (root.packageName?.toString() != pkg) return

        if (!inShorts(pkg, root)) {
            strikes = 0
            return
        }
        lastAction = now
        leave(pkg, root)
    }

    private fun inShorts(pkg: String, root: AccessibilityNodeInfo): Boolean = when (pkg) {
        Targets.TIKTOK, Targets.TIKTOK_ALT -> true // TikTok entera es vídeo corto
        Targets.YOUTUBE -> hasVisibleId(root, Targets.YOUTUBE_IDS)
        Targets.INSTAGRAM -> hasVisibleId(root, Targets.INSTAGRAM_IDS)
        else -> false
    }

    private fun hasVisibleId(root: AccessibilityNodeInfo, ids: List<String>): Boolean =
        ids.any { id ->
            root.findAccessibilityNodeInfosByViewId(id).any { it.isVisibleToUser }
        }

    private fun leave(pkg: String, root: AccessibilityNodeInfo) {
        strikes++
        Stats.record(this)
        // TikTok no tiene "interfaz principal" sin vídeos: directo al launcher.
        if (pkg == Targets.TIKTOK || pkg == Targets.TIKTOK_ALT || strikes >= 3) {
            strikes = 0
            performGlobalAction(GLOBAL_ACTION_HOME)
            return
        }
        // 1º intentar pulsar la pestaña Inicio; 2º botón atrás.
        if (!clickHomeTab(root)) performGlobalAction(GLOBAL_ACTION_BACK)
    }

    private fun clickHomeTab(root: AccessibilityNodeInfo): Boolean {
        for (label in Targets.HOME_LABELS) {
            val nodes = root.findAccessibilityNodeInfosByText(label)
            for (n in nodes) {
                var cur: AccessibilityNodeInfo? = n
                while (cur != null) {
                    if (cur.isClickable && cur.isVisibleToUser) {
                        if (cur.performAction(AccessibilityNodeInfo.ACTION_CLICK)) return true
                    }
                    cur = cur.parent
                }
            }
        }
        return false
    }

    override fun onInterrupt() {}
}
