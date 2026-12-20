package com.lately.app.ui.profile

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lately.app.data.GameEngine
import com.lately.app.data.LocalAppPrefs
import com.lately.app.data.LocalGame
import com.lately.app.domain.Shop
import com.lately.app.domain.model.parseHexColor
import com.lately.app.ui.checkin.Confetti
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.DewAmount
import com.lately.app.ui.components.DewCoin
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelySwitch
import com.lately.app.ui.components.SettingRow
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.Accessory
import com.lately.app.ui.theme.AppFont
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.FaceKind
import com.lately.app.ui.theme.FillStyle
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.PetalScheme
import com.lately.app.ui.theme.PetalShape
import com.lately.app.ui.theme.ThemeOptions
import com.lately.app.ui.theme.UiStyle
import com.lately.app.ui.theme.surfaceStyle
import com.lately.app.ui.theme.tone

/** An item that can be unlocked: its shop id, and the name shown. */
data class ShopItem(val id: String, val label: String)

private data class ShopSection(val title: String, val items: List<ShopItem>)

private val sections: List<ShopSection> = listOf(
    ShopSection("Characters", FaceKind.entries.map { ShopItem("kind:${it.name}", it.label) }),
    ShopSection("Hats and extras", Accessory.entries.filter { it != Accessory.NONE }.map { ShopItem("accessory:${it.name}", it.label) }),
    ShopSection("Petal shapes", PetalShape.entries.map { ShopItem("shape:${it.name}", it.label) }),
    ShopSection("Petal fills", FillStyle.entries.map { ShopItem("fill:${it.name}", it.label) }),
    ShopSection("Petal colors", PetalScheme.entries.map { ShopItem("scheme:${it.name}", it.label) }),
    ShopSection("Themes", ThemeOptions.map { (mode, label) -> ShopItem("theme:$mode", label) }),
    ShopSection("Button styles", UiStyle.entries.map { ShopItem("style:${it.name}", it.label) }),
    ShopSection("Fonts", AppFont.entries.map { ShopItem("font:${it.name}", it.label) })
).map { s -> s.copy(items = s.items.filter { Shop.price(it.id) > 0 }) }.filter { it.items.isNotEmpty() }

/** The display name of a shop id, for dialogs opened from elsewhere. */
fun shopLabel(id: String): String =
    sections.flatMap { it.items }.firstOrNull { it.id == id }?.label ?: id.substringAfter(':').lowercase().replaceFirstChar { it.uppercase() }

