package com.campuslostandfound.ui.screens.additem

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campuslostandfound.data.model.ItemInsert
import com.campuslostandfound.data.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

@HiltViewModel
class AddItemViewModel @Inject constructor(
    private val itemRepository: ItemRepository
) : ViewModel() {

    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    fun submit(
        context: Context,
        type: String,
        title: String,
        description: String,
        category: String,
        location: String,
        imageUri: Uri?,
        userId: String,
        onSuccess: () -> Unit
    ) {
        viewModelScope.launch {
            _isSubmitting.value = true
            _error.value = null
            try {
                val imageUrl = imageUri?.let { itemRepository.uploadImage(context, it) }
                val images = if (imageUrl != null) listOf(imageUrl) else emptyList()

                val insertStatus = if (type == "Lost") "Lost" else "Found"
                val item = ItemInsert(
                    type = type,
                    title = title,
                    description = description,
                    category = category,
                    location = location,
                    date = LocalDate.now().toString(),
                    images = images,
                    status = insertStatus,
                    userId = userId
                )
                val result = itemRepository.addItem(item)
                if (result.isSuccess) onSuccess()
                else _error.value = result.exceptionOrNull()?.message ?: "Submit failed"
            } catch (e: Exception) {
                _error.value = e.message ?: "Unknown error"
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun clearError() { _error.value = null }
}
