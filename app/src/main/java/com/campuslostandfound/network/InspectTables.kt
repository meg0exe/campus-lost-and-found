package com.campuslostandfound.network

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonObject

suspend fun inspectTables(client: SupabaseClient) {
    try {
        val msg = client.from("messages").select { limit(1) }.decodeSingle<JsonObject>()
        println("Messages Columns: ${msg.keys}")
    } catch (e: Exception) {
        println("Messages empty or error: ${e.message}")
    }
    try {
        val chat = client.from("chats").select { limit(1) }.decodeSingle<JsonObject>()
        println("Chats Columns: ${chat.keys}")
    } catch (e: Exception) {
        println("Chats empty or error: ${e.message}")
    }
}
