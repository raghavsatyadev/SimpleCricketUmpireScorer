package io.github.raghavsatyadev.scus.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.BySelector
import androidx.test.uiautomator.StaleObjectException
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

internal const val TARGET_APP_ID = "io.github.raghavsatyadev.scus"
private const val FIND_TIMEOUT_MS = 2_500L
private const val IDLE_TIMEOUT_MS = 3_000L
private const val SETTLE_MS = 700L
private const val LAUNCH_TIMEOUT_MS = 5_000L

/** The tested app's id, injected by the Gradle build so Dev and Prod both work. */
internal fun benchmarkTargetPackageName(): String =
  InstrumentationRegistry.getArguments().getString("targetAppId")?.takeIf { it.isNotBlank() }
    ?: TARGET_APP_ID

internal fun pattern(alternatives: String): Pattern =
  Pattern.compile(".*($alternatives).*", Pattern.CASE_INSENSITIVE or Pattern.UNICODE_CASE)

internal fun MacrobenchmarkScope.settle(delayMs: Long = SETTLE_MS) {
  device.waitForIdle(IDLE_TIMEOUT_MS)
  Thread.sleep(delayMs)
}

internal fun MacrobenchmarkScope.find(
  pattern: Pattern,
  timeoutMs: Long = FIND_TIMEOUT_MS,
): UiObject2? =
  device.wait(Until.findObject(By.desc(pattern)), timeoutMs)
    ?: device.wait(Until.findObject(By.text(pattern)), timeoutMs)

/** Taps the first on-screen match; returns false when nothing matched so flows stay tolerant. */
internal fun MacrobenchmarkScope.clickOptional(
  pattern: Pattern,
  timeoutMs: Long = FIND_TIMEOUT_MS,
): Boolean {
  val selector =
    when {
      device.wait(Until.hasObject(By.desc(pattern)), timeoutMs) -> By.desc(pattern)
      device.wait(Until.hasObject(By.text(pattern)), timeoutMs) -> By.text(pattern)
      else -> return false
    }
  val clicked =
    onFresh(selector) {
      val center = it.visibleCenter
      device.click(center.x, center.y)
    }
  settle()
  return clicked
}

/**
 * Finds the object afresh for every try: a recomposition or screen transition between the find and
 * the use leaves a held UiObject2 stale. False when nothing matches.
 */
internal fun MacrobenchmarkScope.onFresh(
  selector: BySelector,
  action: (UiObject2) -> Unit,
): Boolean {
  repeat(3) {
    val target = device.findObject(selector) ?: return false
    try {
      action(target)
      return true
    } catch (_: StaleObjectException) {
      device.waitForIdle()
    }
  }
  return false
}

internal fun MacrobenchmarkScope.scrollDownAndUp(steps: Int = 40) {
  val midX = device.displayWidth / 2
  val bottomY = (device.displayHeight * 0.75).toInt()
  val topY = (device.displayHeight * 0.25).toInt()
  device.swipe(midX, bottomY, midX, topY, steps)
  settle()
  device.swipe(midX, topY, midX, bottomY, steps)
  settle()
}

internal fun MacrobenchmarkScope.pressBackAndSettle() {
  device.pressBack()
  settle()
}

internal fun MacrobenchmarkScope.launchApp() {
  pressHome()
  startActivityAndWait()
  // Wait for the app's root window, so the first lookup doesn't race the splash screen.
  device.wait(Until.hasObject(By.pkg(packageName).depth(0)), LAUNCH_TIMEOUT_MS)
  dismissFirstRun()
}

/** The dashboard's start buttons: the preset card, or the add button above a list of matches. */
internal val START_MATCH: Pattern = pattern("Start \\d+-Over|Add Match")

/**
 * Leaves the first-run guide and turns down the logs prompt that opens shortly after it; both cover
 * the app on a fresh install. Fails when the home screen still isn't there, so a blocked run never
 * ships a profile without the main screens.
 */
private fun MacrobenchmarkScope.dismissFirstRun() {
  clickOptional(pattern("Skip"))
  clickOptional(pattern("Not now"))
  check(find(START_MATCH) != null) { "The dashboard never appeared" }
}
