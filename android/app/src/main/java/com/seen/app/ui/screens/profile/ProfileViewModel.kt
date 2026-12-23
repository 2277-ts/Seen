package com.seen.app.ui.screens.profile

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.seen.app.data.api.RetrofitClient
import com.seen.app.data.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

sealed class ProfileUiState {
    data object Loading : ProfileUiState()
    data class Success(
        val user: UserResponse,
        val works: List<WorkResponse> = emptyList(),
        val favorites: List<WorkResponse> = emptyList(),
        val sections: List<SectionResponse> = emptyList(),
        val showMyWorks: Boolean = true,
        val editing: Boolean = false,
        val editBio: String = "",
        val showSectionDialog: Boolean = false,
        val newSectionName: String = "",
        val isDeleting: Int? = null,
        // 分页
        val worksPage: Int = 1,
        val worksTotal: Int = 0,
        val hasMoreWorks: Boolean = false,
        val isLoadingMore: Boolean = false,
        val favoritesPage: Int = 1,
        val favoritesTotal: Int = 0,
        val hasMoreFavorites: Boolean = false,
        // 头像上传
        val isUploadingAvatar: Boolean = false
    ) : ProfileUiState()
    data class Error(val message: String) : ProfileUiState()
}

class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    private val api = RetrofitClient.getApiService()
    private val app = application

    init {
        loadProfile()
    }

    fun loadProfile() {
        viewModelScope.launch {
            _state.value = ProfileUiState.Loading
            try {
                val user = api.getMyProfile()
                val worksRes = api.getMyWorks(page = 1, pageSize = 20)
                val sections = api.getMySections()
                _state.value = ProfileUiState.Success(
                    user = user,
                    works = worksRes.works,
                    sections = sections,
                    worksTotal = worksRes.total,
                    hasMoreWorks = worksRes.works.size < worksRes.total
                )
            } catch (e: Exception) {
                _state.value = ProfileUiState.Error(e.message ?: "加载失败")
            }
        }
    }

    fun loadMoreWorks() {
        val s = _state.value as? ProfileUiState.Success ?: return
        if (s.isLoadingMore || !s.hasMoreWorks) return

        viewModelScope.launch {
            val nextPage = s.worksPage + 1
            _state.value = s.copy(isLoadingMore = true)
            try {
                val res = api.getMyWorks(page = nextPage, pageSize = 20)
                _state.value = _state.value.let { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(
                            works = state.works + res.works,
                            worksPage = nextPage,
                            worksTotal = res.total,
                            hasMoreWorks = state.works.size + res.works.size < res.total,
                            isLoadingMore = false
                        )
                    } else state
                }
            } catch (_: Exception) {
                _state.value = s.copy(isLoadingMore = false)
            }
        }
    }

    fun toggleShowMyWorks() {
        val s = _state.value
        if (s is ProfileUiState.Success) {
            _state.value = s.copy(showMyWorks = !s.showMyWorks)
            if (!s.showMyWorks && s.favorites.isEmpty()) {
                loadFavorites()
            }
        }
    }

    private fun loadFavorites() {
        viewModelScope.launch {
            try {
                val res = api.getMyFavorites(page = 1, pageSize = 50)
                val s = _state.value
                if (s is ProfileUiState.Success) {
                    _state.value = s.copy(
                        favorites = res.items,
                        favoritesPage = 1,
                        favoritesTotal = res.total,
                        hasMoreFavorites = res.items.size < res.total
                    )
                }
            } catch (_: Exception) { }
        }
    }

    fun loadMoreFavorites() {
        val s = _state.value as? ProfileUiState.Success ?: return
        if (s.isLoadingMore || !s.hasMoreFavorites) return

        viewModelScope.launch {
            val nextPage = s.favoritesPage + 1
            _state.value = s.copy(isLoadingMore = true)
            try {
                val res = api.getMyFavorites(page = nextPage, pageSize = 50)
                _state.value = _state.value.let { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(
                            favorites = state.favorites + res.items,
                            favoritesPage = nextPage,
                            favoritesTotal = res.total,
                            hasMoreFavorites = state.favorites.size + res.items.size < res.total,
                            isLoadingMore = false
                        )
                    } else state
                }
            } catch (_: Exception) {
                _state.value = s.copy(isLoadingMore = false)
            }
        }
    }

    fun startEditing() {
        val s = _state.value
        if (s is ProfileUiState.Success) {
            _state.value = s.copy(editing = true, editBio = s.user.bio ?: "")
        }
    }

    fun setEditBio(value: String) {
        val s = _state.value
        if (s is ProfileUiState.Success) {
            _state.value = s.copy(editBio = value)
        }
    }

    fun saveProfile() {
        viewModelScope.launch {
            val s = _state.value
            if (s !is ProfileUiState.Success) return@launch
            try {
                val updated = api.updateProfile(UpdateProfileRequest(bio = s.editBio))
                _state.value = s.copy(user = updated, editing = false)
            } catch (_: Exception) { }
        }
    }

    fun cancelEditing() {
        val s = _state.value
        if (s is ProfileUiState.Success) {
            _state.value = s.copy(editing = false, editBio = s.user.bio ?: "")
        }
    }

    // ── 头像上传 ──

    fun uploadAvatar(uri: Uri) {
        val s = _state.value as? ProfileUiState.Success ?: return

        viewModelScope.launch {
            _state.value = s.copy(isUploadingAvatar = true)
            try {
                val contentResolver = app.contentResolver
                val mimeType = contentResolver.getType(uri) ?: "image/jpeg"
                val extension = when {
                    mimeType.contains("png") -> ".png"
                    mimeType.contains("gif") -> ".gif"
                    mimeType.contains("webp") -> ".webp"
                    else -> ".jpg"
                }

                val inputStream = contentResolver.openInputStream(uri)
                    ?: throw Exception("无法读取图片")
                val bytes = inputStream.use { it.readBytes() }

                val requestBody = bytes.toRequestBody(mimeType.toMediaTypeOrNull())
                val part = MultipartBody.Part.createFormData("file", "avatar$extension", requestBody)

                val uploadRes = api.uploadImage(part)
                val updated = api.updateProfile(UpdateProfileRequest(avatar = uploadRes.url))
                _state.value = _state.value.let { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(user = updated, isUploadingAvatar = false)
                    } else state
                }
            } catch (_: Exception) {
                _state.value = _state.value.let { state ->
                    if (state is ProfileUiState.Success) {
                        state.copy(isUploadingAvatar = false)
                    } else state
                }
            }
        }
    }

    // ── 作品管理 ──

    fun deleteWork(workId: Int) {
        viewModelScope.launch {
            val s = _state.value
            if (s is ProfileUiState.Success) {
                _state.value = s.copy(isDeleting = workId)
                try {
                    api.deleteWork(workId)
                    _state.value = s.copy(
                        works = s.works.filter { it.id != workId },
                        isDeleting = null
                    )
                } catch (_: Exception) {
                    _state.value = s.copy(isDeleting = null)
                }
            }
        }
    }

    // ── 分区管理 ──

    fun showSectionDialog() {
        val s = _state.value
        if (s is ProfileUiState.Success) {
            _state.value = s.copy(showSectionDialog = true, newSectionName = "")
        }
    }

    fun hideSectionDialog() {
        val s = _state.value
        if (s is ProfileUiState.Success) {
            _state.value = s.copy(showSectionDialog = false)
        }
    }

    fun setNewSectionName(value: String) {
        val s = _state.value
        if (s is ProfileUiState.Success) {
            _state.value = s.copy(newSectionName = value)
        }
    }

    fun createSection() {
        viewModelScope.launch {
            val s = _state.value
            if (s !is ProfileUiState.Success || s.newSectionName.isBlank()) return@launch
            try {
                val section = api.createSection(CreateSectionRequest(name = s.newSectionName.trim()))
                _state.value = s.copy(
                    sections = s.sections + section,
                    showSectionDialog = false,
                    newSectionName = ""
                )
            } catch (_: Exception) { }
        }
    }

    fun deleteSection(sectionId: Int) {
        viewModelScope.launch {
            val s = _state.value
            if (s !is ProfileUiState.Success) return@launch
            try {
                api.deleteSection(sectionId)
                _state.value = s.copy(sections = s.sections.filter { it.id != sectionId })
            } catch (_: Exception) { }
        }
    }
}
