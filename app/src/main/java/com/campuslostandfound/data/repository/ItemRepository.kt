package com.campuslostandfound.data.repository

import android.content.Context
import android.net.Uri
import com.campuslostandfound.data.model.Item
import com.campuslostandfound.data.model.ItemInsert
import com.campuslostandfound.network.supabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime

@Singleton
class ItemRepository @Inject constructor() {

    suspend fun getAllItems(): List<Item> {
        return supabaseClient.from("items")
            .select { order("created_at", Order.DESCENDING) }
            .decodeList<Item>()
    }

    suspend fun getItemsByUser(userId: String): List<Item> {
        return try {
            supabaseClient.from("items")
                .select {
                    filter { eq("user_id", userId) }
                    order("created_at", Order.DESCENDING)
                }
                .decodeList<Item>()
        } catch (e: Exception) { emptyList() }
    }

    suspend fun getItemById(id: String): Item? {
        return try {
            supabaseClient.from("items")
                .select { filter { eq("id", id) } }
                .decodeSingleOrNull<Item>()
        } catch (e: Exception) { null }
    }

    suspend fun addItem(item: ItemInsert): Result<Unit> {
        return try {
            supabaseClient.from("items").insert(item)
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun updateStatus(itemId: String, status: String): Result<Unit> {
        return try {
            supabaseClient.from("items")
                .update(buildJsonObject { put("status", status) }) {
                    filter { eq("id", itemId) }
                }
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    suspend fun deleteItem(itemId: String): Result<Unit> {
        return try {
            supabaseClient.from("items")
                .delete { filter { eq("id", itemId) } }
            Result.success(Unit)
        } catch (e: Exception) { Result.failure(e) }
    }

    /**
     * Upload an image to Supabase Storage and return the public URL.
     * Uses the simple ByteArray overload to avoid API compatibility issues.
     */
    suspend fun uploadImage(context: Context, uri: Uri): String? {
        val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: return null
        val filename = "${UUID.randomUUID()}.jpg"
        supabaseClient.storage.from("item-images").upload(filename, bytes)
        return supabaseClient.storage.from("item-images").publicUrl(filename)
    }

    fun itemsFlow(): Flow<PostgresAction> {
        val channel = supabaseClient.realtime.channel("items-channel")
        return channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "items"
        }
    }

    fun getItemsChannel() = supabaseClient.realtime.channel("items-channel")
}
