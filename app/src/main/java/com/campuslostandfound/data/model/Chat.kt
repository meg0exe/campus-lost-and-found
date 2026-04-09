package com.campuslostandfound.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Chat(
    val id: String = "",
    @SerialName("item_id") val itemId: String = "",
    @SerialName("item_title") val itemTitle: String = "",
    val participants: List<String> = emptyList(), // list of user emails
    @SerialName("last_message") val lastMessage: String? = "Chat started",
    @SerialName("updated_at") val updatedAt: String? = null
)

@Serializable
data class Message(
    val id: String = "",
    @SerialName("chat_id") val chatId: String = "",
    @SerialName("sender_id") val senderId: String = "",
    val text: String = "",
    @SerialName("created_at") val createdAt: String = ""
)

@Serializable
data class MessageInsert(
    @SerialName("chat_id") val chatId: String,
    @SerialName("sender_id") val senderId: String,
    val text: String
)

@Serializable
data class ChatInsert(
    @SerialName("item_id") val itemId: String,
    @SerialName("item_title") val itemTitle: String,
    val participants: List<String>,
    @SerialName("last_message") val lastMessage: String = "Chat started"
)
