package com.seen.app.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seen.app.data.api.RetrofitClient
import com.seen.app.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class DashboardUiState {
    data object Loading : DashboardUiState()
    data class Success(
        val stats: StatsResponse? = null,
        val trend: List<TrendItem> = emptyList(),
        val hotWorks: List<WorkResponse> = emptyList()
    ) : DashboardUiState()
    data class Error(val message: String) : DashboardUiState()
}

class DashboardViewModel : ViewModel() {

    private val _state = MutableStateFlow<DashboardUiState>(DashboardUiState.Loading)
    val state: StateFlow<DashboardUiState> = _state.asStateFlow()

    private val api = RetrofitClient.getApiService()

    init {
        loadDashboard()
    }

    fun loadDashboard() {
        viewModelScope.launch {
            _state.value = DashboardUiState.Loading
            try {
                val stats = api.getStats()
                val trend = api.getTrend(days = 7)
                val hotWorks = api.getMyHotWorks(topN = 5)
                _state.value = DashboardUiState.Success(
                    stats = stats,
                    trend = trend.trend,
                    hotWorks = hotWorks
                )
            } catch (e: Exception) {
                _state.value = DashboardUiState.Error(e.message ?: "加载失败")
            }
        }
    }
}
