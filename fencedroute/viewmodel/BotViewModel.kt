package com.falahlab.fencedroute.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.falahlab.fencedroute.utils.BotRequest
import com.falahlab.fencedroute.utils.BotMessage
import com.falahlab.fencedroute.utils.BotRetrofitInstance
import kotlinx.coroutines.launch

enum class Sender {
    USER, BOT
}

data class ChatBotMessage(
    val message: String,
    val sender: Sender
)

class BotViewModel : ViewModel() {

    val messages by lazy {
        mutableStateListOf<ChatBotMessage>()
    }

    fun sendMessage(question: String) {
        messages.add(ChatBotMessage(question, Sender.USER))

        viewModelScope.launch {
            try {
                val request = BotRequest(
                    messages = messages.map {
                        BotMessage(
                            role = if (it.sender == Sender.USER) "user" else "assistant",
                            content = it.message
                        )
                    }
                )
                val response = BotRetrofitInstance.api.getChatCompletion(request)
                if (response.isSuccessful) {
                    val reply = response.body()?.choices?.firstOrNull()?.message?.content
                    if (!reply.isNullOrBlank()) {
                        messages.add(ChatBotMessage(reply, Sender.BOT))
                    }
                } else {
                    Log.e("ChatBot", "Error: ${response.code()} - ${response.message()}")
                }

            } catch (e: Exception) {
                Log.e("ChatBot", "Exception: ${e.localizedMessage}")
            }
        }
    }
}
