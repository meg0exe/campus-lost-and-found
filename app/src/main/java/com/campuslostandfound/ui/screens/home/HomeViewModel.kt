package com.campuslostandfound.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.campuslostandfound.data.model.Item
import com.campuslostandfound.data.repository.ItemRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.launch
import kotlinx.serialization.json.decodeFromJsonElement
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val itemRepository: ItemRepository
) : ViewModel() {

    private val _allItems = MutableStateFlow<List<Item>>(emptyList())
    private val _searchQuery = MutableStateFlow("")
    private val _isLoading = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val items: StateFlow<List<Item>> = _allItems.asStateFlow()
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()
    val error: StateFlow<String?> = _error.asStateFlow()

    init {
        fetchItems()
        startRealtime()
    }

    private fun startRealtime() {
        viewModelScope.launch {
            try {
                val channel = itemRepository.getItemsChannel()
                channel.subscribe()

                itemRepository.itemsFlow().collect { action ->
                    try {
                        when (action) {
                            is io.github.jan.supabase.realtime.PostgresAction.Insert -> {
                                val newItem = Json.decodeFromJsonElement<Item>(action.record)
                                if (!_allItems.value.any { it.id == newItem.id }) {
                                    _allItems.value = _allItems.value + newItem
                                }
                            }
                            is io.github.jan.supabase.realtime.PostgresAction.Update -> {
                                val updatedItem = Json.decodeFromJsonElement<Item>(action.record)
                                _allItems.value = _allItems.value.map { if (it.id == updatedItem.id) updatedItem else it }
                            }
                            is io.github.jan.supabase.realtime.PostgresAction.Delete -> {
                                val deletedId = action.oldRecord["id"]?.toString()?.replace("\"", "") ?: ""
                                _allItems.value = _allItems.value.filter { it.id != deletedId }
                            }
                            else -> {}
                        }
                    } catch (e: Exception) {
                        // Log or present individual event failure quietly without breaking stream loop
                        println("Realtime process frame error: ${e.message}")
                    }
                }
            } catch (e: Exception) {
                _error.value = "Realtime Error: ${e.message}"
            }
        }
    }

    fun fetchItems() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null // Clear previous errors
            try {
                _allItems.value = itemRepository.getAllItems()
            } catch (e: Exception) {
                _error.value = "Fetch Error: ${e.message}"
            }
            _isLoading.value = false
        }
    }

    fun setSearchQuery(q: String) { _searchQuery.value = q }

    val filteredItems: StateFlow<List<Item>> = combine(_allItems, _searchQuery) { items, query ->
        val activeItems = items.filter { it.status != "Claimed" && it.status != "Returned" }
        if (query.isBlank()) {
            activeItems
        } else {
            activeItems.filter {
                it.title?.contains(query, ignoreCase = true) == true ||
                it.description?.contains(query, ignoreCase = true) == true ||
                it.location?.contains(query, ignoreCase = true) == true ||
                it.category?.contains(query, ignoreCase = true) == true
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun itemsByUser(userId: String) = _allItems.value.filter { it.userId == userId }
}