/** Your Dew, what each thing costs, and switches for people who just want it all open. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ShopScreen() {
    val palette = Lately.palette
    val game = LocalGame.current ?: return
    val prefs = LocalAppPrefs.current ?: return
    val state by game.state.collectAsState(initial = null)
    val dew = state?.dew ?: 0
    var buying by remember { mutableStateOf<ShopItem?>(null) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        LatelyCard {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DewCoin(56.dp)
                Column(Modifier.weight(1f)) {
                    Text("$dew Dew", style = MaterialTheme.typography.displayMedium)
                    Text(
                        "Earn Dew with check-ins, quests and the little things on Today. Spending never lowers your level.",
                        style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
                    )
                }
            }
        }
        sections.forEach { section ->
            Text(section.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                section.items.forEach { item ->
                    ShopTile(item, owned = game.isUnlocked(item.id), affordable = dew >= Shop.price(item.id)) { buying = item }
                }
            }
        }
        Text("Options", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        SettingRow(
            "Show levels and Dew",
            subtitle = "Turn the game cards on Today off if you prefer it plain",
            glyph = "spark",
            trailing = { LatelySwitch(game.enabled, { prefs.set(GameEngine.ENABLED, it) }, "Show levels and Dew") }
        )
        SettingRow(
            "Unlock everything",
            subtitle = "Open every item at once, no Dew needed",
            glyph = "lock",
            trailing = { LatelySwitch(prefs.bool(GameEngine.UNLOCK_ALL, false), { prefs.set(GameEngine.UNLOCK_ALL, it) }, "Unlock everything") }
        )
    }

    buying?.let { item -> BuyDialog(item.id, item.label, onDismiss = { buying = null }) }
}

/** One item: its name and a price tag, or a tick once it is yours. */
@Composable
private fun ShopTile(item: ShopItem, owned: Boolean, affordable: Boolean, onClick: () -> Unit) {
    val palette = Lately.palette
    val shape = RoundedCornerShape(50)
    Row(
        Modifier
            .semantics { contentDescription = if (owned) "${item.label}, owned" else "${item.label}, ${Shop.price(item.id)} Dew" }
            .bouncy(enabled = !owned, role = Role.Button, onClick = onClick)
            .surfaceStyle(if (owned) palette.surfaceHigh else palette.surface, shape)
            .then(if (!owned && affordable) Modifier.border(2.dp, palette.accent, shape) else Modifier)
            .defaultMinSize(minHeight = 48.dp)
            .padding(start = 16.dp, end = 12.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text(item.label, style = MaterialTheme.typography.labelLarge, color = if (owned) palette.inkSoft else palette.ink, maxLines = 1)
        if (owned) GlyphIcon("check", palette.accent, size = 18.dp, strokeWidth = 2.6f)
        else DewAmount(Shop.price(item.id), coin = 16.dp, color = if (affordable) palette.ink else palette.inkSoft)
    }
}

/**
 * Buying, as a small moment: the price, what you have and what you will have left. After
 * unlocking, the dialog turns into a celebration. Used by the shop and by locked choices in Look.
 */
@Composable
fun BuyDialog(id: String, label: String, onDismiss: () -> Unit) {
    val palette = Lately.palette
    val game = LocalGame.current ?: return
    val state by game.state.collectAsState(initial = null)
    val dew = state?.dew ?: 0
    val price = Shop.price(id)
    var bought by remember { mutableStateOf(false) }
    val tones = remember(palette) {
        listOf("#FFCB45", "#F28BA8", "#8FDCBF", "#8EC5FF", "#B79CF2").map { palette.tone(parseHexColor(it)) }
    }
    Dialog(onDismissRequest = onDismiss) {
        Box(Modifier.fillMaxWidth().background(palette.surface, CardShape).padding(24.dp), contentAlignment = Alignment.Center) {
            AnimatedContent(
                targetState = bought,
                transitionSpec = { (fadeIn() + scaleIn(initialScale = 0.85f)) togetherWith fadeOut() },
                label = "buy"
            ) { done ->
                if (done) {
                    Box(contentAlignment = Alignment.Center) {
                        Confetti(tones, Modifier.size(280.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Unlocked!", style = MaterialTheme.typography.displayMedium)
                            Text("$label is yours. Find it in Look and Blossom.", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft, textAlign = TextAlign.Center)
                            LatelyButton("Yay", onDismiss, modifier = Modifier.fillMaxWidth())
                        }
                    }
                } else {
                    val enough = dew >= price
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Text(label, style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                        DewAmount(price, coin = 36.dp, style = MaterialTheme.typography.displayMedium)
                        Row(
                            Modifier.fillMaxWidth().background(palette.surfaceHigh, CardShape).padding(14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text("You have", style = MaterialTheme.typography.labelSmall, color = palette.inkSoft)
                                DewAmount(dew, coin = 18.dp)
                            }
                            GlyphIcon("chevron", palette.inkSoft, size = 18.dp)
                            Column(horizontalAlignment = Alignment.End) {
                                Text(if (enough) "After" else "Still need", style = MaterialTheme.typography.labelSmall, color = palette.inkSoft)
                                DewAmount(if (enough) dew - price else price - dew, coin = 18.dp)
                            }
                        }
                        if (enough) {
                            LatelyButton("Unlock", onClick = { if (game.buy(id, dew)) bought = true }, glyph = "check", modifier = Modifier.fillMaxWidth())
                            LatelyButton("Not now", onDismiss, style = ButtonStyle.Soft, modifier = Modifier.fillMaxWidth())
                        } else {
                            Text(
                                "Almost there. Check in, finish a quest or do a little thing on Today to earn more.",
                                style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft, textAlign = TextAlign.Center
                            )
                            LatelyButton("OK", onDismiss, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }
            }
        }
    }
}
