package com.campuslostandfound.ui.screens.admin

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.background
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.campuslostandfound.data.repository.ItemRepository
import com.campuslostandfound.data.model.Item
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AdminViewModel @Inject constructor(
    private val itemRepository: ItemRepository
) : ViewModel() {
    private val _items = MutableStateFlow<List<Item>>(emptyList())
    val items: StateFlow<List<Item>> = _items.asStateFlow()

    init { viewModelScope.launch { _items.value = itemRepository.getAllItems() } }

    fun totalCount() = _items.value.size
    fun lostCount() = _items.value.count { it.type == "Lost" }
    fun foundCount() = _items.value.count { it.type == "Found" }
    fun recoveryRate(): Float {
        val total = _items.value.size
        if (total == 0) return 0f
        val recovered = _items.value.count { it.status == "Claimed" || it.status == "Returned" }
        return (recovered.toFloat() / total) * 100
    }
    fun categoryDistribution(): Map<String, Int> {
        return _items.value.groupBy { it.category ?: "Other" }.mapValues { it.value.size }
    }

    fun delete(id: String) {
        viewModelScope.launch {
            itemRepository.deleteItem(id)
            _items.value = _items.value.filter { it.id != id }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    onBack: () -> Unit,
    viewModel: AdminViewModel = hiltViewModel()
) {
    val items by viewModel.items.collectAsState()
    var deleteTarget by remember { mutableStateOf<Item?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Admin Dashboard") },
                navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
            )
        }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Spacer(Modifier.height(8.dp))
                Text("Summary Metrics", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    MetricCard("Total", viewModel.totalCount().toString(), Modifier.weight(1f))
                    MetricCard("Lost", viewModel.lostCount().toString(), Modifier.weight(1f), color = MaterialTheme.colorScheme.error)
                    MetricCard("Found", viewModel.foundCount().toString(), Modifier.weight(1f), color = androidx.compose.ui.graphics.Color(0xFF4ECDC4))
                }
            }

            item {
                MetricCard("Recovery Rate", "${String.format("%.1f", viewModel.recoveryRate())}%", Modifier.fillMaxWidth())
            }

            item {
                Text("Category Statistics", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                ) {
                    CategoryAnalyticsChart(viewModel.categoryDistribution())
                }
            }

            item {
                Text("Reported Items", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp))
            }

            if (items.isEmpty()) {
                item { Text("No items posted yet.", color = MaterialTheme.colorScheme.outline) }
            } else {
                items(items) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                    ) {
                        ListItem(
                            colors = ListItemDefaults.colors(containerColor = androidx.compose.ui.graphics.Color.Transparent),
                            headlineContent = { Text(item.title ?: "", style = MaterialTheme.typography.titleSmall) },
                            supportingContent = { Text("${item.type ?: ""} · ${item.status ?: ""} · ${item.location ?: ""}", style = MaterialTheme.typography.bodySmall) },
                            trailingContent = {
                                IconButton(onClick = { deleteTarget = item }) {
                                    Icon(Icons.Default.Delete, "Delete", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        )
                    }
                }
            }
            item { Spacer(Modifier.height(20.dp)) }
        }
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete item?") },
            text  = { Text("\"${target.title ?: ""}\" will be permanently removed.") },
            confirmButton = {
                TextButton(onClick = { viewModel.delete(target.id); deleteTarget = null }) { Text("Delete") }
            },
            dismissButton = { TextButton(onClick = { deleteTarget = null }) { Text("Cancel") } }
        )
    }
}

@Composable
fun MetricCard(title: String, value: String, modifier: Modifier = Modifier, color: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface) {
    Card(
        modifier = modifier.height(80.dp),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
    ) {
        Column(
            Modifier.fillMaxSize().padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
        ) {
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = androidx.compose.ui.text.font.FontWeight.Bold)
            Text(title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
        }
    }
}

@Composable
fun CategoryAnalyticsChart(data: Map<String, Int>) {
    val totalCount = data.values.sum()
    if (totalCount == 0) {
        Box(Modifier.padding(16.dp)) { Text("No data available.") }
        return
    }

    val sliceColors = listOf(
        androidx.compose.ui.graphics.Color(0xFFFF6B6B),
        androidx.compose.ui.graphics.Color(0xFF4ECDC4),
        androidx.compose.ui.graphics.Color(0xFFFFD166),
        androidx.compose.ui.graphics.Color(0xFF118AB2),
        androidx.compose.ui.graphics.Color(0xFF073B4C)
    )

    Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        androidx.compose.foundation.Canvas(modifier = Modifier.size(90.dp)) {
            var currentAngle = 0f
            data.values.forEachIndexed { index, count ->
                val sweep = (count.toFloat() / totalCount) * 360f
                drawArc(
                    color = sliceColors[index % sliceColors.size],
                    startAngle = currentAngle,
                    sweepAngle = sweep,
                    useCenter = true
                )
                currentAngle += sweep
            }
        }

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            data.entries.sortedByDescending { it.value }.take(5).forEachIndexed { index, entry ->
                Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                    Box(Modifier.size(10.dp).background(sliceColors[index % sliceColors.size], androidx.compose.foundation.shape.CircleShape))
                    Spacer(Modifier.width(8.dp))
                    Text("${entry.key}: ${entry.value}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}
