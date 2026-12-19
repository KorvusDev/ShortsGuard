package com.shortsguard

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.LocalTime

@Composable
fun HomeScreen(serviceOn: Boolean, onOpenSettings: () -> Unit) {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("prefs", Context.MODE_PRIVATE) }
    var today by remember { mutableIntStateOf(Stats.today(prefs)) }
    var total by remember { mutableIntStateOf(Stats.total(prefs)) }

    DisposableEffect(prefs) {
        val l = SharedPreferences.OnSharedPreferenceChangeListener { _, _ ->
            today = Stats.today(prefs)
            total = Stats.total(prefs)
        }
        prefs.registerOnSharedPreferenceChangeListener(l)
        onDispose { prefs.unregisterOnSharedPreferenceChangeListener(l) }
    }

    Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {
        // Resplandor superior, como el fondo de Gemini
        Box(
            Modifier.fillMaxWidth().height(380.dp).background(
                Brush.verticalGradient(listOf(Violet.copy(alpha = 0.18f), Color.Transparent))
            )
        )
        BoxWithConstraints(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
            if (maxWidth >= 840.dp) {
                // Tablet / horizontal: dos columnas
                Row(
                    Modifier.fillMaxSize().padding(horizontal = 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Reveal(0) { Header() }
                        Reveal(1) { StatusCard(serviceOn, onOpenSettings) }
                        Reveal(2) { StatsRow(today, total) }
                    }
                    Column(
                        Modifier.weight(1f).fillMaxHeight().verticalScroll(rememberScrollState()).padding(vertical = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Reveal(3) { AppsCard(prefs) }
                        Reveal(4) { HowItWorks() }
                    }
                }
            } else {
                // Móvil / ventana estrecha: una columna centrada
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
                    Column(
                        Modifier.widthIn(max = 640.dp).fillMaxWidth().fillMaxHeight()
                            .verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Reveal(0) { Header() }
                        Reveal(1) { StatusCard(serviceOn, onOpenSettings) }
                        Reveal(2) { StatsRow(today, total) }
                        Reveal(3) { AppsCard(prefs) }
                        Reveal(4) { HowItWorks() }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

/** Entrada escalonada: fundido + deslizamiento suave. */
@Composable
private fun Reveal(index: Int, content: @Composable () -> Unit) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        delay(index * 80L)
        visible = true
    }
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(tween(500)) + slideInVertically(tween(500, easing = FastOutSlowInEasing)) { it / 8 }
    ) { content() }
}

@Composable
private fun Header() {
    val cs = MaterialTheme.colorScheme
    val hour = remember { LocalTime.now().hour }
    val greeting = when {
        hour < 6 -> "Buenas noches"
        hour < 13 -> "Buenos días"
        hour < 21 -> "Buenas tardes"
        else -> "Buenas noches"
    }
    Column(Modifier.padding(top = 8.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painterResource(R.drawable.logo), null,
                Modifier.size(34.dp).clip(RoundedCornerShape(10.dp))
            )
            Spacer(Modifier.width(10.dp))
            Text("ShortsGuard", style = MaterialTheme.typography.titleMedium, color = cs.onBackground)
        }
        Spacer(Modifier.height(28.dp))
        Text(
            greeting,
            style = MaterialTheme.typography.displaySmall.copy(brush = Brush.linearGradient(Accent))
        )
        Text(
            "Recupera tu tiempo.",
            style = MaterialTheme.typography.displaySmall,
            color = cs.onBackground.copy(alpha = 0.45f)
        )
    }
}

@Composable
private fun StatusCard(on: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val dot by animateColorAsState(if (on) Mint else Coral, tween(400), label = "dot")
    val glowAlpha by animateFloatAsState(if (on) 0.55f else 0.16f, tween(600), label = "glowAlpha")
    val inf = rememberInfiniteTransition(label = "glow")
    val pulse by inf.animateFloat(
        0.92f, 1.14f,
        infiniteRepeatable(tween(2400, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "pulse"
    )

    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(cs.surface).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(170.dp).scale(if (on) pulse else 1f).background(
                    Brush.radialGradient(listOf(Magenta.copy(alpha = glowAlpha), Color.Transparent)),
                    CircleShape
                )
            )
            Image(
                painterResource(R.drawable.logo), "Logo de ShortsGuard",
                Modifier.size(104.dp).clip(RoundedCornerShape(30.dp))
            )
        }
        Spacer(Modifier.height(8.dp))
        Row(
            Modifier.clip(CircleShape).background(cs.surfaceVariant).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(Modifier.size(8.dp).clip(CircleShape).background(dot))
            Spacer(Modifier.width(8.dp))
            Text(
                if (on) "Servicio activo" else "Servicio inactivo",
                style = MaterialTheme.typography.labelMedium, color = cs.onSurfaceVariant
            )
        }
        Spacer(Modifier.height(14.dp))
        Crossfade(on, animationSpec = tween(350), label = "status") { active ->
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    if (active) "Protección activada" else "Protección desactivada",
                    style = MaterialTheme.typography.titleLarge, color = cs.onSurface, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    if (active) "Te devolveré a Inicio en cuanto entres en Shorts o Reels."
                    else "Actívalo en Ajustes > Accesibilidad > ShortsGuard para empezar.",
                    style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant, textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(20.dp))
                if (active) PillButton("Ajustes de accesibilidad", filled = false, onClick = onClick)
                else PillButton("Activar protección", filled = true, onClick = onClick)
            }
        }
    }
}

