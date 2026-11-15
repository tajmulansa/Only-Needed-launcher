package com.example.productivitylauncher.ui.gate

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.productivitylauncher.ui.components.Rolling
import com.example.productivitylauncher.ui.theme.enterStagger
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.productivitylauncher.data.AppEntry
import com.example.productivitylauncher.data.LauncherState
import com.example.productivitylauncher.data.canDrawOverlays
import com.example.productivitylauncher.data.launchApp
import com.example.productivitylauncher.data.openOverlaySettings
import com.example.productivitylauncher.service.SessionOverlayService
import com.example.productivitylauncher.ui.Nav
import com.example.productivitylauncher.ui.Route
import com.example.productivitylauncher.ui.components.AppIcon
import com.example.productivitylauncher.ui.components.AppText
import com.example.productivitylauncher.ui.components.Caption
import com.example.productivitylauncher.ui.components.Ic
import com.example.productivitylauncher.ui.components.RadiusPill
import com.example.productivitylauncher.ui.components.Stepper
import com.example.productivitylauncher.ui.components.TextLink
import com.example.productivitylauncher.ui.components.clickableRole
import com.example.productivitylauncher.ui.theme.AppColors
import com.example.productivitylauncher.ui.theme.LocalPalette
import com.example.productivitylauncher.ui.theme.Motion

/** The big rounded call to action. Fades down when it can't be used yet. */
@Composable
private fun Cta(text: String, enabled: Boolean, onClick: () -> Unit) {
    val a by animateFloatAsState(if (enabled) 1f else 0.22f, Motion.state(300), label = "cta")
    Box(
        Modifier
            .fillMaxWidth()
            .height(58.dp)
            .graphicsLayer { alpha = a }
            .background(AppColors.text, RadiusPill)
            .then(if (enabled) Modifier.clickableRole(onClick) else Modifier),
        contentAlignment = Alignment.Center,
    ) { AppText(text, size = 16.sp, weight = FontWeight.Medium, color = AppColors.phone, display = false) }
}

@Composable
private fun Ghost(text: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxWidth().clickableRole(onClick).padding(vertical = 16.dp), contentAlignment = Alignment.Center) {
        AppText(text, size = 15.sp, color = AppColors.muted, display = false)
    }
}

/**
 * Shown when an app that is not on Home is opened (found by typing its full name). One question, how long: a very
 * large number that rolls as it changes, plus and minus, four quick choices. Then the app opens and a small floating
 * timer counts it down.
 */
@Composable
fun TimeScreen(state: LauncherState, app: AppEntry, nav: Nav) {
    val context = LocalContext.current
    val dark = LocalPalette.current.dark
    val haptic = LocalHapticFeedback.current
    val presets = listOf(5, 10, 15, 30)
    var minutes by remember { mutableIntStateOf(10) }
    val choose: (Int) -> Unit = { m ->
        val v = m.coerceIn(1, 180)
        if (v != minutes) { minutes = v; haptic.performHapticFeedback(HapticFeedbackType.SegmentTick) }
    }

    Column(Modifier.fillMaxSize().padding(start = 28.dp, end = 28.dp, top = 12.dp, bottom = 24.dp)) {
        Row(Modifier.fillMaxWidth().height(40.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Caption(app.label)
            Box(
                Modifier.offset(x = 8.dp).size(40.dp).border(1.dp, AppColors.line, CircleShape).semantics { contentDescription = "Close" }.clickableRole({ nav.back() }),
                contentAlignment = Alignment.Center,
            ) { AppIcon(Ic.Close, AppColors.text, size = 16.dp) }
        }
        Column(Modifier.weight(1f).fillMaxWidth().padding(top = 28.dp)) {
            AppText("How long?", Modifier.enterStagger(0), size = 34.sp, weight = FontWeight.Medium)
            Row(Modifier.fillMaxWidth().padding(top = 4.dp).enterStagger(1), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Rolling("$minutes") {
                        AppText(it, size = 132.sp, weight = FontWeight.Light, letterSpacing = (-7).sp, lineHeight = 140.sp, maxLines = 1, tnum = true)
                    }
                    Caption("minutes")
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StepRound(Ic.Plus, "More time") { choose((minutes / 5) * 5 + 5) }
                    StepRound(Ic.Minus, "Less time") { choose(if (minutes % 5 == 0) minutes - 5 else (minutes / 5) * 5) }
                }
            }
            Row(Modifier.padding(top = 24.dp).enterStagger(2)) {
                presets.forEach { m -> Preset(m, minutes == m) { choose(m) } }
            }
            AppText("A small timer runs while you are in the app.", Modifier.padding(top = 16.dp).enterStagger(3), size = 15.sp, color = AppColors.muted, display = false)
            if (!canDrawOverlays(context)) TextLink("Allow the floating timer", { openOverlaySettings(context) }, Modifier.offset(x = (-10).dp))
        }
        Cta("Open ${app.label} for $minutes min", true) {
            state.startSession(app.packageName, minutes)
            if (canDrawOverlays(context)) SessionOverlayService.start(context, app.label, state.sessionEnd, dark)
            nav.go(Route.Main)
            launchApp(context, app)
        }
        Ghost("Not now") { nav.back() }
    }
}

