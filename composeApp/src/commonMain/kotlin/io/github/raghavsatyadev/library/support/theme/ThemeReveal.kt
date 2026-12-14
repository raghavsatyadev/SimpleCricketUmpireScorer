package io.github.raghavsatyadev.library.support.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseInOutSine
import androidx.compose.animation.core.EaseOutSine
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.withSaveLayer
import androidx.compose.ui.unit.dp
import io.github.raghavsatyadev.diagnostics.ui.DiagnosticsHost
import kotlin.math.hypot
import kotlin.math.max
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

/** Light, dark, or the device's choice. */
enum class ThemeMode {
  System,
  Light,
  Dark;

  /** The next mode for a button that cycles through them. */
  fun next(): ThemeMode = entries[(ordinal + 1) % entries.size]

  /** Whether this mode shows the dark theme, given the device's own setting. */
  fun isDark(systemDark: Boolean): Boolean =
    when (this) {
      System -> systemDark
      Light -> false
      Dark -> true
    }
}

/** The chosen [ThemeMode] and how to change it. Get it from [LocalAppearance] inside [AppRoot]. */
@Stable
class Appearance internal constructor(mode: ThemeMode) {
  var mode: ThemeMode by mutableStateOf(mode)
    internal set
}

/** The app's [Appearance], or null outside [AppRoot] (previews). */
@Suppress("CompositionLocalAllowlist")
val LocalAppearance = staticCompositionLocalOf<Appearance?> { null }

/** The [ThemeReveal] of the enclosing [AppRoot], or null outside one. */
// The host sits at the root, like the theme, and only a theme button deep in a screen reads it.
@Suppress("CompositionLocalAllowlist")
val LocalThemeReveal = staticCompositionLocalOf<ThemeReveal?> { null }

/**
 * The app's root: [AppTheme] in the chosen [ThemeMode], with a [ThemeReveal] host around the
 * content. Platform entry points use this instead of [AppTheme]. The mode survives configuration
 * changes and app restarts ([ThemeModeStore]).
 */
@Composable
fun AppRoot(content: @Composable () -> Unit) {
  val store = rememberThemeModeStore()
  val appearance = remember(store) { Appearance(store.load()) }
  LaunchedEffect(appearance, store) { snapshotFlow { appearance.mode }.collect(store::save) }
  val dark = appearance.mode.isDark(isSystemInDarkTheme())
  SystemBarsFollow(dark)
  AppTheme(darkTheme = dark) {
    ThemeRevealHost(themeKey = dark) {
      CompositionLocalProvider(LocalAppearance provides appearance, content = content)
      DiagnosticsHost()
    }
  }
}

/**
 * Changes [appearance] to [next] through the [LocalThemeReveal] from [origin] (in root
 * coordinates), or at once where there is none. With animations off (reduced motion) or a change
 * that keeps the same colours (dark to "device" on a dark device) it also applies at once, with no
 * reveal: there is nothing to reveal, and a still would only hide the new icon until the reveal
 * gave up waiting.
 */
fun changeThemeMode(
  appearance: Appearance,
  next: ThemeMode,
  reveal: ThemeReveal?,
  origin: Offset,
  animate: Boolean,
  systemDark: Boolean,
) {
  val same = appearance.mode.isDark(systemDark) == next.isDark(systemDark)
  if (reveal == null || !animate || same) appearance.mode = next
  else reveal.start(origin) { appearance.mode = next }
}

/**
 * Changes the theme behind a still of the old frame, then uncovers the new theme with a circle
 * centred on the toggle that was tapped. The circle's edge is a 36dp blurred band, and nothing
 * under it is scaled or faded. The host records into [layer] only when a change asks for a still:
 * on desktop a recorded layer is a fixed picture, so recording every frame would freeze child
 * redraws (tickers, streams) until some input redrew the whole window.
 */
