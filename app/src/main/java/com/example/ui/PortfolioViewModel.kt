package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class PortfolioViewModel(application: Application) : AndroidViewModel(application) {

  private val _uiState = MutableStateFlow<PortfolioUiState>(PortfolioUiState.Loading)
  val uiState: StateFlow<PortfolioUiState> = _uiState.asStateFlow()

  init {
    loadWebsiteAsset()
  }

  fun loadWebsiteAsset() {
    _uiState.value = PortfolioUiState.Loading
    viewModelScope.launch {
      val result =
        withContext(Dispatchers.IO) {
          runCatching {
            getApplication<Application>().assets.open("index.html").bufferedReader().use {
              it.readText()
            }
          }
        }
      _uiState.value =
        result.fold(
          onSuccess = { html -> PortfolioUiState.Ready(htmlSource = html) },
          onFailure = { err ->
            PortfolioUiState.Error(err.localizedMessage ?: "Unable to load index.html asset")
          },
        )
    }
  }

  fun selectTab(tab: PortfolioTab) {
    _uiState.update { state ->
      if (state is PortfolioUiState.Ready) state.copy(selectedTab = tab) else state
    }
  }

  fun toggleViewportMode() {
    _uiState.update { state ->
      if (state is PortfolioUiState.Ready) {
        val next =
          if (state.viewportMode == ViewportMode.MOBILE) {
            ViewportMode.DESKTOP
          } else {
            ViewportMode.MOBILE
          }
        state.copy(viewportMode = next)
      } else {
        state
      }
    }
  }

  fun dismissDeployHint() {
    _uiState.update { state ->
      if (state is PortfolioUiState.Ready) state.copy(showDeployHint = false) else state
    }
  }
}
