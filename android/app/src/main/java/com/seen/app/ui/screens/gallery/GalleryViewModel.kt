package com.seen.app.ui.screens.gallery

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seen.app.data.api.RetrofitClient
import com.seen.app.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GalleryUiState {
    data object Loading : GalleryUiState()
    data class Success(
        val user: UserResponse,
        val sections: List<SectionResponse> = emptyList(),
        val works: List<WorkResponse> = emptyList(),
        val selectedSectionId: Int? = null
    ) : GalleryUiState()
    data class Error(val message: String) : GalleryUiState()
}

class GalleryViewModel : ViewModel() {

    private val _state = MutableStateFlow<GalleryUiState>(GalleryUiState.Loading)
    val state: StateFlow<GalleryUiState> = _state.asStateFlow()

    private val api = RetrofitClient.getApiService()

    fun load(userId: Int, sectionId: Int? = null) {
        viewModelScope.launch {
            _state.value = GalleryUiState.Loading
            try {
                val gallery = api.getGallery(userId, sectionId)
                _state.value = GalleryUiState.Success(
                    user = gallery.user,
                    sections = gallery.sections,
                    works = gallery.works,
                    selectedSectionId = sectionId
                )
            } catch (e: Exception) {
                _state.value = GalleryUiState.Error(e.message ?: "加载失败")
            }
        }
    }

    fun filterBySection(userId: Int, sectionId: Int?) {
        _state.value = GalleryUiState.Loading
        load(userId, sectionId)
    }
}
