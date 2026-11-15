package com.example.productivitylauncher.ui.home

import android.text.format.DateFormat
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import com.example.productivitylauncher.ui.components.IconButtonLarge
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.pager.PagerState
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import kotlin.math.roundToInt
import kotlinx.coroutines.launch
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.FirstBaseline
import androidx.compose.ui.layout.layout
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.TextUnit
import com.example.productivitylauncher.data.AppEntry
import com.example.productivitylauncher.data.LauncherState
import com.example.productivitylauncher.data.formatMillis
import com.example.productivitylauncher.data.openMessages
import com.example.productivitylauncher.data.openPhone
import com.example.productivitylauncher.ui.Nav
import com.example.productivitylauncher.ui.Route
import com.example.productivitylauncher.ui.components.AppIcon
import com.example.productivitylauncher.ui.components.AppText
import com.example.productivitylauncher.ui.components.Caption
import com.example.productivitylauncher.ui.components.CheckCircle
import com.example.productivitylauncher.ui.components.Ic
import com.example.productivitylauncher.ui.components.RadiusPill
import com.example.productivitylauncher.ui.components.clickableRole
import com.example.productivitylauncher.ui.theme.AppColors
import com.example.productivitylauncher.ui.theme.Intro
import com.example.productivitylauncher.ui.theme.Motion
import com.example.productivitylauncher.ui.theme.enterStagger
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay

/**
 * Home is one stack of type that sits low on the screen, where the thumb is: a quiet caption, the clock, then the
 * six app names. Everything above it is left to the wallpaper. Swipe up to find an app, swipe down for Settings.
 */
@Composable
fun HomeScreen(
    state: LauncherState,
    nav: Nav,
    onOpenApp: (AppEntry) -> Unit,
    onOpenSearch: () -> Unit,
) {
    val context = LocalContext.current
    val now by produceState(initialValue = Date()) {
        while (true) {
            value = Date()
            delay(60_000L - System.currentTimeMillis() % 60_000L)
        }
    }
    val dateLine = SimpleDateFormat("EEE d MMM", Locale.getDefault()).format(now)
    val cal = Calendar.getInstance().apply { time = now }
    val hour24 = cal.get(Calendar.HOUR_OF_DAY)
    val use24 = DateFormat.is24HourFormat(context)
    val shownHour = if (use24) hour24 else (hour24 % 12).let { if (it == 0) 12 else it }
    val minute = cal.get(Calendar.MINUTE)

    val picked = state.homeApps.mapNotNull { state.appByPackage(it) }
    // While one name is held, the others step back.
    var held by remember { mutableIntStateOf(-1) }

    BoxWithConstraints(Modifier.fillMaxSize().verticalSwipes(onUp = onOpenSearch, onDown = { nav.go(Route.Settings) })) {
        // The names are as large as the screen allows, so six always fit, even on a short phone.
        val rows = picked.size + if (picked.size < 6) 1 else 0
        val rowHeight = ((maxHeight - 290.dp) / rows.coerceAtLeast(1)).coerceIn(36.dp, 56.dp)
        val font = (rowHeight.value * 0.72f).sp

        Box(Modifier.align(Alignment.TopEnd).padding(top = 12.dp, end = 20.dp).enterStagger(0, once = true)) {
            IconButtonLarge(Ic.Gear, "Settings", { nav.go(Route.Settings) })
        }

        Column(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(start = 28.dp, end = 28.dp, bottom = 96.dp)) {
            // One quiet line: the date, and today's screen time when Usage access is allowed.
            val screen = state.screenTimeMs
            Caption(
                if (screen != null) "$dateLine \u00B7 ${formatMillis(screen)} today" else dateLine,
                Modifier.enterStagger(0, once = true),
            )
            Row(Modifier.padding(top = 4.dp, bottom = 10.dp).enterStagger(1, once = true), verticalAlignment = Alignment.CenterVertically) {
                val hs = shownHour.toString().padStart(2, '0')
                Odometer(hs[0].digitToInt(), 0, 72.sp)
                Odometer(hs[1].digitToInt(), 90, 72.sp)
                Colon(72.sp)
                Odometer(minute / 10, 180, 72.sp)
                Odometer(minute % 10, 270, 72.sp)
            }
            picked.forEachIndexed { i, app ->
                key(app.packageName) {
                    NameRow(
                        index = i, text = app.label, font = font, height = rowHeight, tick = state.resumeTick,
                        dimmed = held != -1 && held != i, add = false,
                        onHeld = { down -> if (down) held = i else if (held == i) held = -1 },
                        onClick = { onOpenApp(app) },
                    )
                }
            }
            if (picked.size < 6) {
                val i = picked.size
                NameRow(
                    index = i, text = "Add an app", font = font, height = rowHeight, tick = state.resumeTick,
                    dimmed = held != -1 && held != i, add = true,
                    onHeld = { down -> if (down) held = i else if (held == i) held = -1 },
                    onClick = { nav.go(Route.HomePicker) },
                )
            }
            LaunchedEffect(Unit) { delay(1400); Intro.played = true }
        }
    }
}

