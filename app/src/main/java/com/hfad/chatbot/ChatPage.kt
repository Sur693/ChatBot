package com.hfad.chatbot

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.rememberAsyncImagePainter

@Composable
fun ChatPage(
    modifier: Modifier = Modifier,
    viewModel: ChatViewModel
) {

    Column(modifier = modifier.fillMaxSize()) {
        AppHeader()

        MessageList(
            modifier = Modifier.weight(1f),
            messageList = viewModel.messages,
        )
        MessageInput(
            onMessageSend = {
                viewModel.sendMessage(it)
            }
        )
    }
}

@Composable
fun AppHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.primary)
    ) {
        Text(
            modifier = Modifier.padding(16.dp),
            text = "ChatBot",
            color = Color.White,
            fontSize = 22.sp
        )
    }
}

@Composable
fun MessageBubble(msg: ChatMessage) {
    val isUser = msg.role == "user"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        MessageAvatar(isUser = isUser)  // Отображаем аватар

        Spacer(modifier = Modifier.width(8.dp))  // Отступ между аватаром и сообщением

        MessageContent(isUser = isUser, messageContent = msg.content)  // Отображаем текст сообщения
    }
}

@Composable
fun MessageAvatar(isUser: Boolean) {
    if (!isUser) {
        Image(
            painter = painterResource(id = R.drawable.bot_avatar),
            contentDescription = "Bot Avatar",
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape),
            contentScale = ContentScale.Crop
        )
    }
}

@Composable
fun MessageContent(isUser: Boolean, messageContent: String) {
    Surface(
        color = if (isUser) MaterialTheme.colorScheme.primary else Color.Gray,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.widthIn(max = 300.dp)
    ) {
        Text(
                text = messageContent,
                modifier = Modifier.padding(12.dp),
                color = Color.White
        )
    }
}

@Composable
fun MessageList(modifier: Modifier = Modifier, messageList: List<ChatMessage>) {
    if (messageList.isEmpty()) {
        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.bot_avatar),
                contentDescription = "No messages",
                modifier = Modifier
                    .size(200.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Fit
            )
            Text(text = "Ask me anything", fontSize = 22.sp)
        }
    } else {
        val listState = rememberLazyListState()
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.Bottom
        ) {
            items(messageList) { msg ->
                MessageBubble(msg)
            }
        }
        LaunchedEffect(messageList.size) {
            listState.animateScrollToItem(0)
        }
    }
}

@Composable
fun MessageInput(
    onMessageSend: (String) -> Unit
) {
    var message by remember { mutableStateOf("") }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Текстовое поле
        OutlinedTextField(
            modifier = Modifier
                .weight(1f)
                .padding(start = 4.dp),
            value = message,
            onValueChange = { message = it },
            placeholder = { Text("Введите сообщение") }
        )

        // Кнопка отправки
        IconButton(
            onClick = {
                if (message.isNotBlank()) {
                    onMessageSend(message)
                    message = ""
                }
            }
        ) {
            Icon(imageVector = Icons.AutoMirrored.Filled.Send, contentDescription = "Отправить")
        }
    }
}