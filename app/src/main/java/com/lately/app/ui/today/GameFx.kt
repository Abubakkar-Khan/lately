package com.lately.app.ui.today

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalContext
import com.lately.app.R
import com.lately.app.data.LocalAppPrefs
import com.lately.app.ui.components.starPath
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

/** Every sound the games can make. */
enum class Sfx(val res: Int) {
    POP(R.raw.sfx_pop), CATCH(R.raw.sfx_catch), GOLDEN(R.raw.sfx_golden), FLIP(R.raw.sfx_flip),
    MATCH(R.raw.sfx_match), MISS(R.raw.sfx_miss), PLANT(R.raw.sfx_plant), RAKE(R.raw.sfx_rake),
    WIN(R.raw.sfx_win), COIN(R.raw.sfx_coin), NOTE(R.raw.sfx_note)
}

const val GAME_SOUND_KEY = "gameSound"

private class SfxPlayer(context: Context) {
    private val pool = SoundPool.Builder()
        .setMaxStreams(8)
        .setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        .build()
    private val ids = HashMap<Sfx, Int>()

    init {
        Sfx.entries.forEach { ids[it] = pool.load(context, it.res, 1) }
    }

    fun play(sound: Sfx, rate: Float, volume: Float) {
        val id = ids[sound] ?: return
        pool.play(id, volume, volume, 1, 0, rate.coerceIn(0.5f, 2f))
    }

    fun release() = pool.release()
}

/**
 * Returns a function that plays a sound. [rate] 0.5 to 2 changes the pitch, so a combo can climb.
 * Sound follows the "Game sounds" switch in the game frame (on by default).
 */
@Composable
fun rememberSfx(): (Sfx, Float, Float) -> Unit {
    val context = LocalContext.current.applicationContext
    val prefs = LocalAppPrefs.current
    val player = remember { SfxPlayer(context) }
    DisposableEffect(Unit) { onDispose { player.release() } }
    return remember(prefs) {
        { sound, rate, volume -> if (prefs?.bool(GAME_SOUND_KEY, true) != false) player.play(sound, rate, volume) }
    }
}

/** One bit of a burst: a dot or a four-point star that flies out, falls and fades. */
class Particle(
    val x: Float, val y: Float, val vx: Float, val vy: Float,
    val born: Float, val life: Float, val size: Float, val color: Color, val star: Boolean
)

/** A pool of particles. Add with [burst]; draw with [drawParticles] using the same clock. */
class Particles {
    val items = mutableStateListOf<Particle>()
    private val rng = Random(11)

    /**
     * Throws [count] bits out from ([x], [y]). [speed] and [size] are in pixels; [gravity] is read by the drawer.
     */
    fun burst(x: Float, y: Float, now: Float, colors: List<Color>, count: Int = 14, speed: Float = 420f, size: Float = 9f, star: Boolean = true) {
        // Drop the dead ones first so the list never grows without bound.
        if (items.size > 160) items.removeAll { now - it.born > it.life }
        repeat(count) { i ->
            val a = (rng.nextFloat() * 2f * PI).toFloat()
            val s = speed * (0.35f + 0.65f * rng.nextFloat())
            items += Particle(
                x, y, cos(a) * s, sin(a) * s - speed * 0.25f, now, 0.55f + 0.5f * rng.nextFloat(),
                size * (0.6f + 0.8f * rng.nextFloat()), colors[(i + rng.nextInt(colors.size)) % colors.size], star && i % 2 == 0
            )
        }
    }

    /** A straight spray, used for sand puffs and trails. */
    fun puff(x: Float, y: Float, now: Float, color: Color, count: Int = 8, spread: Float = 120f, size: Float = 6f) {
        if (items.size > 160) items.removeAll { now - it.born > it.life }
        repeat(count) {
            val a = (-PI.toFloat() * rng.nextFloat())
            val s = spread * (0.3f + 0.7f * rng.nextFloat())
            items += Particle(x, y, cos(a) * s, sin(a) * s, now, 0.4f + 0.3f * rng.nextFloat(), size * (0.6f + 0.8f * rng.nextFloat()), color, false)
        }
    }
}

/** Draws every live particle at time [now]. */
fun DrawScope.drawParticles(particles: Particles, now: Float, gravity: Float = 900f) {
    particles.items.forEach { p ->
        val age = now - p.born
        if (age < 0f || age > p.life) return@forEach
        val f = age / p.life
        val x = p.x + p.vx * age
        val y = p.y + p.vy * age + 0.5f * gravity * age * age
        val alpha = (1f - f * f).coerceIn(0f, 1f)
        val size = p.size * (1f - 0.5f * f)
        if (p.star) drawPath(starPath(x, y, size * 1.5f), p.color.copy(alpha = alpha))
        else drawCircle(p.color.copy(alpha = alpha), size, Offset(x, y))
    }
}

/** A small sine wobble helper used by several games. */
fun wobble(t: Float, speed: Float, phase: Float = 0f): Float = sin(t * speed + phase)
