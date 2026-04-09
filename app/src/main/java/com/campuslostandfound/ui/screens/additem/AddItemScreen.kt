package com.campuslostandfound.ui.screens.additem

import androidx.compose.ui.graphics.Color

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.campuslostandfound.data.model.CAMPUS_LOCATIONS
import com.campuslostandfound.data.model.ITEM_CATEGORIES
import com.campuslostandfound.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.layout.ExperimentalLayoutApi::class)
@Composable
fun AddItemScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    viewModel: AddItemViewModel = hiltViewModel(),
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val context     = LocalContext.current
    val user        by authViewModel.currentUser.collectAsState()
    val isSubmitting by viewModel.isSubmitting.collectAsState()
    val error       by viewModel.error.collectAsState()

    var type        by remember { mutableStateOf("Lost") }
    var title       by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var category    by remember { mutableStateOf("") }
    var location    by remember { mutableStateOf("") }
    var imageUri    by remember { mutableStateOf<Uri?>(null) }

    var showCamera  by remember { mutableStateOf(false) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            showCamera = true
        } else {
            android.widget.Toast.makeText(context, "Camera permission required to take photo", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    if (showCamera) {
        com.campuslostandfound.ui.components.CameraCapture(
            onImageCaptured = { uri ->
                imageUri = uri
                showCamera = false
            },
            onBack = { showCamera = false }
        )
    } else {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Post an Item") },
                    navigationIcon = { IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, "Back") } }
                )
            }
        ) { padding ->
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // Helper for Modern Chip
            @Composable
            fun SectionCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector? = null, content: @Composable () -> Unit) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (icon != null) {
                                Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(8.dp))
                            }
                            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        content()
                    }
                }
            }

            @OptIn(ExperimentalMaterial3Api::class)
            @Composable
            fun ModernChip(text: String, selected: Boolean, onClick: () -> Unit) {
                Surface(
                    onClick = onClick,
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.padding(bottom = 4.dp, end = 4.dp)
                ) {
                    Text(
                        text = text,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.dp)
                    )
                }
            }

            // Section 1: Item Type
            SectionCard(title = "Item Type", icon = Icons.Default.AddPhotoAlternate) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    listOf("Lost", "Found").forEach { t ->
                        val isSelected = type == t
                        val activeColor = if (t == "Lost") Color(0xFFFF6B6B) else Color(0xFF4ECDC4)
                        Surface(
                            onClick = { type = t },
                            modifier = Modifier.weight(1f).height(45.dp),
                            shape = RoundedCornerShape(12.dp),
                            color = if (isSelected) activeColor else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(t, color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = if (isSelected) androidx.compose.ui.text.font.FontWeight.Bold else androidx.compose.ui.text.font.FontWeight.Normal)
                            }
                        }
                    }
                }
            }

            // Section 2: Details
            SectionCard(title = "Details", icon = Icons.Default.Add) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Title *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description *") },
                    minLines = 3,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Section 3: Classification
            SectionCard(title = "Classification", icon = Icons.Default.ArrowBack) { // standard icons fallback
                Text("Category *", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ITEM_CATEGORIES.forEach { cat ->
                        ModernChip(text = cat, selected = category == cat, onClick = { category = cat })
                    }
                }

                Spacer(Modifier.height(4.dp))

                Text("Location *", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    CAMPUS_LOCATIONS.forEach { loc ->
                        ModernChip(text = loc, selected = location == loc, onClick = { location = loc })
                    }
                }
            }

            // Section 4: Photo
            SectionCard(title = "Photo", icon = Icons.Default.AddPhotoAlternate) {
                if (imageUri != null) {
                    AsyncImage(model = imageUri, contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(12.dp)))
                } else {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Card(
                            modifier = Modifier.weight(1f).height(80.dp).clickable {
                                val permissionCheck = androidx.core.content.ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA)
                                if (permissionCheck == android.content.pm.PackageManager.PERMISSION_GRANTED) {
                                    showCamera = true
                                } else {
                                    cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        ) {
                            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text("Take Photo", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        Card(
                            modifier = Modifier.weight(1f).height(80.dp).clickable { imagePickerLauncher.launch("image/*") },
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                        ) {
                            Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(Icons.Default.AddPhotoAlternate, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text("Gallery", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (error != null)
                Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)

            val canSubmit = title.isNotBlank() && description.isNotBlank() && category.isNotBlank() && location.isNotBlank()
            val submitGradient = if (type == "Lost") com.campuslostandfound.ui.theme.LostGradient else com.campuslostandfound.ui.theme.FoundGradient

            com.campuslostandfound.ui.components.GradientButton(
                text = "Post $type Item",
                gradient = submitGradient,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                onClick = {
                    if (canSubmit && !isSubmitting) {
                        viewModel.submit(context, type, title, description, category, location, imageUri, user?.id ?: "", onSuccess)
                    }
                }
            )
        }
    }
  } // Added closing bracket for the else { block wrap
}
