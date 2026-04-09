package com.campuslostandfound.ui.screens.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campuslostandfound.data.model.Message
import com.campuslostandfound.data.repository.MessageRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val messageRepository: MessageRepository
) : ViewModel() {

    private val _messages = MutableStateFlow<List<Message>>(emptyList())
    val messages: StateFlow<List<Message>> = _messages.asStateFlow()

    private val _chatId = MutableStateFlow<String?>(null)
    val chatId: StateFlow<String?> = _chatId.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun initChat(
        itemId: String,
        itemTitle: String,
        currentUserEmail: String,
        ownerEmail: String
    ) {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val id = messageRepository.getOrCreateChat(itemId, itemTitle, currentUserEmail, ownerEmail)
                _chatId.value = id
                loadMessages(id)
                startRealtime(id)
            } catch (e: Exception) {
                _error.value = "Chat Error: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    private suspend fun loadMessages(chatId: String) {
        _messages.value = messageRepository.getMessages(chatId)
    }

    private fun startRealtime(chatId: String) {
        viewModelScope.launch {
            try {
                val channel = messageRepository.getChannel(chatId)
                channel.subscribe()

                messageRepository.messagesFlow(chatId).collect { action ->
                    when (action) {
                        is io.github.jan.supabase.realtime.PostgresAction.Insert -> {
                            val newMessage = Json.decodeFromJsonElement<com.campuslostandfound.data.model.Message>(action.record)
                            if (!_messages.value.any { it.id == newMessage.id }) {
                                _messages.value = _messages.value + newMessage
                            }
                        }
                        else -> {}
                    }
                }
            } catch (e: Exception) {
                _error.value = "Realtime Error: ${e.message}"
            }
        }
    }

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun sendMessage(senderId: String, text: String) {
        val chatId = _chatId.value ?: run {
            _error.value = "Chat not fully loaded yet"
            return
        }
        viewModelScope.launch {
            val result = messageRepository.sendMessage(chatId, senderId, text)
            if (result.isSuccess) {
                val sentMsg = result.getOrNull()
                if (sentMsg != null) {
                    _messages.value = _messages.value + sentMsg
                }
            } else {
                _error.value = result.exceptionOrNull()?.message ?: "Unknown error"
            }
        }
    }
}