/**
 * One app name. Each time the launcher comes back to the front the names rise into place one after another, out of
 * their own line (slowly the first time, quickly after that). A held name slides a little to the right.
 */
@Composable
private fun NameRow(
    index: Int,
    text: String,
    font: TextUnit,
    height: Dp,
    tick: Int,
    dimmed: Boolean,
    add: Boolean,
    onHeld: (Boolean) -> Unit,
    onClick: () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    val pressed by source.collectIsPressedAsState()
    LaunchedEffect(pressed) { onHeld(pressed) }

    val animate = Motion.enabled
    val rise = remember { Animatable(if (animate) 0f else 1f) }
    LaunchedEffect(tick, animate) {
        if (!animate) { rise.snapTo(1f); return@LaunchedEffect }
        val firstTime = !Intro.played
        rise.snapTo(0f)
        delay(if (firstTime) 420L + 85L * index else 40L * index)
        rise.animateTo(1f, tween(if (firstTime) 950 else 480, easing = Motion.SoftOut))
    }
    val shift by animateFloatAsState(if (pressed) 10f else 0f, Motion.press(), label = "shift")
    val fade by animateFloatAsState(if (dimmed) 0.3f else 1f, Motion.state(120), label = "fade")
    // Long names get a little smaller instead of being cut off.
    val fit = if (text.length > 17) 0.7f else if (text.length > 13) 0.84f else 1f

    Box(
        Modifier
            .fillMaxWidth()
            .height(height)
            .clipToBounds()
            .clickable(interactionSource = source, indication = null, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            Modifier.graphicsLayer {
                translationY = (1f - rise.value) * height.toPx()
                translationX = shift.dp.toPx()
                alpha = fade
            },
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (add) {
                AppIcon(Ic.Plus, AppColors.muted, size = 20.dp)
                AppText(text, size = font * 0.58f, color = AppColors.muted, maxLines = 1)
            } else {
                AppText(text, size = font * fit, weight = FontWeight.Medium, color = AppColors.text, maxLines = 1)
            }
        }
    }
}

