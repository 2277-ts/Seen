package com.seen.app.ui.screens.login

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.seen.app.SeenApp
import com.seen.app.data.api.RetrofitClient
import com.seen.app.data.model.AuthRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class LoginUiState(
    val isLoading: Boolean = false,
    val isLoginMode: Boolean = true,
    val username: String = "",
    val password: String = "",
    val error: String? = null,
    val isSuccess: Boolean = false
)

class LoginViewModel(application: Application) : AndroidViewModel(application) {

    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    private val api = RetrofitClient.getApiService()
    private val tokenManager = (application as SeenApp).tokenManager

    fun toggleMode() {
        _state.value = _state.value.copy(isLoginMode = !_state.value.isLoginMode, error = null)
    }

    fun setUsername(value: String) {
        _state.value = _state.value.copy(username = value, error = null)
    }

    fun setPassword(value: String) {
        _state.value = _state.value.copy(password = value, error = null)
    }

    fun submit() {
        val s = _state.value
        if (s.username.isBlank() || s.password.isBlank()) {
            _state.value = s.copy(error = "用户名和密码不能为空")
            return
        }
        if (s.password.length < 6) {
            _state.value = s.copy(error = "密码至少6位")
            return
        }

        viewModelScope.launch {
            _state.value = s.copy(isLoading = true, error = null)
            try {
                val request = AuthRequest(s.username.trim(), s.password)
                val response = if (s.isLoginMode) {
                    api.login(request)
                } else {
                    api.register(request)
                }
                // 保存 token 和用户信息
                tokenManager.saveToken(response.accessToken)
                tokenManager.saveUserInfo(response.username, response.userId)
                // 重建 Retrofit（带上新 token）
                RetrofitClient.rebuild()
                _state.value = _state.value.copy(isLoading = false, isSuccess = true)
            } catch (e: Exception) {
                val msg = parseError(e)
                _state.value = _state.value.copy(isLoading = false, error = msg)
            }
        }
    }

    private fun parseError(e: Exception): String {
        val msg = e.message ?: "网络错误"
        return when {
            msg.contains("401") || msg.contains("Unauthorized") -> "用户名或密码错误"
            msg.contains("400") -> "请求参数错误"
            msg.contains("timeout") || msg.contains("Unable") -> "网络连接失败，请检查后端是否启动"
            else -> msg
        }
    }
}
