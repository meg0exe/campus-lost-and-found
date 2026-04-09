package com.campuslostandfound.ui.screens.itemdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campuslostandfound.data.model.Item
import com.campuslostandfound.data.model.User
import com.campuslostandfound.data.repository.AuthRepository
import com.campuslostandfound.data.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ItemDetailViewModel @Inject constructor(
    private val itemRepository: ItemRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _item = MutableStateFlow<Item?>(null)
    val item: StateFlow<Item?> = _item.asStateFlow()

    private val _poster = MutableStateFlow<User?>(null)
    val poster: StateFlow<User?> = _poster.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    fun load(itemId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            val i = itemRepository.getItemById(itemId)
            _item.value = i
            if (i != null) {
                _poster.value = authRepository.getUserProfile(i.userId ?: "")
            }
            _isLoading.value = false
        }
    }

    fun markStatus(newStatus: String, onDone: () -> Unit) {
        val itemId = _item.value?.id ?: return
        viewModelScope.launch {
            itemRepository.updateStatus(itemId, newStatus)
            _item.value = _item.value?.copy(status = newStatus)
            onDone()
        }
    }

    fun deleteItem(onDone: () -> Unit) {
        val itemId = _item.value?.id ?: return
        viewModelScope.launch {
            itemRepository.deleteItem(itemId)
            onDone()
        }
    }
}
