package com.seen.app.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seen.app.data.api.RetrofitClient
import com.seen.app.data.model.WorkResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class HomeUiState {
    data object Loading : HomeUiState()
    data class Success(val works: List<WorkResponse>) : HomeUiState()
    data class Error(val message: String) : HomeUiState()
}

class HomeViewModel : ViewModel() {

    private val _state = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val state: StateFlow<HomeUiState> = _state.asStateFlow()

    private val _isRefreshing = MutableStateFlow(false)
    val isRefreshing: StateFlow<Boolean> = _isRefreshing.asStateFlow()

    private val api = RetrofitClient.getApiService()

    init {
        loadHotWorks()
    }

    fun loadHotWorks() {
        viewModelScope.launch {
            _state.value = HomeUiState.Loading
            try {
                val works = api.getPublicHotWorks(topN = 12)
                _state.value = HomeUiState.Success(works)
            } catch (e: Exception) {
                _state.value = HomeUiState.Error(e.message ?: "加载失败")
            }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            try {
                val works = api.getPublicHotWorks(topN = 12)
                _state.value = HomeUiState.Success(works)
            } catch (_: Exception) { }
            _isRefreshing.value = false
        }
    }
}
