package com.deveshsharma.chattingapp.presentation.main

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.deveshsharma.chattingapp.domain.model.Contact

@Composable
fun PendingScreen(
    viewModel: PendingViewModel = hiltViewModel()
) {
    val pendingRequests by viewModel.pendingRequests.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.loadPendingRequests()
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Pending Requests",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(16.dp)
        )

        LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            if (pendingRequests.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                        Text("No pending requests", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            } else {
                items(pendingRequests) { contact ->
                    PendingRequestItem(
                        contact = contact,
                        onAccept = { viewModel.acceptRequest(contact.email) }
                    ) {
                        viewModel.rejectRequest(contact.email)
                    }
                    HorizontalDivider()
                }
            }
        }
    }
}

@Composable
fun PendingRequestItem(
    contact: Contact,
    onAccept: () -> Unit,
    onReject: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = contact.username, style = MaterialTheme.typography.titleMedium)
            Text(text = contact.email, style = MaterialTheme.typography.bodySmall)
        }
        Row {
            IconButton(onClick = onReject) {
                Icon(Icons.Default.Close, contentDescription = "Reject", tint = MaterialTheme.colorScheme.error)
            }
            IconButton(onClick = onAccept) {
                Icon(Icons.Default.Check, contentDescription = "Accept", tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
