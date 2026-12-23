package io.github.raghavsatyadev.library.ui.match_complete

import io.github.raghavsatyadev.library.support.components.UiStateManager
import io.github.raghavsatyadev.library.support.core.CoreScreenViewModel
import io.github.raghavsatyadev.library.support.models.db.match_record.MatchRecord
import io.github.raghavsatyadev.library.support.repository.MatchRecordRepository as MatchRecordDataUtil
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class MatchCompleteScreenViewModel(
  private val matchRecordDataUtil: MatchRecordDataUtil,
  uiStateManager: UiStateManager,
) : CoreScreenViewModel(uiStateManager) {
  private val _matchRecord = MutableStateFlow<MatchRecord?>(null)
  val matchRecord = _matchRecord.asStateFlow()

  private val _matchNotFound = MutableStateFlow(false)
  val matchNotFound = _matchNotFound.asStateFlow()

  /** Shows [record] at once, until the database copy arrives. Does nothing once one is shown. */
  fun showPreview(record: MatchRecord?) {
    if (record != null && _matchRecord.value == null && !_matchNotFound.value) {
      _matchRecord.value = record
    }
  }

  fun loadMatchRecord(matchRecordId: String) {
    launchSafe {
      val record = matchRecordDataUtil.getItem(matchRecordId)
      if (record == null) {
        _matchNotFound.value = true
        _matchRecord.value = null
      } else {
        _matchNotFound.value = false
        _matchRecord.emit(record)
      }
    }
  }
}