@Composable
private fun PillButton(text: String, filled: Boolean, onClick: () -> Unit) {
    val cs = MaterialTheme.colorScheme
    val bg = if (filled) Modifier.background(Brush.horizontalGradient(Accent)) else Modifier.background(cs.surfaceVariant)
    Box(
        Modifier.height(52.dp).clip(CircleShape).then(bg).clickable(onClick = onClick).padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text, style = MaterialTheme.typography.labelLarge,
            color = if (filled) Color.White else cs.onSurface
        )
    }
}

@Composable
private fun StatsRow(today: Int, total: Int) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatTile(today, "Intercepciones hoy", Modifier.weight(1f))
        StatTile(total, "Intercepciones totales", Modifier.weight(1f))
    }
}

@Composable
private fun StatTile(value: Int, label: String, modifier: Modifier) {
    val cs = MaterialTheme.colorScheme
    val shown by animateIntAsState(value, tween(800, easing = FastOutSlowInEasing), label = "count")
    Column(modifier.clip(RoundedCornerShape(28.dp)).background(cs.surface).padding(20.dp)) {
        Text(
            shown.toString(),
            style = MaterialTheme.typography.displaySmall.copy(brush = Brush.linearGradient(Accent))
        )
        Spacer(Modifier.height(4.dp))
        Text(label, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
    }
}

private data class Guarded(val key: String, val tag: String, val title: String, val desc: String, val tint: Color)

private val guarded = listOf(
    Guarded(Targets.YOUTUBE, "YT", "YouTube Shorts", "Te devuelve a Inicio", Color(0xFFFF5A4F)),
    Guarded(Targets.INSTAGRAM, "IG", "Instagram Reels", "Te devuelve a Inicio", Color(0xFFE1306C)),
    Guarded(Targets.TIKTOK, "TT", "TikTok", "Te lleva a la pantalla de inicio del móvil", Color(0xFF25D9D0))
)

@Composable
private fun AppsCard(prefs: SharedPreferences) {
    val cs = MaterialTheme.colorScheme
    Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(cs.surface).padding(12.dp)) {
        Text(
            "Apps vigiladas", style = MaterialTheme.typography.titleMedium, color = cs.onSurface,
            modifier = Modifier.padding(start = 12.dp, top = 10.dp, bottom = 6.dp)
        )
        guarded.forEach { g ->
            var on by remember { mutableStateOf(prefs.getBoolean("enabled_${g.key}", true)) }
            val toggle = {
                on = !on
                prefs.edit().putBoolean("enabled_${g.key}", on).apply()
            }
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(22.dp)).clickable { toggle() }.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    Modifier.size(46.dp).clip(CircleShape).background(g.tint.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(g.tag, color = g.tint, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
                Spacer(Modifier.width(14.dp))
                Column(Modifier.weight(1f)) {
                    Text(g.title, style = MaterialTheme.typography.titleSmall, color = cs.onSurface)
                    Text(g.desc, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
                }
                Switch(
                    checked = on, onCheckedChange = null,
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = Color.White,
                        checkedTrackColor = Violet,
                        uncheckedThumbColor = cs.outline,
                        uncheckedTrackColor = cs.surfaceVariant,
                        uncheckedBorderColor = cs.outline
                    )
                )
            }
        }
    }
}

@Composable
private fun HowItWorks() {
    val cs = MaterialTheme.colorScheme
    Column(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(32.dp)).background(cs.surface).padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text("Cómo funciona", style = MaterialTheme.typography.titleMedium, color = cs.onSurface)
        listOf(
            "1" to "Activa el servicio de accesibilidad de ShortsGuard.",
            "2" to "Elige las apps que quieres vigilar.",
            "3" to "Si entras en Shorts o Reels, vuelves a Inicio automáticamente."
        ).forEach { (n, t) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(28.dp).clip(CircleShape).background(Brush.linearGradient(Accent)),
                    contentAlignment = Alignment.Center
                ) { Text(n, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp) }
                Spacer(Modifier.width(14.dp))
                Text(t, style = MaterialTheme.typography.bodyMedium, color = cs.onSurfaceVariant)
            }
        }
        Text(
            "Todo se procesa en tu dispositivo. La app no tiene permiso de internet ni recopila datos.",
            style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant.copy(alpha = 0.8f)
        )
    }
}
