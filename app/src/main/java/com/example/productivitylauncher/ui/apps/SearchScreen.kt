package com.example.productivitylauncher.ui.apps

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.example.productivitylauncher.ui.components.Rolling
import com.example.productivitylauncher.ui.components.hairlineBelow
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.productivitylauncher.data.AppEntry
import com.example.productivitylauncher.data.LauncherState
import com.example.productivitylauncher.data.exactNameMatches
import com.example.productivitylauncher.data.openAppInfo
import com.example.productivitylauncher.ui.components.AppIcon
import com.example.productivitylauncher.ui.components.AppText
import com.example.productivitylauncher.ui.components.Caption
import com.example.productivitylauncher.ui.components.Ic
import com.example.productivitylauncher.ui.components.TextLink
import com.example.productivitylauncher.ui.components.clickableRole
import com.example.productivitylauncher.ui.home.Hair
import com.example.productivitylauncher.ui.theme.AppColors
import com.example.productivitylauncher.ui.theme.Display
import com.example.productivitylauncher.ui.theme.Motion
import com.example.productivitylauncher.ui.theme.enterStagger
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Find an app. There is no app list: you type the full name of an app. While you type, the letters are grey. The
 * moment they spell an app's exact name they turn to ink, a line draws under them and the phone gives one small tick:
 * the name has locked in. Then one row opens it.
 */
@Composable
fun AppSearch(state: LauncherState, open: Boolean, onClose: () -> Unit, onOpenApp: (AppEntry) -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    AnimatedVisibility(
        visible = open,
        enter = fadeIn(Motion.enter(300)) + slideInVertically(Motion.enter(420)) { it / 14 },
        exit = fadeOut(Motion.exit(200)) + slideOutVertically(Motion.exit(260)) { it / 14 },
    ) {
        var query by remember { mutableStateOf("") }
        val focus = remember { FocusRequester() }
        val keyboard = LocalSoftwareKeyboardController.current
        val haptic = LocalHapticFeedback.current
        LaunchedEffect(Unit) { focus.requestFocus(); keyboard?.show() }
        DisposableEffect(Unit) { onDispose { keyboard?.hide() } }

        val shown = exactNameMatches(state.apps, query)
        val locked = shown.isNotEmpty()
        LaunchedEffect(locked) { if (locked) haptic.performHapticFeedback(HapticFeedbackType.Confirm) }
        val ink by animateColorAsState(if (locked) AppColors.text else AppColors.muted, Motion.state(140), label = "ink")
        val line by animateFloatAsState(if (locked) 1f else 0f, Motion.morph(280), label = "line")
        val go: (AppEntry) -> Unit = { app -> scope.launch { onClose(); delay(220); onOpenApp(app) } }

        Column(
            Modifier
                .fillMaxSize()
                // Swallow touches so nothing underneath reacts while searching.
                .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) {},
        ) {
            Row(
                Modifier.fillMaxWidth().padding(start = 28.dp, end = 20.dp, top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Caption("Find an app", Modifier.padding(vertical = 10.dp))
                Box(
                    Modifier.size(40.dp).border(1.dp, AppColors.line, CircleShape).semantics { contentDescription = "Close search" }.clickableRole(onClose),
                    contentAlignment = Alignment.Center,
                ) { AppIcon(Ic.Close, AppColors.text, size = 16.dp) }
            }

            // One big line of type, the same size as the names on Home.
            Column(Modifier.padding(start = 28.dp, end = 28.dp, top = 24.dp)) {
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = ink, fontSize = 44.sp, fontFamily = Display, fontWeight = FontWeight.Medium, letterSpacing = (-1.8).sp),
                    cursorBrush = SolidColor(AppColors.text),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                    keyboardActions = KeyboardActions(onDone = { shown.firstOrNull()?.let(go) }),
                    modifier = Modifier.fillMaxWidth().focusRequester(focus),
                    decorationBox = { inner ->
                        Box(Modifier.padding(bottom = 12.dp)) {
                            if (query.isEmpty()) AppText("Type a name", size = 44.sp, weight = FontWeight.Medium, color = AppColors.dot, letterSpacing = (-1.8).sp, maxLines = 1)
                            inner()
                        }
                    },
                )
                Box {
                    Hair(0)
                    val full = AppColors.text
                    Box(Modifier.fillMaxWidth().height(2.dp).graphicsLayer { scaleX = line; transformOrigin = TransformOrigin(0f, 0.5f) }.background(full))
                }
            }

            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 28.dp, vertical = 20.dp)) {
                when {
                    query.isBlank() -> AppText(
                        "Type the full name of any app. Your six Home apps are already on Home.",
                        size = 15.sp, color = AppColors.muted, lineHeight = 22.sp, display = false,
                    )
                    !locked -> Caption("Keep going \u00B7 the full name, exactly")
                    else -> shown.forEachIndexed { i, app ->
                        key(app.packageName + "/" + app.activityName) {
                            val onHome = app.packageName in state.homeApps
                            Column(Modifier.fillMaxWidth().enterStagger(i).padding(bottom = 20.dp)) {
                                Caption(if (onHome) "On Home \u00B7 opens at once" else "Not on Home \u00B7 choose how long next")
                                Row(
                                    Modifier.fillMaxWidth().padding(top = 6.dp).heightIn(min = 76.dp).hairlineBelow().clickableRole({ go(app) }),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    AppText(if (onHome) "Open" else "Choose how long", Modifier.weight(1f), size = 34.sp, weight = FontWeight.Medium, maxLines = 1)
                                    AppIcon(Ic.Chevron, AppColors.text, size = 26.dp)
                                }
                                Row(Modifier.padding(top = 4.dp).offset(x = (-10).dp), horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                                    if (onHome) {
                                        TextLink("Remove from Home", { state.updateHomeApps(state.homeApps - app.packageName) })
                                    } else {
                                        TextLink(if (state.homeApps.size < 6) "Add to Home" else "Home is full", { state.updateHomeApps(state.homeApps + app.packageName) }, enabled = state.homeApps.size < 6)
                                    }
                                    TextLink("App info", { openAppInfo(context, app.packageName) })
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