@Stable
class ThemeReveal
internal constructor(
  private val scope: CoroutineScope,
  private val layer: GraphicsLayer,
  private val themeKey: () -> Any,
) {
  private var still by mutableStateOf<ImageBitmap?>(null)
  private var origin by mutableStateOf(Offset.Zero)
  private val progress = Animatable(0f)
  private val layerPaint = Paint()
  private var job: Job? = null
  private var generation = 0L

  /**
   * Set while a change waits for the host to record the next frame into [layer]. Read in draw, so
   * setting it redraws the host.
   */
  internal var captureRequest by mutableStateOf<CompletableDeferred<Unit>?>(null)

  /**
   * Takes a still of the screen, runs [change], and once the new theme is on screen uncovers it
   * from [center] (root coordinates). A change that never reaches the screen drops the still after
   * a short wait. Called again mid-reveal, it drops the running reveal and captures a fresh frame,
   * so a half-masked frame is never baked into the next reveal.
   */
  fun start(center: Offset, change: () -> Unit) {
    val gen = ++generation
    job?.cancel()
    still = null
    captureRequest = null
    job = scope.launch {
      try {
        val before = themeKey()
        val request = CompletableDeferred<Unit>()
        captureRequest = request
        val recorded = withTimeoutOrNull(CAPTURE_WAIT_MILLIS) { request.await() } != null
        captureRequest = null
        val image = if (recorded) runCatching { layer.toImageBitmap() }.getOrNull() else null
        if (image == null) {
          change()
          return@launch
        }
        origin = center
        progress.snapTo(0f)
        still = image
        change()
        val shown =
          withTimeoutOrNull(THEME_WAIT_MILLIS) {
            snapshotFlow { themeKey() }.first { it != before }
          }
        if (shown != null) {
          progress.animateTo(1f, RevealSpec)
        }
      } finally {
        // A cancelled job must never clear the state of the reveal that replaced it.
        if (generation == gen) {
          captureRequest = null
          still = null
        }
      }
    }
  }

  internal fun DrawScope.drawStill() {
    val image = still ?: return
    val featherPx = REVEAL_FEATHER_DP.toPx()
    // The circle, soft band included, has cleared the farthest corner when the reveal ends.
    val farthest =
      max(
        max(hypot(origin.x, origin.y), hypot(size.width - origin.x, origin.y)),
        max(
          hypot(origin.x, size.height - origin.y),
          hypot(size.width - origin.x, size.height - origin.y),
        ),
      )
    val totalRadius = farthest + featherPx
    val r = totalRadius * progress.value
    drawContext.canvas.withSaveLayer(Rect(Offset.Zero, size), layerPaint) {
      drawImage(image)
      if (r > 0f) {
        val brush =
          if (r <= featherPx) {
            val centerAlpha = (r / featherPx).coerceIn(0f, 1f)
            Brush.radialGradient(
              colorStops =
                arrayOf(
                  0f to Color.Black.copy(alpha = centerAlpha),
                  1f to Color.Transparent,
                ),
              center = origin,
              radius = r,
            )
          } else {
            val innerStop = ((r - featherPx) / r).coerceIn(0f, 1f)
            Brush.radialGradient(
              colorStops =
                arrayOf(
                  0f to Color.Black,
                  innerStop to Color.Black,
                  1f to Color.Transparent,
                ),
              center = origin,
              radius = r,
            )
          }
        drawCircle(
          brush = brush,
          radius = r,
          center = origin,
          blendMode = BlendMode.DstOut,
        )
      }
    }
  }

  private companion object {
    const val THEME_WAIT_MILLIS = 1_000L
    const val CAPTURE_WAIT_MILLIS = 250L

    /** Width of the blurred band at the circle's edge. */
    val REVEAL_FEATHER_DP = 36.dp

    /** Grow to 10%, ease back to 8%, sweep to the corner: three sine legs, no overshoot. */
    val RevealSpec =
      keyframes<Float> {
        durationMillis = 1000
        0.10f at 300 using EaseOutSine
        0.08f at 550 using EaseInOutSine
        1f at 1000 using EaseInOutSine
      }
  }
}

/** Draws [content] and, during a theme change, the still of the old frame on top. */
@Composable
private fun ThemeRevealHost(themeKey: Any, content: @Composable () -> Unit) {
  val scope = rememberCoroutineScope()
  val layer = rememberGraphicsLayer()
  val key by rememberUpdatedState(themeKey)
  val reveal = remember(scope, layer) { ThemeReveal(scope, layer) { key } }
  CompositionLocalProvider(LocalThemeReveal provides reveal) {
    Box(
      modifier =
        Modifier.drawWithContent {
          val request = reveal.captureRequest
          if (request != null) {
            layer.record { this@drawWithContent.drawContent() }
            drawLayer(layer)
            request.complete(Unit)
          } else {
            drawContent()
          }
          with(reveal) { drawStill() }
        }
    ) {
      content()
    }
  }
}

/** Light status and navigation bar icons on a [dark] theme, dark icons otherwise (Android). */
@Composable internal expect fun SystemBarsFollow(dark: Boolean)
