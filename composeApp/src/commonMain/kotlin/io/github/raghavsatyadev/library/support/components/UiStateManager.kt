package io.github.raghavsatyadev.library.support.components

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class UiStateManager {
  private val activeLoaders = MutableStateFlow(0)
  private val _isLoading = MutableStateFlow(false)
  val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

  private val _errorMessage = MutableStateFlow<String?>(null)
  val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

  fun showLoader() {
    activeLoaders.update { it + 1 }
    _isLoading.value = true
  }

  fun hideLoader() {
    var remaining = 0
    activeLoaders.update { current ->
      remaining = (current - 1).coerceAtLeast(0)
      remaining
    }
    _isLoading.value = remaining > 0
  }

  fun showError(message: String) {
    _errorMessage.value = message
  }

  fun clearError() {
    _errorMessage.value = null
  }
}
