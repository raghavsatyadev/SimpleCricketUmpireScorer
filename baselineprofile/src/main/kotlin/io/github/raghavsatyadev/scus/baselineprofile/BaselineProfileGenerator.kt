package io.github.raghavsatyadev.scus.baselineprofile

import androidx.benchmark.macro.MacrobenchmarkScope
import androidx.benchmark.macro.junit4.BaselineProfileRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.uiautomator.By
import androidx.test.uiautomator.StaleObjectException
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Generates the baseline profile and the startup profile for the app.
 *
 * Run with `./gradlew :androidCMP:generateBaselineProfile` (CI uses a managed device).
 */
@RunWith(AndroidJUnit4::class)
class BaselineProfileGenerator {
  @get:Rule val rule = BaselineProfileRule()

  /** Cold start to the first drawn dashboard. Also written to the startup profile (DEX layout). */
  @Test
  fun generateStartupProfile() {
    rule.collect(
      packageName = benchmarkTargetPackageName(),
      includeInStartupProfile = true,
      maxIterations = 5,
      stableIterations = 3,
    ) {
      launchApp()
      settle()
    }
  }

  /** The three user journeys that matter after launch. */
  @Test
  fun generateCriticalUserJourneys() {
    rule.collect(
      packageName = benchmarkTargetPackageName(),
      includeInStartupProfile = false,
      maxIterations = 5,
      stableIterations = 3,
    ) {
      launchApp()
      settle()
      startAndOpenMatch()
      scrollMatchList()
      scoreAndUndo()
      pressHome()
    }
  }

  /** CUJ: create a match from the FAB, save it, then open it from the list. */
  private fun MacrobenchmarkScope.startAndOpenMatch() {
    if (!clickOptional(pattern("Add Match"))) return
    settle()
    fillEmptyTextFields()
    clickOptional(pattern("Save"))
    settle(1_500L)
    // Saving either opens the new match or returns to the list; open the first card if needed.
    if (find(pattern("Add Run"), 1_000L) == null) {
      clickOptional(pattern("Royals|Strikers|Team 1|vs"), 1_000L)
      settle(1_500L)
    }
  }

  /** CUJ: scroll the match list down and back up. */
  private fun MacrobenchmarkScope.scrollMatchList() {
    if (find(pattern("Add Match"), 1_000L) == null) pressBackAndSettle()
    repeat(2) { scrollDownAndUp() }
  }

  /** CUJ: score runs and balls, then undo them with the minus buttons. */
  private fun MacrobenchmarkScope.scoreAndUndo() {
    if (find(pattern("Add Run"), 1_000L) == null) {
      // Open the first match card on the list.
      val x = device.displayWidth / 2
      device.click(x, (device.displayHeight * 0.38).toInt())
      settle(1_500L)
    }
    repeat(3) { clickOptional(pattern("Add Run"), 1_000L) }
    repeat(3) { clickOptional(pattern("Add Ball"), 1_000L) }
    clickOptional(pattern("Add Wicket"), 1_000L)
    clickOptional(pattern("Minus Wicket"), 1_000L)
    clickOptional(pattern("Minus Run"), 1_000L)
    clickOptional(pattern("Minus Ball"), 1_000L)
    pressBackAndSettle()
  }

  /** Types a name or place into every empty text field on the create-match form. */
  private fun MacrobenchmarkScope.fillEmptyTextFields() {
    val samples = listOf("Ahmedabad Royals", "Surat Strikers", "6", "City Ground")
    val fields = By.clazz("android.widget.EditText")
    var index = 0
    // Query again for every field: dismissing the keyboard recomposes the form.
    while (true) {
      val field = device.findObjects(fields).getOrNull(index) ?: break
      try {
        if (field.text.isNullOrBlank()) {
          field.click()
          device.findObjects(fields).getOrNull(index)?.text = samples[index % samples.size]
          device.pressBack() // dismiss the keyboard
          settle(300L)
        }
      } catch (_: StaleObjectException) {
        settle(300L)
      }
      index++
    }
  }
}
