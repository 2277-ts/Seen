package com.seen.app.ui.screens.leaderboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seen.app.data.api.RetrofitClient
import com.seen.app.data.model.RankingItemResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class LeaderboardUiState {
    data object Loading : LeaderboardUiState()
    data class Success(
        val period: String = "week", // "week" or "month"
        val items: List<RankingItemResponse> = emptyList()
    ) : LeaderboardUiState()
    data class Error(val message: String) : LeaderboardUiState()
}

class LeaderboardViewModel : ViewModel() {

    private val _state = MutableStateFlow<LeaderboardUiState>(LeaderboardUiState.Loading)
    val state: StateFlow<LeaderboardUiState> = _state.asStateFlow()

    private val api = RetrofitClient.getApiService()

    init {
        loadRanking("week")
    }

    fun loadRanking(period: String) {
        viewModelScope.launch {
            _state.value = LeaderboardUiState.Loading
            try {
                val items = api.getRanking(period = period, topN = 20)
                _state.value = LeaderboardUiState.Success(period = period, items = items)
            } catch (e: Exception) {
                _state.value = LeaderboardUiState.Error(e.message ?: "加载失败")
            }
        }
    }
}
