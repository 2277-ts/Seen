package com.seen.app.ui.screens.workdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seen.app.data.api.RetrofitClient
import com.seen.app.data.model.CommentResponse
import com.seen.app.data.model.WorkResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class WorkDetailUiState {
    data object Loading : WorkDetailUiState()
    data class Success(
        val work: WorkResponse,
        val isLiked: Boolean = false,
        val isFavorited: Boolean = false,
        val comments: List<CommentResponse> = emptyList(),
        val commentText: String = "",
        val isSubmittingComment: Boolean = false
    ) : WorkDetailUiState()
    data class Error(val message: String) : WorkDetailUiState()
}

class WorkDetailViewModel : ViewModel() {

    private val _state = MutableStateFlow<WorkDetailUiState>(WorkDetailUiState.Loading)
    val state: StateFlow<WorkDetailUiState> = _state.asStateFlow()

    private val api = RetrofitClient.getApiService()

    fun load(workId: Int) {
        viewModelScope.launch {
            _state.value = WorkDetailUiState.Loading
            try {
                val work = api.getWorkDetail(workId)
                var isLiked = false
                var isFavorited = false
                var comments = emptyList<CommentResponse>()

                try {
                    isLiked = api.getLikeStatus(workId).isLiked
                } catch (_: Exception) { }
                try {
                    isFavorited = api.getFavoriteStatus(workId).isFavorited
                } catch (_: Exception) { }
                try {
                    comments = api.getComments(workId).comments
                } catch (_: Exception) { }

                _state.value = WorkDetailUiState.Success(
                    work = work,
                    isLiked = isLiked,
                    isFavorited = isFavorited,
                    comments = comments
                )
            } catch (e: Exception) {
                _state.value = WorkDetailUiState.Error(e.message ?: "加载失败")
            }
        }
    }

    fun toggleLike(workId: Int) {
        viewModelScope.launch {
            try {
                val res = api.toggleLike(workId)
                val s = _state.value
                if (s is WorkDetailUiState.Success) {
                    _state.value = s.copy(
                        isLiked = res.isLiked,
                        work = s.work.copy(likeCount = res.likeCount)
                    )
                }
            } catch (_: Exception) { }
        }
    }

    fun toggleFavorite(workId: Int) {
        viewModelScope.launch {
            try {
                val res = api.toggleFavorite(workId)
                val s = _state.value
                if (s is WorkDetailUiState.Success) {
                    _state.value = s.copy(
                        isFavorited = res.isFavorited,
                        work = s.work.copy(favoriteCount = res.favoriteCount)
                    )
                }
            } catch (_: Exception) { }
        }
    }

    fun setCommentText(text: String) {
        val s = _state.value
        if (s is WorkDetailUiState.Success) {
            _state.value = s.copy(commentText = text)
        }
    }

    fun submitComment(workId: Int) {
        val s = _state.value
        if (s !is WorkDetailUiState.Success || s.commentText.isBlank()) return

        viewModelScope.launch {
            _state.value = s.copy(isSubmittingComment = true)
            try {
                val comment = api.addComment(workId, com.seen.app.data.model.CreateCommentRequest(s.commentText))
                val updatedComments = s.comments + comment
                _state.value = s.copy(
                    comments = updatedComments,
                    commentText = "",
                    isSubmittingComment = false,
                    work = s.work.copy(commentCount = s.work.commentCount + 1)
                )
            } catch (_: Exception) {
                _state.value = s.copy(isSubmittingComment = false)
            }
        }
    }

    fun deleteComment(workId: Int, commentId: Int) {
        viewModelScope.launch {
            try {
                api.deleteComment(commentId)
                val s = _state.value
                if (s is WorkDetailUiState.Success) {
                    _state.value = s.copy(
                        comments = s.comments.filter { it.id != commentId },
                        work = s.work.copy(commentCount = s.work.commentCount - 1)
                    )
                }
            } catch (_: Exception) { }
        }
    }
}
