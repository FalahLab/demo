package com.falahlab.fencedroute.screens


import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.falahlab.fencedroute.viewmodel.BotViewModel
import com.falahlab.fencedroute.viewmodel.ChatBotMessage
import com.falahlab.fencedroute.viewmodel.Sender
import kotlinx.coroutines.launch

@Composable
fun BotPage(modifier: Modifier = Modifier, viewModel: BotViewModel) {
    val listState = rememberLazyListState() // 👈 scroll controller
    val scope = rememberCoroutineScope()

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
    ) {
        MessageInput(onMessageSend = {
            viewModel.sendMessage(it)
        })

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            state = listState // 👈 attach state to LazyColumn
        ) {
            items(viewModel.messages) { message ->
                ChatBubble(message)
            }
        }

        // 👇 scroll to bottom when a new message is added
        LaunchedEffect(viewModel.messages.size) {
            scope.launch {
                if (viewModel.messages.isNotEmpty()) {
                    listState.animateScrollToItem(viewModel.messages.lastIndex)
                }
            }
        }
    }
}

@Composable
fun MessageInput(onMessageSend: (String) -> Unit) {
    var message by remember { mutableStateOf("") }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.weight(1f).height(40.dp)
            ) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.CenterStart
                ) {
                    BasicTextField(
                        value = message,
                        onValueChange = { message = it },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        textStyle = LocalTextStyle.current.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontSize = 16.sp
                        ),
                        decorationBox = { innerTextField ->
                            if (message.isEmpty()) {
                                Text(
                                    "What Can I Help with?",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontSize = 16.sp,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            innerTextField()
                        },
                        maxLines = 7,
                        singleLine = false
                    )

                    if (message.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                val trimmed = message.trim()
                                if (trimmed.isNotEmpty()) {
                                    onMessageSend(trimmed)
                                    message = ""
                                }
                            },
                            modifier = Modifier.align(Alignment.CenterEnd)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Send,
                                contentDescription = "Send message",
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}


@Composable
fun ChatBubble(message: ChatBotMessage) {
    val isUser = message.sender == Sender.USER
    val backgroundColor = if (isUser) Color(0xFFE0E0E0) else MaterialTheme.colorScheme.background
    val textColor = if (isUser) Color.Black else MaterialTheme.colorScheme.onBackground

    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start // 👈 aligns bubbles
    ) {
        Box(
            modifier = Modifier
                .padding(
                    start = if (isUser) 70.dp else 8.dp,
                    end = if (isUser) 8.dp else 0.dp,
                    top = 8.dp
                )
                .background(color = backgroundColor, shape = RoundedCornerShape(12.dp))
                .padding(16.dp)

        )
        {
            Text(
                text = message.message,
                color = textColor,
                fontSize = 16.sp,
                textAlign = TextAlign.Start // text aligned within the bubble
            )
        }
    }
}




@Preview(showBackground = true)
@Composable
fun PreviewMessageInput() {
    MessageInput(onMessageSend = {})
}