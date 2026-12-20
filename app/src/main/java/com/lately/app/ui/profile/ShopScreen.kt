package com.lately.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.lately.app.data.AppPrefs
import com.lately.app.data.GameEngine
import com.lately.app.data.LocalAppPrefs
import com.lately.app.data.LocalGame
import com.lately.app.domain.Shop
import com.lately.app.ui.components.ChoicePill
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.LatelySwitch
import com.lately.app.ui.components.SettingRow
import com.lately.app.ui.theme.Accessory
import com.lately.app.ui.theme.AppFont
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.FillStyle
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.PetalScheme
import com.lately.app.ui.theme.PetalShape
import com.lately.app.ui.theme.ThemeOptions
import com.lately.app.ui.theme.UiStyle

/** An item that can be unlocked: its shop id, and the name shown. */
data class ShopItem(val id: String, val label: String)

private data class ShopSection(val title: String, val items: List<ShopItem>)

private val sections: List<ShopSection> = listOf(
    ShopSection("Hats and extras", Accessory.entries.filter { it != Accessory.NONE }.map { ShopItem("accessory:${it.name}", it.label) }),
    ShopSection("Petal shapes", PetalShape.entries.map { ShopItem("shape:${it.name}", it.label) }),
    ShopSection("Petal fills", FillStyle.entries.map { ShopItem("fill:${it.name}", it.label) }),
    ShopSection("Petal colors", PetalScheme.entries.map { ShopItem("scheme:${it.name}", it.label) }),
    ShopSection("Themes", ThemeOptions.map { (mode, label) -> ShopItem("theme:$mode", label) }),
    ShopSection("Button styles", UiStyle.entries.map { ShopItem("style:${it.name}", it.label) }),
    ShopSection("Fonts", AppFont.entries.map { ShopItem("font:${it.name}", it.label) })
).map { s -> s.copy(items = s.items.filter { Shop.price(it.id) > 0 }) }.filter { it.items.isNotEmpty() }

/** Dew you have, what each thing costs, and switches for people who just want it all open. */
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("$dew Dew", style = MaterialTheme.typography.displayMedium)
                Text(
                    "You earn Dew by checking in, journaling and finishing daily quests. Spending it never lowers your level.",
                    style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft
                )
            }
        }
        sections.forEach { section ->
            Text(section.title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 4.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                section.items.forEach { item ->
                    val owned = game.isUnlocked(item.id)
                    ChoicePill(
                        label = if (owned) "${item.label}  ✓" else "${item.label}  ·  ${Shop.price(item.id)}",
                        selected = owned,
                        onClick = { if (!owned) buying = item }
                    )
                }
            }
        }
        Text("Options", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
        SettingRow(
            "Show levels and quests",
            subtitle = "Turn the game card on Today off if you prefer it plain",
            glyph = "spark",
            trailing = { LatelySwitch(game.enabled, { prefs.set(GameEngine.ENABLED, it) }, "Show levels and quests") }
        )
        SettingRow(
            "Unlock everything",
            subtitle = "Open every item at once, no Dew needed",
            glyph = "lock",
            trailing = {
                LatelySwitch(prefs.bool(GameEngine.UNLOCK_ALL, false), { prefs.set(GameEngine.UNLOCK_ALL, it) }, "Unlock everything")
            }
        )
    }

    buying?.let { item ->
        val price = Shop.price(item.id)
        val enough = dew >= price
        AlertDialog(
            onDismissRequest = { buying = null },
            containerColor = palette.surface,
            shape = CardShape,
            title = { Text(item.label, style = MaterialTheme.typography.headlineSmall) },
            text = {
                Text(
                    if (enough) "Unlock for $price Dew? You have $dew." else "That costs $price Dew and you have $dew. A few more check-ins and it is yours.",
                    style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft
                )
            },
            confirmButton = {
                TextButton(onClick = { if (enough) game.buy(item.id, dew); buying = null }) {
                    Text(if (enough) "Unlock" else "OK", style = MaterialTheme.typography.labelLarge, color = palette.accent)
                }
            },
            dismissButton = if (enough) {
                { TextButton(onClick = { buying = null }) { Text("Not now", style = MaterialTheme.typography.labelLarge, color = palette.ink) } }
            } else null
        )
    }
}
