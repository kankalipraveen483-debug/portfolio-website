package com.example.ui

enum class PortfolioTab {
  LIVE_WEBSITE,
  HTML_SOURCE,
}

enum class ViewportMode {
  MOBILE,
  DESKTOP,
}

sealed interface PortfolioUiState {
  data object Loading : PortfolioUiState

  data class Ready(
    val htmlSource: String,
    val selectedTab: PortfolioTab = PortfolioTab.LIVE_WEBSITE,
    val viewportMode: ViewportMode = ViewportMode.MOBILE,
    val showDeployHint: Boolean = true,
  ) : PortfolioUiState

  data class Error(val message: String) : PortfolioUiState
}
