package com.deveshsharma.chattingapp.presentation.chat

import android.util.Log
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.deveshsharma.chattingapp.domain.model.ChatMessage
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

sealed class ChatItem {
    data class Message(val message: ChatMessage) : ChatItem()
    data class DateHeader(val date: String) : ChatItem()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    username: String,
    email: String,
    viewModel: ChatViewModel
) {
    var messageText by remember { mutableStateOf("") }
    val messages by viewModel.messages.collectAsState()

    val chatItems = remember(messages) {
        val items = mutableListOf<ChatItem>()
        var lastDate: String? = null
        messages.sortedBy { it.createdAt }.forEach { message ->
            val date = formatMessageDate(message.createdAt)
            if (date != lastDate) {
                items.add(ChatItem.DateHeader(date))
                lastDate = date
            }
            items.add(ChatItem.Message(message))
        }
        items
    }

    LaunchedEffect(email) {
        viewModel.loadMessages(email)
        Log.d("INFO", messages.toString())
    }

    Scaffold(
        topBar = {
            TopAppBar(title = { Text(username) })
        },
        bottomBar = {
            Surface(tonalElevation = 3.dp) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .imePadding()
                        .navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = messageText,
                        onValueChange = { messageText = it },
                        modifier = Modifier.weight(1f),
                        placeholder = { Text("Type a message...") },
                        maxLines = 4
                    )
                    IconButton(onClick = {
                        if (messageText.isNotBlank()) {
                            viewModel.sendMessage(email, messageText)
                            messageText = ""
                        }
                    }) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 8.dp),
            reverseLayout = true
        ) {
            items(chatItems.reversed()) { item ->
                when (item) {
                    is ChatItem.DateHeader -> {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.extraSmall
                            ) {
                                Text(
                                    text = item.date,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                            }
                        }
                    }
                    is ChatItem.Message -> {
                        val message = item.message
                        val isFromMe = message.senderEmail != email
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp),
                            horizontalAlignment = if (isFromMe) Alignment.End else Alignment.Start
                        ) {
                            Surface(
                                color = if (isFromMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.secondaryContainer,
                                shape = MaterialTheme.shapes.medium,
                            ) {
                                Column(modifier = Modifier.padding(8.dp)) {
                                    Text(
                                        text = message.content,
                                        style = MaterialTheme.typography.bodyLarge
                                    )
                                    Text(
                                        text = formatMessageTime(message.createdAt),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.outline,
                                        modifier = Modifier.align(Alignment.End)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun formatMessageDate(dateString: String): String {
    return try {
        val instant = Instant.parse(dateString)
        val zoneId = ZoneId.systemDefault()
        val dateTime = instant.atZone(zoneId).toLocalDate()
        val today = LocalDate.now(zoneId)
        val yesterday = today.minusDays(1)

        when (dateTime) {
            today -> "Today"
            yesterday -> "Yesterday"
            else -> {
                val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy")
                dateTime.format(formatter)
            }
        }
    } catch (e: Exception) {
        dateString
    }
}

private fun formatMessageTime(dateString: String): String {
    return try {
        val instant = Instant.parse(dateString)
        val zoneId = ZoneId.systemDefault()
        val formatter = DateTimeFormatter.ofPattern("hh:mm a")
        instant.atZone(zoneId).format(formatter)
    } catch (e: Exception) {
        dateString
    }
}
