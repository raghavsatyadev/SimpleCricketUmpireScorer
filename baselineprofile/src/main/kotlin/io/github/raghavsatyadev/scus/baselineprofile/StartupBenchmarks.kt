package io.github.raghavsatyadev.scus.baselineprofile

import androidx.benchmark.macro.BaselineProfileMode
import androidx.benchmark.macro.CompilationMode
import androidx.benchmark.macro.FrameTimingMetric
import androidx.benchmark.macro.StartupMode
import androidx.benchmark.macro.StartupTimingMetric
import androidx.benchmark.macro.junit4.MacrobenchmarkRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.LargeTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Cold-start timing with and without the baseline profile. Compare `startupNoCompilation` against
 * `startupBaselineProfile` on a physical device; emulator numbers are not meaningful.
 */
@RunWith(AndroidJUnit4::class)
@LargeTest
class StartupBenchmarks {
  @get:Rule val rule = MacrobenchmarkRule()

  @Test fun startupNoCompilation() = startup(CompilationMode.None())

  @Test fun startupBaselineProfile() = startup(CompilationMode.Partial(BaselineProfileMode.Require))

  private fun startup(compilationMode: CompilationMode) =
    rule.measureRepeated(
      packageName = benchmarkTargetPackageName(),
      metrics = listOf(StartupTimingMetric(), FrameTimingMetric()),
      compilationMode = compilationMode,
      startupMode = StartupMode.COLD,
      iterations = 10,
      setupBlock = { pressHome() },
    ) {
      startActivityAndWait()
      settle()
    }
}
