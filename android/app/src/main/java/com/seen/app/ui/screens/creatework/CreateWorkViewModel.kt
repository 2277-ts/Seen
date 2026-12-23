package com.seen.app.ui.screens.creatework

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.seen.app.data.api.RetrofitClient
import com.seen.app.data.model.CreateWorkRequest
import com.seen.app.data.model.SectionResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody

data class CreateWorkUiState(
    val isLoading: Boolean = false,
    val workType: String = "image",
    val title: String = "",
    val description: String = "",
    val content: String = "",
    val selectedImageUri: Uri? = null,
    val selectedSectionId: Int? = null,
    val sections: List<SectionResponse> = emptyList(),
    val error: String? = null,
    val isSuccess: Boolean = false
)

class CreateWorkViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(CreateWorkUiState())
    val state: StateFlow<CreateWorkUiState> = _state.asStateFlow()

    private val api = RetrofitClient.getApiService()
    private val app = application

    init {
        loadSections()
    }

    private fun loadSections() {
        viewModelScope.launch {
            try {
                val sections = api.getMySections()
                _state.value = _state.value.copy(sections = sections)
            } catch (_: Exception) { }
        }
    }

    fun setWorkType(type: String) {
        _state.value = _state.value.copy(workType = type, error = null)
    }

    fun setTitle(value: String) {
        _state.value = _state.value.copy(title = value, error = null)
    }

    fun setDescription(value: String) {
        _state.value = _state.value.copy(description = value)
    }

    fun setContent(value: String) {
        _state.value = _state.value.copy(content = value)
    }

    fun setSelectedImage(uri: Uri?) {
        _state.value = _state.value.copy(selectedImageUri = uri)
    }

    fun setSectionId(id: Int?) {
        _state.value = _state.value.copy(selectedSectionId = id)
    }

    fun publish() {
        val s = _state.value
        if (s.title.isBlank()) {
            _state.value = s.copy(error = "请输入标题")
            return
        }

        viewModelScope.launch {
            _state.value = s.copy(isLoading = true, error = null)
            try {
                var images: String? = null
                var cover: String? = null

                // 图片类型：先上传图片
                if (s.workType == "image" && s.selectedImageUri != null) {
                    val uploadResult = uploadImage(s.selectedImageUri)
                    images = uploadResult
                    cover = uploadResult
                }

                val request = CreateWorkRequest(
                    sectionId = s.selectedSectionId,
                    type = s.workType,
                    title = s.title.trim(),
                    description = s.description.takeIf { it.isNotBlank() },
                    content = s.content.takeIf { it.isNotBlank() },
                    images = images,
                    cover = cover
                )
                api.createWork(request)
                _state.value = _state.value.copy(isLoading = false, isSuccess = true)
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "发布失败"
                )
            }
        }
    }

    private suspend fun uploadImage(uri: Uri): String {
        val contentResolver = app.contentResolver

        // 获取 MIME 类型和扩展名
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
        val part = MultipartBody.Part.createFormData("file", "upload$extension", requestBody)

        val response = api.uploadImage(part)
        return response.url
    }
}
