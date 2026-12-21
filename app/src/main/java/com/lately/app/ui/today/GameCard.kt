package com.lately.app.ui.today

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.lately.app.data.GameEngine
import com.lately.app.domain.Game
import com.lately.app.domain.GameState
import com.lately.app.ui.checkin.Confetti
import com.lately.app.ui.components.ButtonStyle
import com.lately.app.ui.components.GlyphIcon
import com.lately.app.ui.components.LatelyButton
import com.lately.app.ui.components.LatelyCard
import com.lately.app.ui.components.bouncy
import com.lately.app.ui.theme.BlobShape
import com.lately.app.ui.theme.CardShape
import com.lately.app.ui.theme.FaceInk
import com.lately.app.ui.theme.Lately
import com.lately.app.ui.theme.Motion
import com.lately.app.ui.theme.areaTone
import com.lately.app.ui.theme.rememberFlowClock
import com.lately.app.ui.theme.rememberMotionEnabled
import com.lately.app.ui.theme.tone
import kotlin.math.PI
import kotlin.math.sin

/**
 * Level, streak, Dew and today's three quests. Warm and optional: nothing here takes anything
 * away, and a missed day is forgiven once a week.
 */
@Composable
fun GameCard(game: GameEngine, modifier: Modifier = Modifier) {
    if (!game.enabled) return
    val palette = Lately.palette
    val state by game.state.collectAsState()
    val s = state ?: return

    // Congratulate once per level.
    var levelUp by remember { mutableStateOf<Int?>(null) }
    LaunchedEffect(s.level) {
        val seen = game.lastLevelSeen
        if (seen == 0) game.lastLevelSeen = s.level
        else if (s.level > seen) {
            levelUp = s.level
            game.lastLevelSeen = s.level
        }
    }

    LatelyCard(modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                LevelBadge(s.level)
                Column(Modifier.weight(1f)) {
                    Text(s.title, style = MaterialTheme.typography.titleMedium)
                    Text("Level ${s.level}  ·  ${s.totalXp} XP", style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
                }
                StreakPill(s.streak)
            }
            XpBar(s)
            s.quests.forEach { q -> QuestRow(q, game) }
        }
    }

    levelUp?.let { level -> LevelUpDialog(level, Game.titleFor(level)) { levelUp = null } }
}

@Composable
private fun LevelBadge(level: Int) {
    val palette = Lately.palette
    Box(
        Modifier.size(52.dp).background(palette.accent, BlobShape(seed = level + 1, wobble = 0.1f)),
        contentAlignment = Alignment.Center
    ) {
        Text("$level", style = MaterialTheme.typography.headlineSmall, color = palette.onAccent)
    }
}

@Composable
private fun StreakPill(days: Int) {
    val palette = Lately.palette
    Row(
        Modifier
            .semantics { contentDescription = "$days day streak" }
            .background(palette.surfaceHigh, CircleShape)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GlyphIcon("sun", if (days > 0) palette.accent else palette.inkSoft, size = 18.dp)
        Text("$days", style = MaterialTheme.typography.labelLarge)
    }
}

/** A bar that fills like liquid, the same waves as the petals. */
@Composable
private fun XpBar(s: GameState) {
    val palette = Lately.palette
    val motion = rememberMotionEnabled()
    val clock = com.lately.app.ui.theme.rememberSlowClock(24)
    val progress by animateFloatAsState(s.progress, if (motion) Motion.jelly() else snap(), label = "xp")
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(
            Modifier
                .fillMaxWidth()
                .height(18.dp)
                .semantics { contentDescription = "${s.xpIntoLevel} of ${s.xpForNext} XP to the next level" }
        ) {
            val r = size.height / 2f
            drawRoundRect(palette.surfaceHigh, Offset.Zero, size, CornerRadius(r))
            val fillW = size.width * progress.coerceIn(0f, 1f)
            if (fillW > 1f) {
                val t = clock.value
                clipPath(Path().apply { addRoundRect(androidx.compose.ui.geometry.RoundRect(0f, 0f, size.width, size.height, CornerRadius(r))) }) {
                    val wave = Path().apply {
                        moveTo(0f, 0f)
                        val steps = 12
                        for (i in 0..steps) {
                            // The right edge of the liquid ripples.
                            val edge = fillW + size.height * 0.3f * sin(t * 4f + i * 0.9f)
                            lineTo(edge.coerceIn(0f, size.width), size.height * i / steps)
                        }
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(wave, palette.accent)
                }
            }
        }
        Text("${s.xpIntoLevel} / ${s.xpForNext} XP to level ${s.level + 1}", style = MaterialTheme.typography.labelSmall, color = palette.inkSoft)
    }
}

@Composable
private fun QuestRow(q: Game.Quest, game: GameEngine) {
    val palette = Lately.palette
    val claimed = game.isClaimed(q.id)
    val fill by animateColorAsState(if (q.done) palette.accent else palette.surfaceHigh, Motion.color(), label = "questDone")
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(32.dp).background(fill, BlobShape(seed = q.id.length + 2)), contentAlignment = Alignment.Center) {
            if (q.done) GlyphIcon("check", palette.onAccent, size = 16.dp, strokeWidth = 2.6f)
        }
        Column(Modifier.weight(1f)) {
            Text(q.title, style = MaterialTheme.typography.titleMedium, color = if (q.done) palette.inkSoft else palette.ink)
            Text(q.hint, style = MaterialTheme.typography.bodyMedium, color = palette.inkSoft)
        }
        when {
            claimed -> Text("Claimed", style = MaterialTheme.typography.labelSmall, color = palette.inkSoft)
            q.done -> Box(
                Modifier
                    .bouncy(pressScale = 0.92f) { game.claim(q) }
                    .background(palette.accent, CircleShape)
                    .padding(horizontal = 14.dp, vertical = 8.dp)
            ) { Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Claim", style = MaterialTheme.typography.labelLarge, color = palette.onAccent)
                    com.lately.app.ui.components.DewAmount(q.reward, prefix = "+", color = palette.onAccent, coin = 16.dp)
                }
            }
            else -> com.lately.app.ui.components.DewAmount(q.reward, prefix = "+", color = palette.inkSoft, coin = 16.dp)
        }
    }
}

@Composable
private fun LevelUpDialog(level: Int, title: String, onDismiss: () -> Unit) {
    val palette = Lately.palette
    val tones = remember(palette) {
        listOf("#7DB4F5", "#A8D672", "#FFD166", "#F28BA8", "#B79CF2").map { palette.tone(com.lately.app.domain.model.parseHexColor(it)) }
    }
    Dialog(onDismissRequest = onDismiss) {
        Box(Modifier.fillMaxWidth().background(palette.surface, CardShape).padding(24.dp), contentAlignment = Alignment.Center) {
            Confetti(tones, Modifier.size(300.dp))
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    Modifier.size(84.dp).background(palette.accent, BlobShape(seed = level + 3, wobble = 0.1f)),
                    contentAlignment = Alignment.Center
                ) { Text("$level", style = MaterialTheme.typography.displayMedium, color = palette.onAccent) }
                Text("Level $level!", style = MaterialTheme.typography.headlineMedium)
                Text("Blossom says you are now a $title.", style = MaterialTheme.typography.bodyLarge, color = palette.inkSoft)
                Spacer(Modifier.height(6.dp))
                LatelyButton("Yay", onDismiss, modifier = Modifier.fillMaxWidth())
            }
        }
    }
}
