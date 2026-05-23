package com.example.lawguard.ui.screens.qa

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lawguard.data.api.hunyuan.HunyuanContentItem
import com.example.lawguard.data.api.hunyuan.HunyuanMessage
import com.example.lawguard.domain.repository.LegalQaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LegalQAUiState(
    val messages: List<Message> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val sessionId: String? = null
)

@HiltViewModel
class LegalQAViewModel @Inject constructor(
    private val legalQaRepository: LegalQaRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LegalQAUiState())
    val uiState: StateFlow<LegalQAUiState> = _uiState.asStateFlow()

    // 内部维护对话历史（HunyuanMessage 格式）
    private val conversationHistory = mutableListOf<HunyuanMessage>()

    fun initializeWithWelcomeMessage(welcomeMessage: String) {
        _uiState.update {
            it.copy(
                messages = listOf(Message(content = welcomeMessage, isUser = false))
            )
        }
    }

    fun sendMessage(query: String) {
        if (query.isBlank()) return

        // Add user message
        _uiState.update { state ->
            state.copy(
                messages = state.messages + Message(content = query, isUser = true)
            )
        }

        // Add typing indicator
        val typingMessage = Message(content = "🤔 正在思考中...", isUser = false)
        _uiState.update { state ->
            state.copy(messages = state.messages + typingMessage, isLoading = true)
        }

        viewModelScope.launch {
            try {
                // 调用前获取当前历史（不包含当前用户消息，让 Repository 处理）
                val currentHistory = conversationHistory.toList()

                legalQaRepository.sendMessage(
                    query = query,
                    historyMessages = currentHistory
                ).onSuccess { (answer, assistantMsg) ->
                    // 将用户消息和助手消息都加入历史
                    conversationHistory.add(HunyuanMessage(role = "user", content = listOf(HunyuanContentItem(text = query))))
                    conversationHistory.add(assistantMsg)

                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages.filter { it.id != typingMessage.id } +
                                    Message(content = answer, isUser = false),
                            isLoading = false,
                            error = null
                        )
                    }
                }.onFailure { exception ->
                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages.filter { it.id != typingMessage.id } +
                                    Message(
                                        content = "抱歉，发生了错误：${exception.message}",
                                        isUser = false
                                    ),
                            isLoading = false,
                            error = exception.message
                        )
                    }
                }
            } catch (e: Exception) {
                // 捕获 viewModelScope.launch 中未被 Result 包裹的异常
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages.filter { it.id != typingMessage.id } +
                                Message(
                                    content = "抱歉，发生了错误：${e.message}",
                                    isUser = false
                                ),
                        isLoading = false,
                        error = e.message
                    )
                }
            }
        }
    }
}
