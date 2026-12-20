package com.lately.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.lately.app.data.model.LifeAreaEntity
import com.lately.app.domain.Mood
import com.lately.app.domain.model.PetalData
import com.lately.app.ui.components.ChoicePill
import com.lately.app.ui.components.LatelyFlower
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.AccentChoice
import com.lately.app.ui.theme.Accessory
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.FaceColor
import com.lately.app.ui.theme.FaceKind
import com.lately.app.ui.theme.FaceStyle
import com.lately.app.ui.theme.FillStyle
import com.lately.app.ui.theme.FlowerLook
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.PetalScheme
import com.lately.app.ui.theme.PetalShape
import com.lately.app.ui.theme.ThemeOptions
import com.lately.app.ui.theme.paletteFor
import com.lately.app.ui.theme.withAccent

/**
 * Pick a theme and an accent, and dress Blossom, with a live preview. Used in onboarding and in
 * You. Nothing is locked and every choice can change any time.
 *
 * The caller owns the values: it must update them the moment a callback fires, so every tap
 * shows its result right away.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LookEditor(
    themeMode: String,
    accent: String,
    look: FlowerLook,
    onTheme: (String) -> Unit,
    onAccent: (String) -> Unit,
    onLook: (FlowerLook) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = Lately.palette
    val demo = remember {
        listOf("#7DB4F5" to 3, "#A8D672" to 5, "#FFD166" to 2, "#F28BA8" to 4, "#B79CF2" to 3).mapIndexed { i, (hex, score) ->
            PetalData(LifeAreaEntity("look$i", "", "leaf", hex, i), score)
        }
    }
    val game = com.lately.app.data.LocalGame.current
    var hint by remember { mutableStateOf<String?>(null) }
    Column(modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        hint?.let { id ->
            Text(
                "That one costs ${com.lately.app.domain.Shop.price(id)} Dew. Earn Dew with check-ins and quests, then unlock it in the Blossom shop.",
                style = MaterialTheme.typography.bodyMedium, color = palette.accent
            )
        }
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            LatelyFlower(
                petals = demo,
                expression = Mood.HAPPY.expression,
                look = look,
                modifier = Modifier.size(220.dp)
            )
        }

        Group("Face")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FaceKind.entries.forEach {
                ChoicePill(it.label, look.kind == it, { onLook(look.copy(kind = it)) })
            }
        }

        Group("Eyes")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FaceStyle.entries.forEach {
                ChoicePill(it.label, look.face == it, { onLook(look.copy(face = it)) })
            }
        }

        Group("Face color")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            var faceWheel by remember { mutableStateOf(false) }
            val prefsF = com.lately.app.data.LocalAppPrefs.current
            FaceColor.entries.forEach { c ->
                if (c == FaceColor.CUSTOM) {
                    val custom = com.lately.app.domain.model.parseHexColor(prefsF?.string("faceCustom", "#FFD166") ?: "#FFD166")
                    Swatch(c.label, custom, look.color == c, ring = look.color != c) { faceWheel = true }
                } else Swatch(c.label, c.color, look.color == c) { onLook(look.copy(color = c)) }
            }
            if (faceWheel && prefsF != null) {
                com.lately.app.ui.components.WheelDialog(
                    start = prefsF.string("faceCustom", "#FFD166"), taken = emptyList(), title = "Face color",
                    extraProblem = { hex ->
                        if (com.lately.app.ui.theme.contrastRatio(com.lately.app.domain.model.parseHexColor(hex), com.lately.app.ui.theme.FaceInk) < 4f)
                            "Too dark for the face to show. Try a lighter color." else null
                    },
                    onDismiss = { faceWheel = false },
                    onUse = { prefsF.set("faceCustom", it); onLook(look.copy(color = FaceColor.CUSTOM)); faceWheel = false }
                )
            }
        }

        Group("Petal shape")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            PetalShape.entries.forEach {
                GatePill(game, "shape:${it.name}", it.label, look.shape == it, { hint = it }) { onLook(look.copy(shape = it)) }
            }
        }

        Group("Petal fill")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            FillStyle.entries.forEach {
                GatePill(game, "fill:${it.name}", it.label, look.fill == it, { hint = it }) { onLook(look.copy(fill = it)) }
            }
        }

        Group("Petal colors")
        val prefs = com.lately.app.data.LocalAppPrefs.current
        if (prefs != null) {
            val scheme = PetalScheme.from(prefs.string(PetalScheme.KEY, "NATURAL"))
            val mono = prefs.string(PetalScheme.MONO_KEY, "#7DB4F5")
            var wheel by remember { mutableStateOf(false) }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                PetalScheme.entries.forEach {
                    GatePill(game, "scheme:${it.name}", it.label, scheme == it, { hint = it }) {
                        prefs.set(PetalScheme.KEY, it.name)
                        if (it == PetalScheme.MONO) wheel = true
                    }
                }
            }
            if (scheme == PetalScheme.MONO) {
                Text(
                    "Every petal becomes a shade of one color.",
                    style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
                )
                ChoicePill("Change the color", false, { wheel = true })
            }
            if (wheel) {
                com.lately.app.ui.components.WheelDialog(
                    start = mono, taken = emptyList(), title = "Pick your color",
                    onDismiss = { wheel = false },
                    onUse = { prefs.set(PetalScheme.MONO_KEY, it); wheel = false }
                )
            }
        }

        Group("Extras")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Accessory.entries.forEach {
                GatePill(game, "accessory:${it.name}", it.label, look.accessory == it, { hint = it }) { onLook(look.copy(accessory = it)) }
            }
        }

        Group("Theme")
        ThemeOptions.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { (mode, label) ->
                    val themeId = "theme:$mode"
                    val themeOpen = game?.isUnlocked(themeId) ?: true
                    ThemeTile(
                        if (themeOpen) label else "$label Ã‚Â· ${com.lately.app.domain.Shop.price(themeId)}",
                        mode, themeMode, accent, Modifier.weight(1f)
                    ) { if (themeOpen) onTheme(mode) else hint = themeId }
                }
            }
        }

        val prefsT = com.lately.app.data.LocalAppPrefs.current
        if (prefsT != null) {
            val customs = com.lately.app.ui.theme.CustomTheme.parseAll(prefsT.string("customThemes", ""))
            var builder by remember { mutableStateOf(false) }
            Group("My themes")
            if (customs.isNotEmpty()) {
                customs.chunked(3).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        row.forEach { c -> ThemeTile(c.name, c.key, themeMode, accent, Modifier.weight(1f)) { onTheme(c.key) } }
                        repeat(3 - row.size) { Spacer(Modifier.weight(1f)) }
                    }
                }
                customs.firstOrNull { it.key == themeMode }?.let { current ->
                    ChoicePill("Delete \"${current.name}\"", false, {
                        prefsT.set("customThemes", com.lately.app.ui.theme.CustomTheme.encodeAll(customs - current))
                        onTheme("DARK")
                    })
                }
            }
            ChoicePill("+ Make your own", false, { builder = true })
            if (builder) {
                ThemeBuilderDialog(
                    initial = null,
                    onDismiss = { builder = false },
                    onSave = { c ->
                        prefsT.set("customThemes", com.lately.app.ui.theme.CustomTheme.encodeAll(customs + c))
                        builder = false
                        onTheme(c.key)
                    }
                )
            }
        }
        val prefsS = com.lately.app.data.LocalAppPrefs.current
        if (prefsS != null) {
            Group("Button and card style")
            val styleNow = com.lately.app.ui.theme.UiStyle.from(prefsS.string(com.lately.app.ui.theme.UiStyle.KEY, "FLAT"))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                com.lately.app.ui.theme.UiStyle.entries.forEach {
                    GatePill(game, "style:${it.name}", it.label, styleNow == it, { hint = it }) { prefsS.set(com.lately.app.ui.theme.UiStyle.KEY, it.name) }
                }
                ChoicePill(
                    "Gradients", prefsS.bool(com.lately.app.ui.theme.UiStyle.GRADIENT_KEY, false),
                    { prefsS.set(com.lately.app.ui.theme.UiStyle.GRADIENT_KEY, !prefsS.bool(com.lately.app.ui.theme.UiStyle.GRADIENT_KEY, false)) }
                )
            }
            Group("Font")
            val fontNow = com.lately.app.ui.theme.AppFont.from(prefsS.string(com.lately.app.ui.theme.AppFont.KEY, "NUNITO"))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                com.lately.app.ui.theme.AppFont.entries.forEach {
                    GatePill(game, "font:${it.name}", it.label, fontNow == it, { hint = it }) { prefsS.set(com.lately.app.ui.theme.AppFont.KEY, it.name) }
                }
            }
        }
        Group("Accent color")
        Text(
            "Buttons, highlights and the tab bar.",
            style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
        )
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            AccentChoice.entries.forEach { choice ->
                val color = if (choice == AccentChoice.AUTO) paletteFor(themeMode).accent
                else if (paletteFor(themeMode).isDark) choice.onDark else choice.onLight
                Swatch(choice.label, color, accent == choice.name, ring = choice == AccentChoice.AUTO) { onAccent(choice.name) }
            }
            var accentWheel by remember { mutableStateOf(false) }
            val customOn = accent.startsWith("#")
            Swatch("Any color", if (customOn) com.lately.app.domain.model.parseHexColor(accent) else Color.Gray, customOn, ring = !customOn) { accentWheel = true }
            if (accentWheel) {
                val base = paletteFor(themeMode)
                com.lately.app.ui.components.WheelDialog(
                    start = if (customOn) accent else "#FF8FBF",
                    taken = listOf(
                        com.lately.app.domain.ColorRules.toHex(base.bg.toArgb()),
                        com.lately.app.domain.ColorRules.toHex(base.ink.toArgb())
                    ),
                    title = "Accent color",
                    extraProblem = { hex ->
                        if (com.lately.app.ui.theme.contrastRatio(com.lately.app.domain.model.parseHexColor(hex), base.bg) < 3f)
                            "That is hard to see on this background. Try lighter or darker." else null
                    },
                    onDismiss = { accentWheel = false },
                    onUse = { onAccent(it); accentWheel = false }
                )
            }
        }
        Spacer(Modifier.height(4.dp))
    }
}

@Composable
private fun Group(title: String) {
    Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 6.dp))
}

@Composable
private fun Swatch(
    label: String,
    color: androidx.compose.ui.graphics.Color,
    picked: Boolean,
    ring: Boolean = false,
    onClick: () -> Unit
) {
    val palette = Lately.palette
    Box(
        Modifier
            .size(48.dp)
            .semantics { selected = picked; contentDescription = label }
            .bouncy(role = Role.RadioButton, pressScale = 0.9f, onClick = onClick)
            .then(if (picked) Modifier.border(3.dp, palette.ink, CircleShape) else Modifier)
            .padding(5.dp)
            .background(color, CircleShape)
            .then(if (ring && !picked) Modifier.border(2.dp, palette.inkSoft, CircleShape) else Modifier)
    )
}

@Composable
fun ThemeTile(
    label: String,
    mode: String,
    selectedMode: String,
    accent: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val palette = Lately.palette
    val preview = paletteFor(mode)
    val picked = mode == selectedMode
    Column(
        modifier = modifier
            .semantics { selected = picked; contentDescription = "$label theme" }
            .bouncy(role = Role.RadioButton, pressScale = 0.96f, onClick = onClick)
            .background(preview.bg, CardShape)
            .then(if (picked) Modifier.border(3.dp, palette.accent, CardShape) else Modifier)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
            Box(Modifier.size(24.dp).background(preview.accent, BlobShape(seed = 2)))
            Box(Modifier.size(24.dp).background(preview.surface, BlobShape(seed = 5)))
        }
        Text(label, style = MaterialTheme.typography.labelLarge, color = preview.ink, maxLines = 1)
    }
}

/** A choice that is locked until bought in the shop. Locked ones show their price and ask for a hint. */
@Composable
private fun GatePill(
    game: com.lately.app.data.GameEngine?,
    id: String,
    label: String,
    selected: Boolean,
    onLocked: (String) -> Unit,
    onPick: () -> Unit
) {
    val open = game?.isUnlocked(id) ?: true
    if (open) ChoicePill(label, selected, onPick)
    else ChoicePill("$label  Ã‚Â·  ${com.lately.app.domain.Shop.price(id)}", false, { onLocked(id) })
}