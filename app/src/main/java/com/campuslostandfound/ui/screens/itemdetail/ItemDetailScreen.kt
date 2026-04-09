package com.campuslostandfound.ui.screens.itemdetail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.campuslostandfound.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ItemDetailScreen(
    itemId: String,
    onBack: () -> Unit,
    onContact: (itemId: String, itemTitle: String, ownerEmail: String) -> Unit,
    viewModel: ItemDetailViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val item      by viewModel.item.collectAsState()
    val poster    by viewModel.poster.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val currentUser by authViewModel.currentUser.collectAsState()

    LaunchedEffect(itemId) { viewModel.load(itemId) }

    val isMyPost  = currentUser?.id != null && currentUser?.id == item?.userId
    val isClosed  = item?.status == "Claimed" || item?.status == "Returned"
    val closeLabel = if (item?.type == "Lost") "Mark as Claimed" else "Mark as Returned"
    val closeStatus = if (item?.type == "Lost") "Claimed" else "Returned"

    var showConfirm by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(item?.title ?: "Item Detail") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        if (isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (item == null) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Item not found.")
            }
        } else {
            val i = item!!
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
            ) {
                if (i.images?.isNotEmpty() == true) {
                    AsyncImage(
                        model = i.images.firstOrNull() ?: "",
                        contentDescription = i.title ?: "",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(260.dp)
                    )
                }

                Column(Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()) {
                        Text(i.title ?: "", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                        SuggestionChip(onClick = {}, label = { Text(i.status ?: "") })
                    }

                    Text(i.description ?: "", style = MaterialTheme.typography.bodyLarge)

                    HorizontalDivider()

                    InfoRow(Icons.Default.LocationOn, "Location", i.location ?: "")
                    InfoRow(Icons.Default.CalendarToday, "Date", i.date ?: "")
                    InfoRow(Icons.Default.Category, "Category", i.category ?: "")
                    InfoRow(Icons.Default.Person, "Reported By", poster?.email ?: i.userId ?: "")

                    HorizontalDivider()

                    // Action buttons
                    if (!isMyPost && !isClosed) {
                        Button(
                            onClick = { onContact(i.id, i.title ?: "", poster?.email ?: "") },
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Default.Mail, null)
                            Spacer(Modifier.width(8.dp))
                            Text("Contact Student")
                        }
                    }

                    if (!isMyPost && isClosed) {
                        OutlinedCard(Modifier.fillMaxWidth()) {
                            Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.CheckCircle, null, tint = MaterialTheme.colorScheme.outline)
                                Spacer(Modifier.width(8.dp))
                                Text("This item has been ${i.status?.lowercase() ?: ""}",
                                    color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }

                    if (isMyPost && !isClosed) {
                        Button(
                            onClick = { showConfirm = true },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                            modifier = Modifier.fillMaxWidth().height(50.dp)
                        ) {
                            Icon(Icons.Default.CheckCircle, null)
                            Spacer(Modifier.width(8.dp))
                            Text(closeLabel)
                        }
                    }
                }
            }
        }
    }

    if (showConfirm) {
        AlertDialog(
            onDismissRequest = { showConfirm = false },
            title = { Text(closeLabel) },
            text  = { Text("Are you sure you want to $closeLabel?") },
            confirmButton = {
                TextButton(onClick = {
                    showConfirm = false
                    viewModel.markStatus(closeStatus) {}
                }) { Text("Confirm") }
            },
            dismissButton = {
                TextButton(onClick = { showConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun InfoRow(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, value: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(20.dp))
        Spacer(Modifier.width(8.dp))
        Column {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
