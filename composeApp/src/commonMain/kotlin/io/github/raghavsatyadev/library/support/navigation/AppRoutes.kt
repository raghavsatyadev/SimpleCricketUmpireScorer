package io.github.raghavsatyadev.library.support.navigation

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
sealed interface AppRoutes : NavKey {
  val openedFromSheet: Boolean
    get() = false

  @Serializable data object Onboarding : AppRoutes

  @Serializable data object Dashboard : AppRoutes

  @Serializable
  data class CreateMatch(
    val matchRecord: io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord? =
      null,
    override val openedFromSheet: Boolean = false,
  ) : AppRoutes

  /**
   * [preview] is the record as the list showed it, so the screen is complete on its first frame,
   * while its card is still growing into it; the database copy replaces it a moment later.
   */
  @Serializable
  data class MatchRecord(
    val matchId: String,
    val preview: io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord? =
      null,
    override val openedFromSheet: Boolean = false,
  ) : AppRoutes

  @Serializable
  data class MatchComplete(
    val matchId: String,
    val preview: io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord? =
      null,
    override val openedFromSheet: Boolean = false,
    /** True only when scoring has just ended the match, so an old result never celebrates. */
    val justCompleted: Boolean = false,
  ) : AppRoutes
}
