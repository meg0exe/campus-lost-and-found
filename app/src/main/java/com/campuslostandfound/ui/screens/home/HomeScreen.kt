package com.campuslostandfound.ui.screens.home

import androidx.compose.material3.pulltorefresh.PullToRefreshBox

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.Alignment
import androidx.compose.foundation.clickable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.background
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.hilt.navigation.compose.hiltViewModel
import com.campuslostandfound.ui.components.ItemCard
import com.campuslostandfound.ui.components.GradientButton
import com.campuslostandfound.ui.navigation.Routes
import com.campuslostandfound.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onItemClick: (String) -> Unit,
    onNavigate: (String) -> Unit,
    onLogout: () -> Unit,
    homeViewModel: HomeViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val items     by homeViewModel.items.collectAsState()
    val isLoading by homeViewModel.isLoading.collectAsState()
    val user      by authViewModel.currentUser.collectAsState()
    val displayItems by homeViewModel.filteredItems.collectAsState()

    var selectedLocation by remember { mutableStateOf("") }

    LaunchedEffect(Unit) {
        homeViewModel.fetchItems()
    }

    Scaffold(
        bottomBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(90.dp),
                contentAlignment = androidx.compose.ui.Alignment.BottomCenter
            ) {
                // Background bar
                Surface(
                    modifier = Modifier.fillMaxWidth().height(65.dp),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 16.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { }) {
                            Icon(Icons.Default.Home, null, tint = MaterialTheme.colorScheme.primary)
                            Text("Home", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onNavigate(Routes.SEARCH) }) {
                            Icon(Icons.Default.Search, null, tint = Color.Gray)
                            Text("Search", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                        Spacer(Modifier.width(60.dp)) // space for FAB
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onNavigate(Routes.MESSAGES) }) {
                            Icon(Icons.Default.Chat, null, tint = Color.Gray)
                            Text("Messages", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.clickable { onNavigate(Routes.PROFILE) }) {
                            Icon(Icons.Default.Person, null, tint = Color.Gray)
                            Text("Profile", style = MaterialTheme.typography.labelSmall, color = Color.Gray)
                        }
                    }
                }

                // Center Float button
                LargeFloatingActionButton(
                    onClick = { onNavigate(Routes.ADD_ITEM) },
                    shape = CircleShape,
                    modifier = Modifier.padding(bottom = 25.dp).size(56.dp),
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ) {
                    Icon(Icons.Default.Add, "Post item", modifier = Modifier.size(28.dp))
                }
            }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isLoading,
            onRefresh = { homeViewModel.fetchItems() },
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = padding.calculateBottomPadding())
        ) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFF7F9FC)),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFE0F7FA)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("🎒", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("Campus Lost & Found", style = MaterialTheme.typography.titleMedium)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        val currentUser by authViewModel.currentUser.collectAsState()
                        val isAdmin = currentUser?.role.equals("admin", ignoreCase = true)

                        IconButton(
                            onClick = { onNavigate(if (isAdmin) com.campuslostandfound.ui.navigation.Routes.ADMIN else com.campuslostandfound.ui.navigation.Routes.MY_POSTS) },
                            modifier = Modifier.background(Color.White, CircleShape).size(40.dp)
                        ) {
                            Icon(if (isAdmin) Icons.Default.Dashboard else Icons.Default.List, null, tint = Color.DarkGray)
                        }
                        IconButton(
                            onClick = { onNavigate(Routes.PROFILE) },
                            modifier = Modifier.background(Color.White, CircleShape).size(40.dp)
                        ) {
                            Icon(Icons.Default.AccountCircle, null, tint = Color.DarkGray)
                        }
                    }
                }
            }

            item {
                val error by homeViewModel.error.collectAsState()
                if (error != null) {
                    Text(
                        text = error!!,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)
                    )
                }
            }

            // Search Bar
            item {
                OutlinedTextField(
                    value = homeViewModel.searchQuery.collectAsState().value,
                    onValueChange = { homeViewModel.setSearchQuery(it) },
                    placeholder = { Text("Search lost or found items...") },
                    leadingIcon = { Icon(Icons.Default.Search, null, tint = Color.Gray) },
                    trailingIcon = { Icon(Icons.Default.Menu, null, tint = Color.Gray) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = Color.White,
                        unfocusedContainerColor = Color.White,
                        disabledContainerColor = Color.White,
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                    )
                )
            }

            // Location Filter Chips
            item {
                androidx.compose.foundation.lazy.LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    item { FilterChip(selected = selectedLocation == "", onClick = { selectedLocation = "" }, label = { Text("All") }) }
                    items(com.campuslostandfound.data.model.CAMPUS_LOCATIONS) { loc ->
                        FilterChip(
                            selected = selectedLocation == loc,
                            onClick = { selectedLocation = loc },
                            label = { Text(loc) }
                        )
                    }
                }
            }

            // Large Action Buttons
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GradientButton(
                        text = "Report\nLost Item",
                        gradient = com.campuslostandfound.ui.theme.LostGradient,
                        modifier = Modifier.weight(1f).height(90.dp),
                        icon = { Icon(Icons.Default.Warning, null, tint = Color.White, modifier = Modifier.size(22.dp)) },
                        onClick = { onNavigate(Routes.ADD_ITEM) }
                    )

                    GradientButton(
                        text = "Report\nFound Item",
                        gradient = com.campuslostandfound.ui.theme.FoundGradient,
                        modifier = Modifier.weight(1f).height(90.dp),
                        icon = { Icon(Icons.Default.CheckCircle, null, tint = Color.White, modifier = Modifier.size(22.dp)) },
                        onClick = { onNavigate(Routes.ADD_ITEM) }
                    )
                }
            }

            // Recent Items title
            item {
                Text(
                    "Recent Items",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            // Vertical list of items
            val filteredItems = displayItems.filter { selectedLocation.isEmpty() || it.location == selectedLocation }
            if (filteredItems.isEmpty()) {
                item {
                    Box(Modifier.fillMaxWidth().padding(40.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
                        Text("No items found.", color = MaterialTheme.colorScheme.outline)
                    }
                }
            } else {
                items(filteredItems) { item ->
                    ItemCard(item = item, onClick = { onItemClick(item.id) })
                }
            }
        }
    }
}
}
