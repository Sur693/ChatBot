package com.hfad.chatbot

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
class ChatViewModelFactory(
    private val api: OpenAIApi
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(ChatViewModel::class.java)) {
            return ChatViewModel(api) as T
        }
        throw IllegalArgumentException("Unknown ViewModel")
    }
}