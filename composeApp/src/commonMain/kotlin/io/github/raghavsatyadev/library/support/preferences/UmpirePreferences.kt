package io.github.raghavsatyadev.library.support.preferences

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Primary cricket format chosen during onboarding; drives default match presets. */
@Serializable
enum class CricketFormatStyle(
  val id: String,
  val displayName: String,
  val shortLabel: String,
  val defaultOvers: Int,
  val defaultLocation: String,
) {
  GULLY_BOX(
    id = "gully",
    displayName = "Quick Gully / Box Cricket",
    shortLabel = "Gully / Box",
    defaultOvers = 6,
    defaultLocation = "Local Ground",
  ),
  CLUB_WEEKEND(
    id = "club",
    displayName = "Club / Weekend Leather-Ball",
    shortLabel = "Club Match",
    defaultOvers = 20,
    defaultLocation = "Club Turf",
  ),
  TOURNAMENT_SERIES(
    id = "tournament",
    displayName = "Tournament / Multi-Match Series",
    shortLabel = "Tournament",
    defaultOvers = 20,
    defaultLocation = "Tournament Pitch",
  );

  companion object {
    fun fromId(id: String?): CricketFormatStyle = entries.firstOrNull { it.id == id } ?: GULLY_BOX
  }
}

/** Rule preset for wide and no-ball deliveries configured during onboarding or Settings. */
@Serializable
enum class ExtrasRule(val id: String, val label: String, val summary: String) {
  REBALL_PLUS_ONE(
    id = "reball_plus_one",
    label = "Re-ball + 1 run",
    summary = "Standard cricket: +1 bonus run and delivery is re-bowled",
  ),
  REBALL_ONLY(
    id = "reball_only",
    label = "Re-ball only",
    summary = "Box/gully variant: delivery is re-bowled with 0 bonus runs",
  ),
  RUN_ONLY_NO_REBALL(
    id = "run_only",
    label = "+1 run, no re-ball",
    summary = "Fast time-boxed games: +1 run and counts as a legal ball",
  );

  fun next(): ExtrasRule = entries[(ordinal + 1) % entries.size]

  companion object {
    fun fromId(id: String?): ExtrasRule = entries.firstOrNull { it.id == id } ?: REBALL_PLUS_ONE
  }
}

/** Persisted umpire preferences and onboarding completion state. */
@Immutable
@Serializable
data class UmpirePreset(
  val onboardingCompleted: Boolean = false,
  val cricketStyle: CricketFormatStyle = CricketFormatStyle.GULLY_BOX,
  val defaultOvers: Int = 6,
  val ballsPerOver: Int = 6,
  val extrasRule: ExtrasRule = ExtrasRule.REBALL_PLUS_ONE,
  val hapticFeedbackEnabled: Boolean = true,
  val keepScreenOnEnabled: Boolean = true,
  val defaultLocation: String = "Local Ground",
) {
  fun summaryLine(): String = "${cricketStyle.shortLabel} • $defaultOvers ov • ${extrasRule.label}"
}

/** Platform key-value persistence for [UmpirePreset]. */
interface UmpirePreferencesStore {
  fun load(): UmpirePreset

  fun save(preset: UmpirePreset)
}

/** Reactive holder provided via [LocalUmpirePreset] inside `AppRoot`. */
@Stable
class UmpirePresetController internal constructor(initial: UmpirePreset) {
  var preset: UmpirePreset by mutableStateOf(initial)
    private set

  fun update(transform: (UmpirePreset) -> UmpirePreset) {
    preset = transform(preset)
  }

  fun replace(newPreset: UmpirePreset) {
    preset = newPreset
  }

  fun resetOnboarding() {
    preset = preset.copy(onboardingCompleted = false)
  }
}

/** Active [UmpirePresetController], or `null` outside `AppRoot` (such as standalone previews). */
@Suppress("CompositionLocalAllowlist")
val LocalUmpirePreset = staticCompositionLocalOf<UmpirePresetController?> { null }

internal const val UMPIRE_PRESET_KEY = "umpire_preset_v1"

internal val umpirePrefsJson = Json {
  ignoreUnknownKeys = true
  encodeDefaults = true
}

@Composable internal expect fun rememberUmpirePreferencesStore(): UmpirePreferencesStore

/** Keeps the device screen awake while scoring a match when [enabled] is true. */
@Composable expect fun KeepScreenOnEffect(enabled: Boolean)
