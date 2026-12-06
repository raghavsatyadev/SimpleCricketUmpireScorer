package io.github.raghavsatyadev.scus.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.uiautomator.By
import androidx.test.uiautomator.UiObject2
import androidx.test.uiautomator.Until
import java.util.regex.Pattern

internal const val TARGET_APP_ID = "io.github.raghavsatyadev.scus"
private const val FIND_TIMEOUT_MS = 2_500L
private const val IDLE_TIMEOUT_MS = 3_000L
private const val SETTLE_MS = 700L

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
  val target = find(pattern, timeoutMs) ?: return false
  val center = target.visibleCenter
  device.click(center.x, center.y)
  settle()
  return true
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
}