/** A round plus or minus button, big enough for a thumb. */
@Composable
private fun StepRound(ic: Ic, description: String, onClick: () -> Unit) {
    Box(
        Modifier.size(56.dp).border(1.dp, AppColors.line, CircleShape).semantics { contentDescription = description }.clickableRole(onClick),
        contentAlignment = Alignment.Center,
    ) { AppIcon(ic, AppColors.text, size = 22.dp) }
}

/** One quick choice of minutes. The chosen one turns to ink and a short line draws under it. */
@Composable
private fun Preset(m: Int, on: Boolean, onClick: () -> Unit) {
    val tint by animateColorAsState(if (on) AppColors.text else AppColors.muted, Motion.state(160), label = "tint")
    val line by animateFloatAsState(if (on) 1f else 0f, Motion.morph(240), label = "line")
    val ink = AppColors.text
    Column(Modifier.width(68.dp).clickableRole(onClick).padding(vertical = 8.dp)) {
        AppText("$m", size = 30.sp, weight = FontWeight.Medium, color = tint, maxLines = 1, tnum = true)
        Box(Modifier.padding(top = 6.dp).width(26.dp).height(2.dp).graphicsLayer { scaleX = line; transformOrigin = TransformOrigin(0f, 0.5f) }.background(ink))
    }
}

/** A plain full-screen message: small label, big title, quiet paragraph, one button. */
@Composable
private fun Message(label: String, title: String, body: String, primary: String, onPrimary: () -> Unit, secondary: String? = null, onSecondary: () -> Unit = {}) {
    Column(Modifier.fillMaxSize().padding(start = 28.dp, end = 28.dp, top = 56.dp, bottom = 24.dp)) {
        Caption(label)
        AppText(title, Modifier.padding(top = 10.dp), size = 34.sp, weight = FontWeight.Medium)
        AppText(body, Modifier.padding(top = 16.dp), size = 16.sp, color = AppColors.muted, lineHeight = 24.sp, display = false)
        Spacer(Modifier.weight(1f))
        Cta(primary, true, onPrimary)
        if (secondary != null) Ghost(secondary, onSecondary)
    }
}

/** "Time's up" after a session ends. */
@Composable
fun TimesUpScreen(app: AppEntry?, nav: Nav) {
    Message(
        label = "Done",
        title = "Time's up",
        body = "Your time in ${app?.label ?: "that app"} is over. Stopping on time is a real win.",
        primary = "Back to Home", onPrimary = { nav.go(Route.Main) },
        secondary = if (app != null) "I need a bit more" else null,
        onSecondary = { if (app != null) nav.go(Route.Time(app.packageName)) },
    )
}
