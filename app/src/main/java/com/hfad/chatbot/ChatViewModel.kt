package com.hfad.chatbot

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import retrofit2.HttpException
import kotlinx.coroutines.CoroutineDispatcher

class ChatViewModel(
    private val api: OpenAIApi,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) : ViewModel() {

    val messages = mutableStateListOf<ChatMessage>()

    fun sendMessage(question: String) {
        messages.add(ChatMessage("user", question))
        messages.add(ChatMessage("assistant", "Печатает..."))

        viewModelScope.launch(dispatcher) {
            try {
                val requestMessages = listOf(
                    ChatMessage(
                        "system",
                        "Ты — полезный помощник, отвечаешь максимально коротко и ясно"
                    )
                ) + messages

                val request = ChatRequest(
                    model = "gpt-5-mini",
                    messages = requestMessages
                )

                val response = api.createChatCompletion(request)
                val answer = response.choices.firstOrNull()?.message?.content ?: "Пусто"

                messages.removeLastOrNull()
                messages.add(ChatMessage("assistant", answer))

            } catch (e: HttpException) {
                val errBody = e.response()?.errorBody()?.string()
                messages.add(ChatMessage("assistant", "HTTP ${e.code()} \n${errBody}"))
            } catch (e: java.net.SocketTimeoutException) {
                messages.add(ChatMessage("assistant", "Ошибка: Таймаут при подключении"))
            } catch (e: Exception) {
                messages.add(ChatMessage("assistant", "Ошибка: ${e.message}"))
            }
        }
    }
}




