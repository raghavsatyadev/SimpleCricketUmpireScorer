package io.github.raghavsatyadev.library.support.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.raghavsatyadev.library.support.components.UiStateManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.jetbrains.compose.resources.getString
import scus.composeapp.generated.resources.Res
import scus.composeapp.generated.resources.error_saved_data

abstract class CoreScreenViewModel(protected val uiStateManager: UiStateManager) : ViewModel() {
  val mainDispatcher = Dispatchers.Main
  val ioDispatcher = Dispatchers.IO
  val defaultDispatcher = Dispatchers.Default

  /**
   * Wraps any suspend block with global loader toggling – shows loader before launching, hides it
   * on completion (success or error), and surfaces non-cancellation failures without crashing.
   */
  protected fun executeWithLoader(
    onError: ((Throwable) -> Unit)? = null,
    onFinally: () -> Unit = {},
    block: suspend () -> Unit,
  ): Job = viewModelScope.launch {
    uiStateManager.showLoader()
    try {
      withContext(ioDispatcher) { block() }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Throwable) {
      if (onError != null) {
        onError(e)
      } else {
        showDataError(e)
      }
    } finally {
      uiStateManager.hideLoader()
      onFinally()
    }
  }

  /**
   * Runs a background IO operation without the full-screen loader, catching non-cancellation
   * failures so database errors never crash the app.
   */
  protected fun launchSafe(
    onError: ((Throwable) -> Unit)? = null,
    block: suspend () -> Unit,
  ): Job = viewModelScope.launch {
    try {
      withContext(ioDispatcher) { block() }
    } catch (e: CancellationException) {
      throw e
    } catch (e: Throwable) {
      if (onError != null) {
        onError(e)
      } else {
        showDataError(e)
      }
    }
  }

  /** Shows a plain message; the technical details of [error] only go to the log. */
  protected suspend fun showDataError(error: Throwable) {
    println("Saved data failed: ${error.stackTraceToString()}")
    uiStateManager.showError(getString(Res.string.error_saved_data))
  }
}