/** One digit that rolls up a strip of 0..9 to its value. With animations off it simply changes. */
@Composable
private fun Odometer(digit: Int, delayMs: Int, size: TextUnit) {
    val density = LocalDensity.current
    val cell = with(density) { size.toDp() }
    var target by remember { mutableStateOf(if (Intro.played) digit else 0) }
    LaunchedEffect(digit) { target = digit }
    val y by animateFloatAsState(
        target.toFloat(),
        if (Motion.enabled) tween<Float>(900, delayMillis = if (Intro.played) 0 else delayMs, easing = Motion.Soft) else snap(),
        label = "digit",
    )
    Box(
        Modifier
            .clipToBounds()
            .layout { m, c ->
                val cellPx = cell.roundToPx()
                val p = m.measure(c.copy(minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
                layout(p.width, cellPx) { p.place(0, 0) }
            },
    ) {
        Column(
            Modifier.graphicsLayer { translationY = -y * cell.toPx() },
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            for (d in 0..9) {
                Box(Modifier.height(cell)) { ClockGlyph(d.toString(), size, AppColors.text, (-0.06).em) }
            }
        }
    }
}

/**
 * One clock glyph with its baseline pinned at 0.83 em from the top of a 1 em tall cell. That is where the prototype's
 * `line-height: 1` puts Bricolage Grotesque (ascent 0.93, descent 0.27), so the digits sit exactly where they do there
 * and the gap between the date and the clock matches. Every glyph, colon included, reports the same cell height.
 */
@Composable
private fun ClockGlyph(text: String, size: TextUnit, color: androidx.compose.ui.graphics.Color, tracking: TextUnit) {
    AppText(
        text,
        Modifier.layout { m, c ->
            val p = m.measure(c.copy(minWidth = 0, minHeight = 0, maxHeight = androidx.compose.ui.unit.Constraints.Infinity))
            val cellPx = size.roundToPx()
            val y = (0.83f * cellPx).roundToInt() - p[FirstBaseline]
            layout(p.width, cellPx) { p.place(0, y) }
        },
        size = size, weight = FontWeight.Light, color = color, letterSpacing = tracking, lineHeight = size, tnum = true,
    )
}

@Composable
private fun Colon(size: TextUnit) {
    val alpha = if (Motion.enabled) {
        val t = rememberInfiniteTransition(label = "colon")
        val a by t.animateFloat(
            1f, 0.25f,
            infiniteRepeatable(keyframes { durationMillis = 2000; 1f at 0; 1f at 900; 0.25f at 1000; 0.25f at 1900 }, RepeatMode.Restart),
            label = "colonAlpha",
        )
        a
    } else 1f
    val cell = with(LocalDensity.current) { size.toDp() }
    Box(Modifier.width(cell * 0.3f).height(cell).graphicsLayer { this.alpha = alpha }, contentAlignment = Alignment.TopCenter) {
        ClockGlyph(":", size, AppColors.muted, (-0.05).em)
    }
}

/** A hairline that draws itself in from the left. */
@Composable
fun Hair(index: Int, modifier: Modifier = Modifier) {
    var shown by remember { mutableStateOf(Intro.played || !Motion.enabled) }
    LaunchedEffect(Unit) { shown = true }
    val p by animateFloatAsState(
        if (shown) 1f else 0f,
        if (Motion.enabled) tween<Float>(1000, delayMillis = if (Intro.played) 0 else 200 + index * 120, easing = Motion.Soft) else snap(),
        label = "hair",
    )
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .graphicsLayer { scaleX = p; transformOrigin = TransformOrigin(0f, 0.5f) }
            .background(AppColors.line),
    )
}

/**
 * One vertical swipe detector that never steals touches from children or the pager: up opens All apps, down from the
 * upper half opens Quick actions. It fires the moment a mostly vertical drag is long enough, or on release after a
 * short quick flick, so it feels immediate and works from anywhere on the page. Horizontal drags are left to the pager.
 */
fun Modifier.verticalSwipes(onUp: () -> Unit, onDown: () -> Unit): Modifier = pointerInput(Unit) {
    val dragDistance = 56.dp.toPx()
    val flickDistance = 24.dp.toPx()
    val flickSpeed = 700.dp.toPx()
    val downZone = size.height * 0.55f
    awaitEachGesture {
        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        val tracker = androidx.compose.ui.input.pointer.util.VelocityTracker()
        tracker.addPosition(down.uptimeMillis, down.position)
        var last = down.position
        var fired = false
        fun fire(dy: Float) {
            fired = true
            if (dy < 0f) onUp() else if (down.position.y < downZone) onDown()
        }
        while (true) {
            val e = awaitPointerEvent(PointerEventPass.Initial)
            val c = e.changes.firstOrNull { it.id == down.id } ?: break
            last = c.position
            tracker.addPosition(c.uptimeMillis, c.position)
            if (!c.pressed) break
            val dy = last.y - down.position.y
            val dx = last.x - down.position.x
            if (!fired && kotlin.math.abs(dy) > dragDistance && kotlin.math.abs(dy) > kotlin.math.abs(dx) * 1.4f) fire(dy)
        }
        if (!fired) {
            val dy = last.y - down.position.y
            val dx = last.x - down.position.x
            val vy = tracker.calculateVelocity().y
            if (kotlin.math.abs(dy) > flickDistance && kotlin.math.abs(dy) > kotlin.math.abs(dx) * 1.4f && kotlin.math.abs(vy) > flickSpeed && (vy < 0f) == (dy < 0f)) fire(dy)
        }
    }
}

/**
 * The line at the bottom of Home, written like a prompt: tap it and type an app's name. Phone and Messages are two
 * plain words beside it.
 */
@Composable
fun BottomBar(onSearch: () -> Unit, onPhone: () -> Unit, onMessages: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxWidth().padding(start = 28.dp, end = 28.dp, bottom = 14.dp)) {
        Hair(1)
        Row(Modifier.fillMaxWidth().height(64.dp).enterStagger(8, once = true), verticalAlignment = Alignment.CenterVertically) {
            Row(
                Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .semantics { contentDescription = "Find an app" }
                    .clickableRole(onSearch),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AppText("Type an app's name", size = 16.sp, weight = FontWeight.Medium, color = AppColors.text, display = false, maxLines = 1)
                Caret()
            }
            BarWord("Phone", onPhone)
            BarWord("Messages", onMessages)
        }
    }
}

/** The blinking text cursor after the prompt. It stands still when animations are off. */
@Composable
private fun Caret() {
    val alpha = if (Motion.enabled) {
        val t = rememberInfiniteTransition(label = "caret")
        val a by t.animateFloat(
            1f, 0f,
            infiniteRepeatable(keyframes { durationMillis = 1100; 1f at 0; 1f at 540; 0f at 560; 0f at 1090 }, RepeatMode.Restart),
            label = "caretAlpha",
        )
        a
    } else 1f
    val color = AppColors.text
    Box(Modifier.padding(start = 5.dp).width(2.dp).height(19.dp).graphicsLayer { this.alpha = alpha }.background(color))
}

@Composable
private fun BarWord(text: String, onClick: () -> Unit) {
    Box(Modifier.fillMaxHeight().clickableRole(onClick).padding(start = 18.dp), contentAlignment = Alignment.Center) {
        AppText(text, size = 15.sp, weight = FontWeight.Medium, color = AppColors.muted, display = false, maxLines = 1)
    }
}
