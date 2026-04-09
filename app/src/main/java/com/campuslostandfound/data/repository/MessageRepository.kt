package com.campuslostandfound.data.repository

import com.campuslostandfound.data.model.Chat
import com.campuslostandfound.data.model.ChatInsert
import com.campuslostandfound.data.model.Message
import com.campuslostandfound.data.model.MessageInsert
import com.campuslostandfound.network.supabaseClient
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import io.github.jan.supabase.postgrest.query.filter.FilterOperation
import io.github.jan.supabase.postgrest.query.filter.FilterOperator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepository @Inject constructor() {

    suspend fun getChatsForUser(userEmail: String): List<Chat> {
        return try {
            supabaseClient.from("chats")
                .select {
                    order("updated_at", Order.DESCENDING)
                }
                .decodeList<Chat>()
                .filter { it.participants.contains(userEmail) }
        } catch (e: Exception) { emptyList() }
    }

    suspend fun getOrCreateChat(
        itemId: String,
        itemTitle: String,
        currentUserEmail: String,
        ownerEmail: String
    ): String {
        // Check if chat already exists
        val chats = supabaseClient.from("chats")
            .select { filter { eq("item_id", itemId) } }
            .decodeList<Chat>()

        val existing = chats.find {
            it.participants.contains(currentUserEmail) && it.participants.contains(ownerEmail)
        }
        if (existing != null) return existing.id

        // Create new chat
        val newChat = supabaseClient.from("chats")
            .insert(ChatInsert(
                itemId = itemId,
                itemTitle = itemTitle,
                participants = listOf(currentUserEmail, ownerEmail)
            )) { select() }
            .decodeSingle<Chat>()
        return newChat.id
    }

    suspend fun getMessages(chatId: String): List<Message> {
        return try {
            supabaseClient.from("messages")
                .select { filter { eq("chat_id", chatId) }
                    order("created_at", Order.ASCENDING) }
                .decodeList<Message>()
        } catch (e: Exception) { emptyList() }
    }

    suspend fun sendMessage(chatId: String, senderId: String, text: String): Result<Message> {
        return try {
            val insertedMessage = supabaseClient.from("messages")
                .insert(MessageInsert(chatId = chatId, senderId = senderId, text = text)) { select() }
                .decodeSingle<Message>()

            try {
                // Update last_message in chat
                supabaseClient.from("chats")
                    .update(buildJsonObject {
                        put("last_message", text)
                        put("updated_at", java.time.Instant.now().toString())
                    }) { filter { eq("id", chatId) } }
            } catch (e: Exception) {
                e.printStackTrace() // Ignore if last_message update fails RLS
            }

            Result.success(insertedMessage)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun messagesFlow(chatId: String): Flow<PostgresAction> {
        val channel = supabaseClient.realtime.channel("messages-$chatId")
        return channel.postgresChangeFlow<PostgresAction>(schema = "public") {
            table = "messages"
            filter(FilterOperation("chat_id", FilterOperator.EQ, chatId))
        }.also {
            // Channel subscribe happens in ViewModel
        }
    }

    fun getChannel(chatId: String) = supabaseClient.realtime.channel("messages-$chatId")
}
