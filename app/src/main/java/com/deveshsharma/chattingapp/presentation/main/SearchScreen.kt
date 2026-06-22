package com.deveshsharma.chattingapp.presentation.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.deveshsharma.chattingapp.data.remote.SearchContactResult

@Composable
fun SearchScreen(
    onContactSelected: (String, String, String) -> Unit,
    viewModel: SearchViewModel = hiltViewModel()
) {
    var query by remember { mutableStateOf("") }
    val searchResult by viewModel.searchResult.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Search Users",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                label = { Text("Username or email") },
                modifier = Modifier.weight(1f),
                singleLine = true
            )
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = { viewModel.searchContacts(query) },
                contentPadding = PaddingValues(12.dp)
            ) {
                Icon(Icons.Default.Search, contentDescription = "Search")
            }
        }
        
        Spacer(modifier = Modifier.height(24.dp))
        
        searchResult?.let { result ->
            SearchResultItem(
                result = result,
                onAction = { action ->
                    when (action) {
                        "send" -> viewModel.sendContactRequest(result.user.email)
                        "accept" -> viewModel.acceptRequest(result.user.email)
                        "reject" -> viewModel.rejectRequest(result.user.email)
                        "chat" -> onContactSelected(result.contactId ?: "", result.user.username, result.user.email)
                    }
                }
            )
        } ?: run {
            if (query.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No user found")
                }
            }
        }
    }
}

@Composable
fun SearchResultItem(
    result: SearchContactResult,
    onAction: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(
                    imageVector = Icons.Default.Person,
                    contentDescription = null,
                    modifier = Modifier.padding(8.dp)
                )
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(text = result.user.username, style = MaterialTheme.typography.titleMedium)
                Text(text = result.user.email, style = MaterialTheme.typography.bodySmall)
                Text(
                    text = "Status: ${result.relationship.capitalize()}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            when (result.relationship) {
                "none" -> {
                    Button(onClick = { onAction("send") }) {
                        Text("Add")
                    }
                }
                "sent" -> {
                    Button(onClick = { }, enabled = false) {
                        Text("Sent")
                    }
                }
                "received" -> {
                    Row {
                        IconButton(onClick = { onAction("reject") }) {
                            Icon(Icons.Default.Close, contentDescription = "Reject", tint = MaterialTheme.colorScheme.error)
                        }
                        IconButton(onClick = { onAction("accept") }) {
                            Icon(Icons.Default.Check, contentDescription = "Accept", tint = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
                "accepted" -> {
                    Button(onClick = { onAction("chat") }) {
                        Text("Chat")
                    }
                }
                "blocked" -> {
                    Text("Blocked", color = MaterialTheme.colorScheme.error)
                }
                else -> {
                    Button(onClick = { onAction("send") }) {
                        Text("Add")
                    }
                }
            }
        }
    }
}
