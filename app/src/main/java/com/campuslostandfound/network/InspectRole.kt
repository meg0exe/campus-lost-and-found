package com.campuslostandfound.network

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.json.JsonObject

suspend fun inspectRole(client: SupabaseClient) {
    try {
        val user = client.from("users").select { 
            filter { eq("email", "admin@kristujayanti.com") }
        }.decodeSingleOrNull<JsonObject>()
        println("ADMIN USER PROFILE DATA:")
        println(user)
    } catch (e: Exception) {
        println("Error fetching admin user: ${e.message}")
    }
}
